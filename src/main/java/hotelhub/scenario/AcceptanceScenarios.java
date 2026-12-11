package hotelhub.scenario;

import hotelhub.booking.BookingBuilder;
import hotelhub.command.CommandHistory;
import hotelhub.model.*;
import hotelhub.model.room.*;
import hotelhub.notification.*;
import hotelhub.payment.*;
import hotelhub.pricing.*;
import hotelhub.refund.StandardRefundPolicy;
import hotelhub.repository.*;
import hotelhub.room.factory.RoomFactoryRegistry;
import hotelhub.room.factory.RoomLoader;
import hotelhub.service.BookingService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.HotelService;
import hotelhub.service.PaymentService;
import hotelhub.service.ReportService;
import hotelhub.exception.InvalidRoomConfigurationException;

import java.io.PrintStream;
import java.io.IOException;
import java.time.*;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Repeatable, in-process execution of Appendix A using the application services. */
public final class AcceptanceScenarios {
    private final List<String[]> results = new ArrayList<>();

    public void run(PrintStream out) {
        results.clear();
        prices(); payments(); refunds(); lifecycle(); undoRedo();
        int passed = 0;
        for (String[] row : results) {
            boolean ok = row[1].equals(row[2]);
            if (ok) passed++;
            out.printf(Locale.ROOT, "%s | expected: %s | actual: %s | %s%n", row[0], row[1], row[2], ok ? "PASS" : "FAIL");
        }
        out.printf(Locale.ROOT, "Acceptance scenarios: %d/%d passed%n", passed, results.size());
    }

    private void prices() {
        Harness h = new Harness("2026-03-01");
        add("P1", "174.00", h.price(h.single, h.guest(MembershipLevel.REGULAR),
                "2026-03-10", 3, false, false, false, new StandardPricingPolicy()));
        add("P2", "231.42", h.price(h.dbl, h.guest(MembershipLevel.SILVER),
                "2026-11-05", 2, true, false, false, new StandardPricingPolicy()));
        add("P3", "1702.56", h.price(h.suite, h.guest(MembershipLevel.GOLD),
                "2026-07-01", 8, false, true, true, new StandardPricingPolicy()));
        add("P4", "266.22", h.price(h.dbl, h.guest(MembershipLevel.REGULAR),
                "2026-02-15", 3, false, false, false, new RamadanPricingPolicy()));
        Booking p2 = h.create(h.guest(MembershipLevel.SILVER), h.dbl, "2026-11-05", 2, true, false, false);
        h.service.setPricing(new RamadanPricingPolicy());
        add("P5", "231.42", p2.total().toString());
    }

    private void payments() {
        Harness h1 = new Harness("2026-03-01", true);
        Booking p1 = h1.create(h1.guest(MembershipLevel.REGULAR), h1.single, "2026-03-10", 3, false, false, false);
        h1.service.pay(p1.id()); add("Y1", "CONFIRMED", p1.status().name());
        Harness h2 = new Harness("2026-10-01", true);
        Booking y2 = h2.create(h2.guest(MembershipLevel.REGULAR), h2.suite, "2026-11-01", 20, false, false, false);
        h2.service.setProvider("GLOBALPAY"); PaymentResult declined = h2.service.pay(y2.id());
        add("Y2", "DECLINED; PENDING", (declined.isSuccessful() ? "APPROVED" : "DECLINED") + "; " + y2.status());
        h2.service.setProvider("PAYFAST"); PaymentResult retry = h2.service.pay(y2.id());
        add("Y3", "APPROVED; CONFIRMED", (retry.isSuccessful() ? "APPROVED" : "DECLINED") + "; " + y2.status());
    }

