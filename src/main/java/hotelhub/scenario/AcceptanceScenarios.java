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

/** Repeatable, in-process execution of Appendix A using the application services. */
public final class AcceptanceScenarios {
    private final List<String[]> results = new ArrayList<>();
    private final ScenarioHarnessFactory harnessFactory;
    private String lastMessage = "";

    public AcceptanceScenarios(ScenarioHarnessFactory harnessFactory) {
        this.harnessFactory = Objects.requireNonNull(harnessFactory);
    }

    public void run(PrintStream out) {
        results.clear();
        prices(); payments(); refunds(); lifecycle(); undoRedo();
        int passed = 0;
        for (String[] row : results) {
            boolean ok = row[1].equals(row[2]);
            if (ok) passed++;
            out.printf(Locale.ROOT, "%s | expected: %s | actual: %s | %s%n", row[0], row[1], row[2], ok ? "PASS" : "FAIL");
            if (!row[3].isEmpty()) out.printf(Locale.ROOT, "     message: %s%n", row[3]);
        }
        out.printf(Locale.ROOT, "Acceptance scenarios: %d/%d passed%n", passed, results.size());
    }

    private void prices() {
        ScenarioHarness h = harnessFactory.create("2026-01-01");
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
        ScenarioHarness h1 = harnessFactory.create("2026-03-01", true);
        Booking p1 = h1.create(h1.guest(MembershipLevel.REGULAR), h1.single, "2026-03-10", 3, false, false, false);
        h1.service.pay(p1.id()); add("Y1", "CONFIRMED", p1.status().name());
        ScenarioHarness h2 = harnessFactory.create("2026-10-01", true);
        Booking y2 = h2.create(h2.guest(MembershipLevel.REGULAR), h2.suite, "2026-11-01", 20, false, false, false);
        h2.service.setProvider("GLOBALPAY"); PaymentResult declined = h2.service.pay(y2.id());
        add("Y2", "DECLINED; PENDING", (declined.isSuccessful() ? "APPROVED" : "DECLINED") + "; " + y2.status(),
                declined.message());
        h2.service.setProvider("PAYFAST"); PaymentResult retry = h2.service.pay(y2.id());
        add("Y3", "APPROVED; CONFIRMED", (retry.isSuccessful() ? "APPROVED" : "DECLINED") + "; " + y2.status());
    }

    private void refunds() {
        refundCase("R1", "2026-03-01", "2026-03-10", MembershipLevel.REGULAR, 3, false, "174.00");
        refundCase("R2", "2026-03-06", "2026-03-10", MembershipLevel.REGULAR, 3, false, "87.00");
        refundCase("R3", "2026-03-09", "2026-03-10", MembershipLevel.REGULAR, 3, false, "0.00");
        refundCase("R4", "2026-06-30", "2026-07-01", MembershipLevel.GOLD, 8, true, "1702.56");
        ScenarioHarness h = harnessFactory.create("2026-03-01"); Booking pending = h.create(h.guest(MembershipLevel.REGULAR), h.single, "2026-03-10", 3, false, false, false);
        add("R5", "0.00", h.service.cancel(pending.id()).toString());
    }
    private void refundCase(String id, String today, String checkIn, MembershipLevel level, int nights, boolean p3Extras, String expected) {
        ScenarioHarness h = harnessFactory.create(today); Booking b = h.create(h.guest(level), p3Extras ? h.suite : h.single, checkIn, nights, false, p3Extras, p3Extras);
        h.service.pay(b.id()); add(id, expected, h.service.cancel(b.id()).toString());
    }

    private void lifecycle() {
        ScenarioHarness h1 = harnessFactory.create("2026-03-01");
        h1.create(h1.guest(MembershipLevel.REGULAR), h1.dbl, "2026-03-10", 3, false, false, false);
        String overlap = attempt(() -> h1.create(h1.guest(MembershipLevel.REGULAR), h1.dbl, "2026-03-12", 2, false, false, false));
        add("L1", "REJECTED", overlap, lastMessage);
        String adjacent = attempt(() -> h1.create(h1.guest(MembershipLevel.REGULAR), h1.dbl, "2026-03-13", 2, false, false, false));
        add("L2", "ACCEPTED", adjacent.equals("ACCEPTED") ? adjacent : "REJECTED");
        ScenarioHarness h3 = harnessFactory.create("2026-03-01");
        Room maintenance = h3.rooms.find("302").orElseThrow();
        add("L3", "REJECTED", attempt(() -> h3.create(h3.guest(MembershipLevel.REGULAR), maintenance, "2026-03-10", 1, false, false, false)), lastMessage);
        ScenarioHarness h4 = harnessFactory.create("2026-03-10"); Booking pending = h4.create(h4.guest(MembershipLevel.REGULAR), h4.single, "2026-03-10", 1, false, false, false);
        add("L4", "REJECTED", attempt(() -> h4.service.checkIn(pending.id())), lastMessage);
        ScenarioHarness h5 = harnessFactory.create("2026-03-10"); ScenarioHarnessFactory.NoticeCounts notices = h5.subscribe();
        Booking flow = h5.create(h5.guest(MembershipLevel.REGULAR, "0599000000"), h5.single, "2026-03-10", 1, false, false, false);
        h5.service.pay(flow.id()); h5.service.checkIn(flow.id()); h5.service.checkOut(flow.id());
        String checkoutResult = flow.status() + "; " + flow.room().status() + "; "
                + (h5.service.tasks().isEmpty() ? "NO TASK" : "TASK")
                + "; " + notices.emails() + " EMAILS; " + notices.sms() + " SMS; "
                + notices.housekeeping() + " HOUSEKEEPING; " + notices.audit() + " AUDIT EVENTS";
        add("L5", "CHECKED_OUT; DIRTY; TASK; 4 EMAILS; 4 SMS; 1 HOUSEKEEPING; 4 AUDIT EVENTS", checkoutResult);
        h5.service.clean(flow.room().number());
        add("L6", "AVAILABLE; CLEAN", flow.room().status()+"; "+(h5.service.tasks().isEmpty()?"CLEAN":"TASK"));
        ScenarioHarness h7 = harnessFactory.create("2026-03-10"); ScenarioHarnessFactory.NoticeCounts noPhoneNotices = h7.subscribe();
        Booking noPhone = h7.create(h7.guest(MembershipLevel.REGULAR), h7.single, "2026-03-10", 1, false, false, false); h7.service.pay(noPhone.id());
        String noticeResult = noPhoneNotices.emails() + " EMAIL; "
                + noPhoneNotices.sms() + " SMS";
        add("L7", "2 EMAIL; 0 SMS", noticeResult);
        add("L8", "REJECTED", attempt(() -> new Email("ahmad.mail.com")), lastMessage);
        ScenarioHarness h9 = harnessFactory.create("2026-03-01");
        add("L9", "REJECTED", attempt(() -> h9.create(h9.guest(MembershipLevel.REGULAR), h9.single,
                "2020-01-01", 1, false, false, false)));
    }

