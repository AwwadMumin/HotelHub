package hotelhub.ui;

import hotelhub.booking.BookingBuilder;
import hotelhub.command.*;
import hotelhub.exception.BookingValidationException;
import hotelhub.exception.HotelException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.housekeeping.HousekeepingTasks;
import hotelhub.model.*;
import hotelhub.model.room.Room;
import hotelhub.payment.PaymentResult;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.GuestRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.service.BookingService;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Supplier;

public class ReceptionistMenu implements Menu {
    private final Scanner in;
    private final PrintStream out;
    private final BookingService service;
    private final CommandHistory history;
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final GuestRepository guests;
    private final Supplier<BookingBuilder> builders;
    private final HousekeepingTasks housekeeping;
    private final Map<String, Action> actions = new LinkedHashMap<>();

    private record Action(String label, Runnable body) {
    }

    public ReceptionistMenu(Scanner in, PrintStream out, BookingService service, CommandHistory history,
                            BookingRepository bookings, RoomRepository rooms, GuestRepository guests,
                            Supplier<BookingBuilder> builders, HousekeepingTasks housekeeping) {
        this.in = in;
        this.out = out;
        this.service = service;
        this.history = history;
        this.bookings = bookings;
        this.rooms = rooms;
        this.guests = guests;
        this.builders = builders;
        this.housekeeping = housekeeping;
        add("List rooms", this::listRooms);
        add("List bookings", this::listBookings);
        add("Register guest", this::registerGuest);
        add("Create booking", this::createBooking);
        add("Pay booking", this::pay);
        add("Check in", () -> run(new CheckInCommand(service, askBooking())));
        add("Check out", () -> run(new CheckOutCommand(service, housekeeping, askBooking())));
        add("Cancel booking", this::cancel);
        add("Mark no-show", () -> service.markNoShow(askBooking()));
        add("Undo", this::undo);
        add("Redo", this::redo);
    }

    private void add(String label, Runnable body) {
        actions.put(String.valueOf(actions.size() + 1), new Action(label, body));
    }

    @Override
    public String title() {
        return "Receptionist";
    }

    @Override
    public void open() {
        while (true) {
            out.println("\n--- Receptionist ---");
            actions.forEach((key, action) -> out.println(key + ") " + action.label()));
            out.println("0) Back");
            out.print("> ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            if (choice.equals("0")) {
                return;
            }
            perform(choice);
        }
    }

    private void perform(String choice) {
        Action action = actions.get(choice);
        if (action == null) {
            out.println("Invalid choice");
            return;
        }
        try {
            action.body().run();
        } catch (HotelException | IllegalArgumentException e) {
            out.println(e.getMessage());
        } catch (DateTimeParseException e) {
            out.println("Dates must look like 2027-03-10");
        }
    }

    private void listRooms() {
        rooms.findAll().forEach(room -> out.println(room.number() + "  " + room.status()));
    }

    private void listBookings() {
        bookings.findAll().forEach(b -> out.println(b.id() + "  " + b.status() + "  room " + b.room().number()
                + "  " + b.stay().checkIn() + " to " + b.stay().checkOut() + "  " + b.guest().name()
                + "  total " + b.total()));
    }

    private void registerGuest() {
        String name = ask("Name");
        Email email = new Email(ask("Email"));
        String phone = ask("Phone (optional)");
        MembershipLevel level = MembershipLevel.valueOf(ask("Level (REGULAR/SILVER/GOLD)").toUpperCase(Locale.ROOT));
        guests.save(new Guest(name, email, phone, level));
        out.println("Guest registered");
    }

    private void createBooking() {
        Guest guest = guests.findByEmail(new Email(ask("Guest email")))
                .orElseThrow(() -> new BookingValidationException("No guest with that email; register first"));
        String number = ask("Room number");
        Room room = rooms.findByNumber(number)
                .orElseThrow(() -> new RoomNotAvailableException("there is no room " + number));
        BookingBuilder builder = builders.get().guest(guest).room(room)
                .stay(LocalDate.parse(ask("Check-in (yyyy-mm-dd)")), LocalDate.parse(ask("Check-out (yyyy-mm-dd)")));
        for (Extra extra : Extra.values()) {
            if (ask("Add " + extra + "? (y/n)").equalsIgnoreCase("y")) {
                builder.extra(extra);
            }
        }
        Booking booking = builder.specialRequests(ask("Special requests (optional)")).build();
        history.execute(new CreateBookingCommand(service, bookings, booking));
        out.println("Created " + booking.id() + ", total " + booking.total());
    }

    private void pay() {
        Booking booking = askBooking();
        PaymentResult result = service.pay(booking);
        out.println(result.isSuccessful()
                ? "Payment succeeded; booking " + booking.id() + " is " + booking.status()
                : "Payment declined: " + result.message() + "; booking stays " + booking.status());
    }

    private void cancel() {
        CancelBookingCommand command = new CancelBookingCommand(service, askBooking());
        run(command);
        out.println("Refund: " + command.refund());
    }

    private void run(Command command) {
        history.execute(command);
        out.println("Done: " + command.description());
    }

    private void undo() {
        out.println(history.undo().map(c -> "Undone: " + c.description()).orElse("Nothing to undo"));
    }

    private void redo() {
        out.println(history.redo().map(c -> "Redone: " + c.description()).orElse("Nothing to redo"));
    }

    private Booking askBooking() {
        String id = ask("Booking id").toUpperCase(Locale.ROOT);
        return bookings.findById(id)
                .orElseThrow(() -> new BookingValidationException("No booking " + id));
    }

    private String ask(String prompt) {
        out.print(prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }
}
