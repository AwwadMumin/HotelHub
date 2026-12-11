package hotelhub;

import hotelhub.ui.MainMenu;
import hotelhub.ui.Menu;
import hotelhub.model.Money;
import hotelhub.model.room.Room;
import hotelhub.room.factory.RoomFactoryRegistry;
import hotelhub.room.factory.RoomLoader;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.repository.InMemoryRoomRepository;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.SwitchablePaymentGateway;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.pricing.RamadanPricingPolicy;
import hotelhub.refund.StandardRefundPolicy;
import hotelhub.refund.GoldRefundPolicy;
import hotelhub.refund.MembershipRefundPolicy;
import hotelhub.refund.RefundPolicy;
import hotelhub.model.MembershipLevel;
import hotelhub.notification.SimpleBookingEventPublisher;
import hotelhub.notification.ConsoleEmailListener;
import hotelhub.notification.ConsoleSmsListener;
import hotelhub.notification.ConsoleAuditListener;
import hotelhub.notification.ConsoleHousekeepingListener;
import hotelhub.service.HotelService;
import hotelhub.service.BookingService;
import hotelhub.service.PaymentService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.ReportService;
import hotelhub.service.BookingAvailability;
import hotelhub.scenario.AcceptanceScenarios;
import hotelhub.scenario.ScenarioHarnessFactory;
import hotelhub.scenario.ScenarioFakeGateway;
import hotelhub.command.CommandHistory;
import hotelhub.notification.ConsoleAuditLog;
import hotelhub.ui.HotelConsoleMenu;
import hotelhub.time.AdjustableClock;
import hotelhub.pricing.StandardVatPolicy;

import java.util.List;
import java.util.Scanner;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Map;

/** Composition root: the only place that creates concrete infrastructure objects. */
public class Main {
    public static void main(String[] args) {
        AdjustableClock clock = new AdjustableClock(Instant.now(), ZoneId.systemDefault());
        InMemoryRoomRepository rooms = new InMemoryRoomRepository();
        RoomLoader loader = new RoomLoader(new RoomFactoryRegistry());
        try {
            for (Room room : loader.load(Path.of("rooms.txt"))) rooms.save(room);
        } catch (Exception e) {
            System.err.println("Could not load rooms.txt: " + e.getMessage());
            return;
        }
        InMemoryBookingRepository bookings = new InMemoryBookingRepository();
        Map<String, PaymentGateway> gateways = Map.of(
                "PAYFAST", new PayFastAdapter(new com.thirdparty.PayFastClient(), "hotel-demo-key"),
                "GLOBALPAY", new GlobalPayAdapter(new com.thirdparty.GlobalPayGateway(), "hotel-demo-token"));
        Map<String, PaymentGateway> scenarioGateways = Map.of(
                "PAYFAST", new ScenarioFakeGateway("PAYFAST", new java.math.BigDecimal("5000")),
                "GLOBALPAY", new ScenarioFakeGateway("GLOBALPAY", new java.math.BigDecimal("3000")));
        ScenarioHarnessFactory scenarioHarnesses = new ScenarioHarnessFactory(
                InMemoryRoomRepository::new, InMemoryBookingRepository::new, loader,
                gateways, scenarioGateways);
        AcceptanceScenarios acceptanceScenarios = new AcceptanceScenarios(scenarioHarnesses);
        SimpleBookingEventPublisher events = new SimpleBookingEventPublisher();
        events.subscribe(new ConsoleEmailListener(System.out));
        events.subscribe(new ConsoleSmsListener(System.out));
        events.subscribe(new ConsoleHousekeepingListener(System.out));
        events.subscribe(new ConsoleAuditListener(System.out));
        Map<String, PricingPolicy> pricingPolicies = Map.of(
                "STANDARD", new StandardPricingPolicy(),
                "RAMADAN", new RamadanPricingPolicy());
        String initialProvider = System.getenv().getOrDefault("HOTELHUB_PAYMENT_PROVIDER", "PAYFAST");
        SwitchablePaymentGateway activeGateway = new SwitchablePaymentGateway(gateways, initialProvider);
        PaymentService payments = new PaymentService(activeGateway, activeGateway);
        HousekeepingService housekeeping = new HousekeepingService(rooms);
        CommandHistory history = new CommandHistory(new ConsoleAuditLog(System.out));
        BookingAvailability availability = new BookingAvailability(bookings);
        RefundPolicy refundPolicy = new MembershipRefundPolicy(new StandardRefundPolicy(),
                Map.of(MembershipLevel.GOLD, new GoldRefundPolicy()));
        BookingService bookingService = new BookingService(rooms, bookings, payments, housekeeping,
                history, pricingPolicies.get("STANDARD"), refundPolicy,
                new StandardVatPolicy(), clock, events, availability);
        ReportService reports = new ReportService(rooms, bookings);
        HotelService service = new HotelService(bookingService, payments, housekeeping, reports);
        Scanner input = new Scanner(System.in);
        List<Menu> menus = List.of(new HotelConsoleMenu(service, activeGateway.availableProviders(),
                pricingPolicies, clock, acceptanceScenarios, input, System.out));
        new MainMenu(menus, input, System.out).run();
    }
}
