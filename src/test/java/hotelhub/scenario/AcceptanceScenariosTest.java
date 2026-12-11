package hotelhub.scenario;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.repository.InMemoryRoomRepository;
import hotelhub.room.factory.RoomFactoryRegistry;
import hotelhub.room.factory.RoomLoader;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Map;

class AcceptanceScenariosTest {
    @Test
    void allAcceptanceAndRegressionScenariosPass() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Map<String, PaymentGateway> realGateways = Map.of(
                "PAYFAST", new PayFastAdapter(new com.thirdparty.PayFastClient(), "scenario-key"),
                "GLOBALPAY", new GlobalPayAdapter(new com.thirdparty.GlobalPayGateway(), "scenario-token"));
        Map<String, PaymentGateway> simulatedGateways = Map.of(
                "PAYFAST", new ScenarioFakeGateway("PAYFAST", new BigDecimal("5000")),
                "GLOBALPAY", new ScenarioFakeGateway("GLOBALPAY", new BigDecimal("3000")));
        ScenarioHarnessFactory harnessFactory = new ScenarioHarnessFactory(
                InMemoryRoomRepository::new, InMemoryBookingRepository::new,
                new RoomLoader(new RoomFactoryRegistry()), realGateways, simulatedGateways);
        new AcceptanceScenarios(harnessFactory).run(new PrintStream(output, true, StandardCharsets.UTF_8));
        String report = output.toString(StandardCharsets.UTF_8);

        assertTrue(report.contains("Acceptance scenarios: 29/29 passed"), report);
        assertTrue(report.contains("L9 | expected: REJECTED | actual: REJECTED | PASS"), report);
        assertTrue(report.contains(
                "U4 | expected: REJECTED; REJECTED; CHECKED_IN | actual: REJECTED; REJECTED; CHECKED_IN | PASS"),
                report);
        assertTrue(report.contains(
                "U5 | expected: REJECTED; CHECKED_IN; OCCUPIED | actual: REJECTED; CHECKED_IN; OCCUPIED | PASS"),
                report);
        assertTrue(report.contains(
                "U6 | expected: 0; APPROVED; REJECTED; CONFIRMED; PENDING; 2 | actual: 0; APPROVED; REJECTED; CONFIRMED; PENDING; 2 | PASS"),
                report);
        assertTrue(report.contains(
                "U7 | expected: REJECTED; CANCELLED | actual: REJECTED; CANCELLED | PASS"), report);
    }
}