    private void refunds() {
        refundCase("R1", "2026-03-01", "2026-03-10", MembershipLevel.REGULAR, 3, false, "174.00");
        refundCase("R2", "2026-03-06", "2026-03-10", MembershipLevel.REGULAR, 3, false, "87.00");
        refundCase("R3", "2026-03-09", "2026-03-10", MembershipLevel.REGULAR, 3, false, "0.00");
        refundCase("R4", "2026-06-30", "2026-07-01", MembershipLevel.GOLD, 8, true, "1702.56");
        Harness h = new Harness("2026-03-01"); Booking pending = h.create(h.guest(MembershipLevel.REGULAR), h.single, "2026-03-10", 3, false, false, false);
        add("R5", "0.00", h.service.cancel(pending.id()).toString());
    }
    private void refundCase(String id, String today, String checkIn, MembershipLevel level, int nights, boolean p3Extras, String expected) {
        Harness h = new Harness(today); Booking b = h.create(h.guest(level), p3Extras ? h.suite : h.single, checkIn, nights, false, p3Extras, p3Extras);
        h.service.pay(b.id()); add(id, expected, h.service.cancel(b.id()).toString());
    }

    private void lifecycle() {
        Harness h1 = new Harness("2026-03-01"); Booking existing = h1.create(h1.guest(MembershipLevel.REGULAR), h1.dbl, "2026-03-10", 3, false, false, false);
        h1.service.pay(existing.id());
        String overlap = attempt(() -> h1.create(h1.guest(MembershipLevel.REGULAR), h1.dbl, "2026-03-12", 2, false, false, false));
        add("L1", "REJECTED", overlap);
        String adjacent = attempt(() -> h1.create(h1.guest(MembershipLevel.REGULAR), h1.dbl, "2026-03-13", 2, false, false, false));
        add("L2", "ACCEPTED", adjacent.equals("ACCEPTED") ? adjacent : "REJECTED");
        Harness h3 = new Harness("2026-03-01");
        Room maintenance = h3.rooms.find("302").orElseThrow();
        add("L3", "REJECTED", attempt(() -> h3.create(h3.guest(MembershipLevel.REGULAR), maintenance, "2026-03-10", 1, false, false, false)));
        Harness h4 = new Harness("2026-03-10"); Booking pending = h4.create(h4.guest(MembershipLevel.REGULAR), h4.single, "2026-03-10", 1, false, false, false);
        add("L4", "REJECTED", attempt(() -> h4.service.checkIn(pending.id())));
        Harness h5 = new Harness("2026-03-10"); NoticeCounts notices = h5.subscribe();
        Booking flow = h5.create(h5.guest(MembershipLevel.REGULAR, "0599000000"), h5.single, "2026-03-10", 1, false, false, false);
        h5.service.pay(flow.id()); h5.service.checkIn(flow.id()); h5.service.checkOut(flow.id());
        String checkoutResult = flow.status() + "; " + flow.room().status() + "; "
                + (h5.service.tasks().isEmpty() ? "NO TASK" : "TASK")
                + "; " + notices.audit() + " AUDIT EVENTS";
        add("L5", "CHECKED_OUT; DIRTY; TASK; 4 AUDIT EVENTS", checkoutResult);
        h5.service.clean(flow.room().number());
        add("L6", "AVAILABLE; CLEAN", flow.room().status()+"; "+(h5.service.tasks().isEmpty()?"CLEAN":"TASK"));
        Harness h7 = new Harness("2026-03-10"); NoticeCounts noPhoneNotices = h7.subscribe();
        Booking noPhone = h7.create(h7.guest(MembershipLevel.REGULAR), h7.single, "2026-03-10", 1, false, false, false); h7.service.pay(noPhone.id());
        String noticeResult = noPhoneNotices.emails() + " EMAIL; "
                + noPhoneNotices.sms() + " SMS";
        add("L7", "2 EMAIL; 0 SMS", noticeResult);
        add("L8", "REJECTED", attempt(() -> new Email("ahmad.mail.com")));
        Harness h9 = new Harness("2026-03-01");
        add("L9", "REJECTED", attempt(() -> h9.create(h9.guest(MembershipLevel.REGULAR), h9.single,
                "2020-01-01", 1, false, false, false)));
    }

