package hotelhub.ui;

import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.pricing.PricingPolicy;
import hotelhub.scenario.AcceptanceScenarios;
import hotelhub.service.HotelService;
import hotelhub.time.AdjustableClock;
import hotelhub.report.MonthlyReport;
import hotelhub.exception.InvalidUserInputException;
import hotelhub.exception.InvalidEmailException;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.Set;

public final class HotelConsoleMenu implements Menu {
    private final HotelService service;
    private final Set<String> paymentProviders;
    private final Map<String, PricingPolicy> pricingPolicies;
    private final Scanner in;
    private final PrintStream out;
    private final AdjustableClock clock;
    private final AcceptanceScenarios acceptanceScenarios;

    public HotelConsoleMenu(HotelService service, Set<String> paymentProviders,
                            Map<String, PricingPolicy> pricingPolicies, AdjustableClock clock,
                            AcceptanceScenarios acceptanceScenarios,
                            Scanner input, PrintStream output) {
        this.service = Objects.requireNonNull(service);
        this.paymentProviders = Set.copyOf(paymentProviders);
        this.pricingPolicies = Map.copyOf(pricingPolicies);
        this.clock = Objects.requireNonNull(clock);
        this.acceptanceScenarios = Objects.requireNonNull(acceptanceScenarios);
        this.in = Objects.requireNonNull(input);
        this.out = Objects.requireNonNull(output);
    }

    @Override public String title() { return "HotelHub roles and acceptance scenarios"; }

    @Override public void open() {
        boolean done = false;
        while (!done) {
            out.println("\n1 Receptionist  2 Housekeeping  3 Manager  4 Run acceptance scenarios  0 Back");
            try {
                switch (read(" > ")) {
                    case "1" -> receptionist();
                    case "2" -> housekeeping();
                    case "3" -> manager();
                    case "4" -> acceptanceScenarios.run(out);
                    case "0" -> done = true;
                    default -> out.println("Invalid choice");
                }
            } catch (RuntimeException exception) {
                out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void receptionist() {
        boolean back = false;
        while (!back) {
            out.println("\nReception: 1 List rooms 2 Create booking 3 Pay 4 Check in 5 Check out "
                    + "6 Cancel 7 No-show 8 List bookings 9 Undo 10 Redo 0 Back");
            try {
                switch (read("> ")) {
                    case "1" -> listRooms();
                    case "2" -> createBooking();
                    case "3" -> out.println(service.pay(read("Booking id: ")).message());
                    case "4" -> service.checkIn(read("Booking id: "));
                    case "5" -> service.checkOut(read("Booking id: "));
                    case "6" -> out.println("Refund: " + service.cancel(read("Booking id: ")));
                    case "7" -> service.markNoShow(read("Booking id: "));
                    case "8" -> listBookings();
                    case "9" -> service.undo();
                    case "10" -> service.redo();
                    case "0" -> back = true;
                    default -> out.println("Invalid choice");
                }
            } catch (RuntimeException exception) {
                out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void listRooms() {
        service.allRooms().forEach(room -> out.println(room.number() + " " + room.typeName() + " " + room.status()));
    }

    private void listBookings() {
        service.allBookings().forEach(booking -> out.println(booking.id() + " " + booking.guest().name() + " "
                + booking.room().number() + " " + booking.stay() + " " + booking.status() + " " + booking.total()));
    }

    private void createBooking() {
        Guest guest = new Guest(read("Guest name: "), readEmail(),
                read("Phone (optional): "), readMembershipLevel());
        String roomNumber = read("Room number: ");
        DateRange stay = new DateRange(readDate("Check-in YYYY-MM-DD: "),
                readDate("Check-out YYYY-MM-DD: "));
        Booking booking = service.create(guest, roomNumber, stay, yes("Extra bed? y/N: "),
                yes("Airport pickup? y/N: "), yes("Late checkout? y/N: "), read("Special requests: "));
        out.println("Created " + booking.id() + " total=" + booking.total() + " status=" + booking.status());
    }

    private Email readEmail() {
        while (true) {
            try {
                return new Email(read("Email: "));
            } catch (InvalidEmailException exception) {
                out.println("Invalid email. Enter an address like name@example.com.");
            }
        }
    }

    private void housekeeping() {
        out.println("Tasks: " + service.tasks());
        if (yes("Mark a room clean? y/N: ")) service.clean(read("Room number: "));
    }

    private void manager() {
        out.println("1 Standard pricing 2 Ramadan Offer 3 Payment provider 4 Monthly report 5 Set today's date");
        switch (read("> ")) {
            case "1" -> service.setPricing(pricingPolicies.get("STANDARD"));
            case "2" -> service.setPricing(pricingPolicies.get("RAMADAN"));
            case "3" -> { out.println(paymentProviders); service.setProvider(read("Provider: ").toUpperCase(Locale.ROOT)); }
            case "4" -> exportMonthlyReport();
            case "5" -> setToday();
            default -> out.println("Invalid choice");
        }
    }

    private void setToday() {
        LocalDate date = readDate("Demo date YYYY-MM-DD: ");
        clock.setToday(date);
        out.println("Today's date is now " + LocalDate.now(clock));
    }

    private void exportMonthlyReport() {
        YearMonth month;
        try {
            month = YearMonth.parse(read("Month YYYY-MM: "));
        } catch (DateTimeException exception) {
            throw new InvalidUserInputException("Enter a valid month in YYYY-MM format.");
        }
        MonthlyReport report = service.report(month);
        String text = "Month: " + month + "\nOccupancy: "
                + String.format(Locale.ROOT, "%.2f%%", report.occupancyRate())
                + "\nRevenue: " + report.revenue() + "\n";
        out.print(text);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("monthly-report-" + month + ".txt"), text);
        } catch (java.io.IOException exception) {
            out.println("Could not export report: " + exception.getMessage());
        }
    }

    private boolean yes(String prompt) { return read(prompt).equalsIgnoreCase("y"); }
    private MembershipLevel readMembershipLevel() {
        String input = read("Membership REGULAR/SILVER/GOLD: ").toUpperCase(Locale.ROOT);
        try {
            return MembershipLevel.valueOf(input);
        } catch (IllegalArgumentException exception) {
            throw new InvalidUserInputException("Membership must be REGULAR, SILVER, or GOLD.");
        }
    }
    private LocalDate readDate(String prompt) {
        try {
            return LocalDate.parse(read(prompt));
        } catch (DateTimeException exception) {
            throw new InvalidUserInputException("Enter a valid date in YYYY-MM-DD format.");
        }
    }
    private String read(String prompt) { out.print(prompt); return in.nextLine().trim(); }
}
