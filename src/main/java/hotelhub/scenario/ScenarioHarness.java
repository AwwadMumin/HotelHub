package hotelhub.scenario;

import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.room.Room;
import hotelhub.notification.SimpleBookingEventPublisher;
import hotelhub.service.HotelService;
import hotelhub.booking.BookingBuilder;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.StandardVatPolicy;
import hotelhub.model.Money;
import java.time.Clock;
import java.time.LocalDate;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import hotelhub.notification.ConsoleAuditListener;
import hotelhub.notification.ConsoleEmailListener;
import hotelhub.notification.ConsoleHousekeepingListener;
import hotelhub.notification.ConsoleSmsListener;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.repository.InMemoryRoomRepository;

/** Scenario-facing view of an isolated, pre-wired application fixture. */
public final class ScenarioHarness {
    final InMemoryRoomRepository rooms;
    final InMemoryBookingRepository bookings;
    final Room single;
    final Room dbl;
    final Room suite;
    final SimpleBookingEventPublisher publisher;
    final HotelService service;
    final Clock clock;

    ScenarioHarness(InMemoryRoomRepository rooms, InMemoryBookingRepository bookings,
                    Room single, Room dbl, Room suite, SimpleBookingEventPublisher publisher,
                    HotelService service, Clock clock) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.single = single;
        this.dbl = dbl;
        this.suite = suite;
        this.publisher = publisher;
        this.service = service;
        this.clock = clock;
    }

    Guest guest(MembershipLevel level) { return guest(level, null); }

    Guest guest(MembershipLevel level, String phone) {
        return new Guest("Scenario Guest", new Email("guest@example.com"), phone, level);
    }

    Booking create(Guest guest, Room room, String date, int nights,
                   boolean bed, boolean pickup, boolean late) {
        LocalDate start = LocalDate.parse(date);
        return service.create(guest, room.number(), new DateRange(start, start.plusDays(nights)),
                bed, pickup, late, "");
    }

    String price(Room room, Guest guest, String date, int nights, boolean bed,
                 boolean pickup, boolean late, PricingPolicy policy) {
        LocalDate checkIn = LocalDate.parse(date);
        DateRange stay = new DateRange(checkIn, checkIn.plusDays(nights));
        Booking booking = new BookingBuilder(clock, new StandardVatPolicy())
                .guest(guest).room(room).stay(stay).extraBed(bed)
                .airportPickup(pickup).lateCheckout(late).build(policy);
        return booking.total().toString();
    }

    /** Subscribes the real notification listeners and captures what they send. */
    ScenarioHarnessFactory.NoticeCounts subscribe() {
        ByteArrayOutputStream sent = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(sent, true, StandardCharsets.UTF_8);
        publisher.subscribe(new ConsoleEmailListener(out));
        publisher.subscribe(new ConsoleSmsListener(out));
        publisher.subscribe(new ConsoleHousekeepingListener(out));
        publisher.subscribe(new ConsoleAuditListener(out));
        return new ScenarioHarnessFactory.NoticeCounts(sent);
    }
}