    private void undoRedo() {
        Harness h = new Harness("2026-03-10");
        Booking b = h.create(h.guest(MembershipLevel.REGULAR), h.single,
                "2026-03-10", 1, false, false, false);
        h.service.pay(b.id());
        h.service.checkIn(b.id());
        h.service.checkOut(b.id());
        h.service.undo();
        String undoResult = b.status() + "; " + b.room().status() + "; "
                + (h.service.tasks().isEmpty() ? "NO TASK" : "TASK");
        add("U1", "CHECKED_IN; OCCUPIED; NO TASK", undoResult);
        h.service.redo();
        String redoResult = b.status() + "; " + b.room().status() + "; "
                + (h.service.tasks().isEmpty() ? "NO TASK" : "TASK");
        add("U2", "CHECKED_OUT; DIRTY; TASK", redoResult);
        Harness h3 = new Harness("2026-03-01");
        Booking paid = h3.create(h3.guest(MembershipLevel.REGULAR), h3.single,
                "2026-03-10", 3, false, false, false);
        h3.service.pay(paid.id());
        h3.service.cancel(paid.id());
        add("U3", "REFUSED", attempt(h3.service::undo).equals("REJECTED") ? "REFUSED" : "UNDONE");
        Harness h4=new Harness("2026-03-10");
        Booking checkedOut=h4.create(h4.guest(MembershipLevel.REGULAR),h4.single,"2026-03-10",1,false,false,false);
        h4.service.pay(checkedOut.id());h4.service.checkIn(checkedOut.id());h4.service.checkOut(checkedOut.id());
        Booking newer=h4.create(h4.guest(MembershipLevel.REGULAR),h4.dbl,"2026-03-10",1,false,false,false);
        h4.service.pay(newer.id());
        String paymentUndo = attempt(h4.service::undo);
        String creationUndo = attempt(h4.service::undo);
        h4.service.undo();
        add("U4", "REJECTED; REJECTED; CHECKED_IN",
                paymentUndo + "; " + creationUndo + "; " + checkedOut.status().name());

        Harness h5 = new Harness("2026-03-10");
        Booking ahmad = h5.create(h5.guest(MembershipLevel.REGULAR), h5.single,
                "2026-03-10", 2, false, false, false);
        h5.service.pay(ahmad.id());
        h5.service.checkIn(ahmad.id());
        Booking sara = h5.create(h5.guest(MembershipLevel.REGULAR), h5.dbl,
                "2026-03-12", 2, false, false, false);
        h5.service.pay(sara.id());
        h5.service.cancel(sara.id());
        String refundUndo = attempt(h5.service::undo);
        add("U5", "REJECTED; CHECKED_IN; OCCUPIED",
                refundUndo + "; " + ahmad.status().name() + "; " + ahmad.room().status().name());

        Harness h6 = new Harness("2026-03-01");
        Booking pendingOne = h6.create(h6.guest(MembershipLevel.REGULAR), h6.single,
                "2026-03-10", 2, false, false, false);
        Booking pendingTwo = h6.create(h6.guest(MembershipLevel.REGULAR), h6.single,
                "2026-03-10", 2, false, false, false);
        long pendingOccupancy = h6.service.report(java.time.YearMonth.of(2026, 3)).bookedRoomNights();
        String firstPayment = h6.service.pay(pendingOne.id()).isSuccessful() ? "APPROVED" : "DECLINED";
        String secondPayment = attempt(() -> h6.service.pay(pendingTwo.id()));
        long confirmedOccupancy = h6.service.report(java.time.YearMonth.of(2026, 3)).bookedRoomNights();
        add("U6", "0; APPROVED; REJECTED; CONFIRMED; PENDING; 2",
                pendingOccupancy + "; " + firstPayment + "; " + secondPayment + "; "
                        + pendingOne.status().name() + "; " + pendingTwo.status().name() + "; "
                        + confirmedOccupancy);
    }

    private void add(String id, String expected, String actual) { results.add(new String[]{id,expected,actual}); }
    private String attempt(Runnable r) { try { r.run(); return "ACCEPTED"; } catch (RuntimeException e) { return "REJECTED"; } }

