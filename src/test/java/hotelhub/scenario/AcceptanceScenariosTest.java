package hotelhub.scenario;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class AcceptanceScenariosTest {
    @Test
    void allAcceptanceAndRegressionScenariosPass() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new AcceptanceScenarios().run(new PrintStream(output, true, StandardCharsets.UTF_8));
        String report = output.toString(StandardCharsets.UTF_8);

        assertTrue(report.contains("Acceptance scenarios: 26/26 passed"), report);
        assertTrue(report.contains("L9 | expected: REJECTED | actual: REJECTED | PASS"), report);
        assertTrue(report.contains("U4 | expected: CHECKED_IN | actual: CHECKED_IN | PASS"), report);
    }
}