    private void undoRedo() {
        ScenarioHarness h = harnessFactory.create("2026-03-10");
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
        ScenarioHarness h3 = harnessFactory.create("2026-03-01");
        Booking paid = h3.create(h3.guest(MembershipLevel.REGULAR), h3.single,
                "2026-03-10", 3, false, false, false);
        h3.service.pay(paid.id());
        h3.service.cancel(paid.id());
        add("U3", "REFUSED", attempt(h3.service::undo).equals("REJECTED") ? "REFUSED" : "UNDONE", lastMessage);
        ScenarioHarness h4 = harnessFactory.create("2026-03-10");
        Booking checkedOut=h4.create(h4.guest(MembershipLevel.REGULAR),h4.single,"2026-03-10",1,false,false,false);
        h4.service.pay(checkedOut.id());h4.service.checkIn(checkedOut.id());h4.service.checkOut(checkedOut.id());
        Booking newer=h4.create(h4.guest(MembershipLevel.REGULAR),h4.dbl,"2026-03-10",1,false,false,false);
        h4.service.pay(newer.id());
        String paymentUndo = attempt(h4.service::undo);
        String creationUndo = attempt(h4.service::undo);
        h4.service.undo();
        add("U4", "REJECTED; REJECTED; CHECKED_IN",
                paymentUndo + "; " + creationUndo + "; " + checkedOut.status().name());

        ScenarioHarness h5 = harnessFactory.create("2026-03-10");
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

        ScenarioHarness h6 = harnessFactory.create("2026-03-01");
        Booking pendingOne = h6.create(h6.guest(MembershipLevel.REGULAR), h6.single,
                "2026-03-10", 2, false, false, false);
        long pendingOccupancy = h6.service.report(java.time.YearMonth.of(2026, 3)).bookedRoomNights();
        String overlappingPending = attempt(() -> h6.create(h6.guest(MembershipLevel.REGULAR), h6.single,
                "2026-03-11", 2, false, false, false));
        String payment = h6.service.pay(pendingOne.id()).isSuccessful() ? "APPROVED" : "DECLINED";
        long confirmedOccupancy = h6.service.report(java.time.YearMonth.of(2026, 3)).bookedRoomNights();
        add("U6", "0; REJECTED; APPROVED; CONFIRMED; 2",
                pendingOccupancy + "; " + overlappingPending + "; " + payment + "; "
                        + pendingOne.status().name() + "; " + confirmedOccupancy);

        ScenarioHarness h7 = harnessFactory.create("2026-03-10");
        Booking cancelled = h7.create(h7.guest(MembershipLevel.REGULAR), h7.single,
                "2026-03-10", 1, false, false, false);
        h7.service.pay(cancelled.id());
        h7.service.cancel(cancelled.id());
        Booking overlapping = new BookingBuilder(h7.clock, new StandardVatPolicy())
                .guest(h7.guest(MembershipLevel.REGULAR)).room(h7.single)
                .stay(new DateRange(LocalDate.parse("2026-03-10"), LocalDate.parse("2026-03-11")))
                .build(new StandardPricingPolicy());
        overlapping.confirmPayment(new PaymentReceipt("TEST", "external-test-booking"));
        h7.bookings.save(overlapping);
        String cancellationUndo = attempt(h7.service::undo);
        add("U7", "REJECTED; CANCELLED", cancellationUndo + "; " + cancelled.status().name());
    }

    private void add(String id, String expected, String actual) { add(id, expected, actual, ""); }
    private void add(String id, String expected, String actual, String message) {
        results.add(new String[]{id, expected, actual, message == null ? "" : message});
    }
    private String attempt(Runnable r) {
        lastMessage = "";
        try { r.run(); return "ACCEPTED"; }
        catch (RuntimeException e) { lastMessage = e.getMessage(); return "REJECTED"; }
    }

}
