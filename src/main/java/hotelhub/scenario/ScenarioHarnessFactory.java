package hotelhub.scenario;

import hotelhub.command.CommandHistory;
import hotelhub.exception.InvalidRoomConfigurationException;
import hotelhub.model.Money;
import hotelhub.model.room.Room;
import hotelhub.notification.InMemoryAuditLog;
import hotelhub.notification.SimpleBookingEventPublisher;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.SwitchablePaymentGateway;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.pricing.StandardVatPolicy;
import hotelhub.refund.StandardRefundPolicy;
import hotelhub.refund.GoldRefundPolicy;
import hotelhub.refund.MembershipRefundPolicy;
import hotelhub.refund.RefundPolicy;
import hotelhub.model.MembershipLevel;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.repository.InMemoryRoomRepository;
import hotelhub.room.factory.RoomLoader;
import hotelhub.service.BookingAvailability;
import hotelhub.service.BookingService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.HotelService;
import hotelhub.service.PaymentService;
import hotelhub.service.ReportService;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Composition factory for fresh acceptance-scenario application fixtures. */
public final class ScenarioHarnessFactory {
    private final Supplier<InMemoryRoomRepository> roomRepositories;
    private final Supplier<InMemoryBookingRepository> bookingRepositories;
    private final RoomLoader roomLoader;
    private final Map<String, PaymentGateway> realGateways;
    private final Map<String, PaymentGateway> simulatedGateways;

    public ScenarioHarnessFactory(Supplier<InMemoryRoomRepository> roomRepositories,
                                  Supplier<InMemoryBookingRepository> bookingRepositories,
                                  RoomLoader roomLoader,
                                  Map<String, PaymentGateway> realGateways,
                                  Map<String, PaymentGateway> simulatedGateways) {
        this.roomRepositories = Objects.requireNonNull(roomRepositories);
        this.bookingRepositories = Objects.requireNonNull(bookingRepositories);
        this.roomLoader = Objects.requireNonNull(roomLoader);
        this.realGateways = Map.copyOf(realGateways);
        this.simulatedGateways = Map.copyOf(simulatedGateways);
    }

    public ScenarioHarness create(String today) { return create(today, false); }

    public ScenarioHarness create(String today, boolean useRealPaymentAdapters) {
        InMemoryRoomRepository rooms = roomRepositories.get();
        InMemoryBookingRepository bookings = bookingRepositories.get();
        try {
            for (Room room : roomLoader.load(Path.of("rooms.txt"))) rooms.save(room);
        } catch (IOException exception) {
            throw new InvalidRoomConfigurationException(
                    "Acceptance scenarios need rooms.txt in the project root: " + exception.getMessage());
        }
        Room single = rooms.find("101").orElseThrow();
        Room dbl = rooms.find("201").orElseThrow();
        Room suite = rooms.find("301").orElseThrow();
        Clock clock = Clock.fixed(LocalDate.parse(today).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        Map<String, PaymentGateway> providers = useRealPaymentAdapters ? realGateways : simulatedGateways;
        SwitchablePaymentGateway gateway = new SwitchablePaymentGateway(providers, "PAYFAST");
        PaymentService payments = new PaymentService(gateway, gateway);
        HousekeepingService housekeeping = new HousekeepingService(rooms);
        CommandHistory history = new CommandHistory(new InMemoryAuditLog());
        SimpleBookingEventPublisher publisher = new SimpleBookingEventPublisher();
        BookingAvailability availability = new BookingAvailability(bookings);
        PricingPolicy pricing = new StandardPricingPolicy();
        RefundPolicy refunds = new MembershipRefundPolicy(new StandardRefundPolicy(),
                Map.of(MembershipLevel.GOLD, new GoldRefundPolicy()));
        BookingService bookingService = new BookingService(rooms, bookings, payments, housekeeping, history,
                pricing, refunds, new StandardVatPolicy(), clock, publisher, availability);
        ReportService reports = new ReportService(rooms, bookings);
        HotelService service = new HotelService(bookingService, payments, housekeeping, reports);
        return new ScenarioHarness(rooms, bookings, single, dbl, suite, publisher, service, clock);
    }

    /** Counts the messages that the real listeners sent during a scenario. */
    public record NoticeCounts(ByteArrayOutputStream sent) {
        public int emails() { return count("[Email]"); }
        public int sms() { return count("[SMS]"); }
        public int housekeeping() { return count("[Housekeeping]"); }
        public int audit() { return count("[Audit]"); }
        private int count(String prefix) {
            return (int) sent.toString(StandardCharsets.UTF_8).lines().filter(line -> line.startsWith(prefix)).count();
        }
    }
}
