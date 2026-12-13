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
import hotelhub.exception.RoomNotAvailableException;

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
                    case "3" -> pay();
                    case "4" -> service.checkIn(readBookingId());
                    case "5" -> service.checkOut(readBookingId());
                    case "6" -> out.println("Refund: " + service.cancel(readBookingId()));
                    case "7" -> service.markNoShow(readBookingId());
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

    /** Each invalid answer is asked again, so earlier answers are not lost. */
    private void createBooking() {
        Guest guest = new Guest(readName(), readEmail(),
                read("Phone (optional): "), readMembershipLevel());
        String roomNumber = readRoomNumber();
        DateRange stay = readStay();
        boolean extraBed = yes("Extra bed? y/N: ");
        boolean airportPickup = yes("Airport pickup? y/N: ");
        boolean lateCheckout = yes("Late checkout? y/N: ");
        String requests = read("Special requests: ");
        while (true) {
            try {
                Booking booking = service.create(guest, roomNumber, stay,
                        extraBed, airportPickup, lateCheckout, requests);
                out.println("Created " + booking.id() + " total=" + booking.total() + " status=" + booking.status());
                return;
            } catch (RoomNotAvailableException exception) {
                out.println(exception.getMessage() + ". Choose another room or other dates.");
                roomNumber = readRoomNumber();
                stay = readStay();
            }
        }
    }

    private void pay() {
        String id = readBookingId();
        var result = service.pay(id);
        if (!result.isSuccessful()) {
            out.println(result.message());
            return;
        }
        service.allBookings().stream().filter(booking -> booking.id().equals(id)).findFirst()
                .ifPresent(booking -> out.println(result.message() + ": paid " + booking.total() + " USD"));
    }

    private String readName() {
        while (true) {
            String name = read("Guest name: ");
            if (!name.isBlank()) return name;
            out.println("Guest name is required.");
        }
    }

    private String readRoomNumber() {
        while (true) {
            String number = read("Room number (0 to cancel): ");
            if (number.equals("0")) throw new InvalidUserInputException("Cancelled.");
            var room = service.allRooms().stream().filter(r -> r.number().equals(number)).findFirst();
            if (room.isEmpty()) {
                out.println("There is no room " + number + ". Use a number from the room list.");
            } else if (!room.get().status().isBookable()) {
                out.println("Room " + number + " is under maintenance.");
            } else {
                return number;
            }
        }
    }

    private DateRange readStay() {
        LocalDate checkIn = retryDate("Check-in YYYY-MM-DD: ");
        while (checkIn.isBefore(LocalDate.now(clock))) {
            out.println("Check-in date cannot be in the past.");
            checkIn = retryDate("Check-in YYYY-MM-DD: ");
        }
        LocalDate checkOut = retryDate("Check-out YYYY-MM-DD: ");
        while (!checkOut.isAfter(checkIn)) {
            out.println("Check-out must be after check-in.");
            checkOut = retryDate("Check-out YYYY-MM-DD: ");
        }
        return new DateRange(checkIn, checkOut);
    }

    private LocalDate retryDate(String prompt) {
        while (true) {
            try {
                return readDate(prompt);
            } catch (InvalidUserInputException exception) {
                out.println(exception.getMessage());
            }
        }
    }

    private String readBookingId() {
        while (true) {
            String id = read("Booking id (0 to cancel): ").toUpperCase(Locale.ROOT);
            if (id.equals("0")) throw new InvalidUserInputException("Cancelled.");
            if (service.allBookings().stream().anyMatch(booking -> booking.id().equals(id))) return id;
            out.println("Booking not found: " + id);
        }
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
        var tasks = service.tasks();
        if (tasks.isEmpty()) {
            out.println("No rooms need cleaning.");
            return;
        }
        out.println("Tasks: " + tasks);
        if (!yes("Mark a room clean? y/N: ")) return;
        while (true) {
            String number = read("Room number (0 to cancel): ");
            if (number.equals("0")) return;
            if (tasks.stream().anyMatch(task -> task.roomNumber().equals(number))) {
                service.clean(number);
                out.println("Room " + number + " is now clean.");
                return;
            }
            out.println("No cleaning task for room " + number + ". Choose one from the list.");
        }
    }

    private void manager() {
        while (true) {
            out.println("1 Standard pricing 2 Ramadan Offer 3 Payment provider 4 Monthly report 5 Set today's date 0 Back");
            switch (read("> ")) {
                case "1" -> { service.setPricing(pricingPolicies.get("STANDARD")); out.println("Standard pricing is now active."); }
                case "2" -> { service.setPricing(pricingPolicies.get("RAMADAN")); out.println("Ramadan Offer is now active."); }
                case "3" -> changeProvider();
                case "4" -> exportMonthlyReport();
                case "5" -> setToday();
                case "0" -> { }
                default -> { out.println("Invalid choice"); continue; }
            }
            return;
        }
    }

    private void changeProvider() {
        out.println(paymentProviders);
        while (true) {
            String provider = read("Provider (0 to cancel): ").toUpperCase(Locale.ROOT);
            if (provider.equals("0")) return;
            if (paymentProviders.contains(provider)) {
                service.setProvider(provider);
                out.println("Payment provider is now " + provider + ".");
                return;
            }
            out.println("Unknown provider. Choose one from the list.");
        }
    }

    private void setToday() {
        while (true) {
            String input = read("Demo date YYYY-MM-DD (0 to cancel): ");
            if (input.equals("0")) return;
            try {
                clock.setToday(LocalDate.parse(input));
                out.println("Today's date is now " + LocalDate.now(clock));
                return;
            } catch (DateTimeException exception) {
                out.println("Enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    private void exportMonthlyReport() {
        YearMonth month = null;
        while (month == null) {
            String input = read("Month YYYY-MM (0 to cancel): ");
            if (input.equals("0")) return;
            try {
                month = YearMonth.parse(input);
            } catch (DateTimeException exception) {
                out.println("Enter a valid month in YYYY-MM format.");
            }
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
        while (true) {
            String input = read("Membership REGULAR/SILVER/GOLD: ").toUpperCase(Locale.ROOT);
            try {
                return MembershipLevel.valueOf(input);
            } catch (IllegalArgumentException exception) {
                out.println("Membership must be REGULAR, SILVER, or GOLD.");
            }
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