    private static final class Harness {
        final InMemoryRoomRepository rooms = new InMemoryRoomRepository();
        final InMemoryBookingRepository bookings = new InMemoryBookingRepository();
        final Room single, dbl, suite;
        final SimpleBookingEventPublisher publisher = new SimpleBookingEventPublisher();
        final HotelService service;
        final Clock clock;
        Harness(String today) { this(today, false); }
        Harness(String today, boolean useRealPaymentAdapters) {
            try {
                for (Room room : new RoomLoader(new RoomFactoryRegistry()).load(Path.of("rooms.txt"))) rooms.save(room);
            } catch (IOException exception) {
                throw new InvalidRoomConfigurationException(
                        "Acceptance scenarios need rooms.txt in the project root: " + exception.getMessage());
            }
            single = rooms.find("101").orElseThrow();
            dbl = rooms.find("201").orElseThrow();
            suite = rooms.find("301").orElseThrow();
            Map<String, PaymentGateway> gateways = useRealPaymentAdapters
                    ? Map.of("PAYFAST", new PayFastAdapter(new com.thirdparty.PayFastClient(), "scenario-key"),
                            "GLOBALPAY", new GlobalPayAdapter(new com.thirdparty.GlobalPayGateway(), "scenario-token"))
                    : Map.of("PAYFAST", new FakeGateway("PAYFAST", new java.math.BigDecimal("5000")),
                            "GLOBALPAY", new FakeGateway("GLOBALPAY", new java.math.BigDecimal("3000")));
            clock = Clock.fixed(LocalDate.parse(today).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
            PaymentService payments = new PaymentService(
                    new SwitchablePaymentGateway(gateways, "PAYFAST"));
            HousekeepingService housekeeping = new HousekeepingService(rooms);
            CommandHistory history = new CommandHistory(new InMemoryAuditLog());
            BookingService bookingService = new BookingService(rooms, bookings, payments, housekeeping, history,
                    new StandardPricingPolicy(), new StandardRefundPolicy(), new StandardVatPolicy(), clock, publisher);
            ReportService reports = new ReportService(rooms, bookings, bookingService::refundAmount);
            service = new HotelService(bookingService, payments, housekeeping, reports);
        }
        Guest guest(MembershipLevel level) {
            return guest(level, null);
        }

        Guest guest(MembershipLevel level, String phone) {
            return new Guest("Scenario Guest", new Email("guest@example.com"), phone, level);
        }

        Booking create(Guest guest, Room room, String date, int nights,
                       boolean bed, boolean pickup, boolean late) {
            LocalDate start = LocalDate.parse(date);
            DateRange stay = new DateRange(start, start.plusDays(nights));
            return service.create(guest, room.number(), stay, bed, pickup, late, "");
        }
        String price(Room room, Guest guest, String date, int nights, boolean bed,
                     boolean pickup, boolean late, PricingPolicy policy) {
            LocalDate checkIn = LocalDate.parse(date);
            DateRange stay = new DateRange(checkIn, checkIn.plusDays(nights));
            Booking booking = new BookingBuilder(clock).guest(guest).room(room).stay(stay)
                    .extraBed(bed).airportPickup(pickup).lateCheckout(late).build(policy);
            return booking.total().toString();
        }
        NoticeCounts subscribe() {
            AtomicInteger emails = new AtomicInteger();
            AtomicInteger sms = new AtomicInteger();
            AtomicInteger audit = new AtomicInteger();
            publisher.subscribe(event -> {
                emails.incrementAndGet();
                audit.incrementAndGet();
                if (event.guest().phone().isPresent()) {
                    sms.incrementAndGet();
                }
            });
            return new NoticeCounts(emails, sms, audit);
        }
    }

    private record NoticeCounts(AtomicInteger emailCount, AtomicInteger smsCount,
                                AtomicInteger auditCount) {
        int emails() { return emailCount.get(); }
        int sms() { return smsCount.get(); }
        int audit() { return auditCount.get(); }
    }

    private static final class FakeGateway implements PaymentGateway {
        private final String provider;
        private final java.math.BigDecimal limit;

        FakeGateway(String provider, java.math.BigDecimal limit) {
            this.provider = provider;
            this.limit = limit;
        }

        @Override
        public PaymentResult charge(Money amount, String reference) {
            if (amount.amount().compareTo(limit) > 0) {
                return PaymentResult.declined("Over provider limit");
            }
            return PaymentResult.success(
                    new PaymentReceipt(provider, provider + "-" + reference));
        }

        @Override
        public PaymentResult refund(PaymentReceipt receipt, Money amount) {
            return PaymentResult.success(receipt);
        }
    }
}
