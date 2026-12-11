package hotelhub.booking;

import hotelhub.booking.state.States;
import hotelhub.exception.IncompleteBookingException;
import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Money;
import hotelhub.model.room.Room;
import hotelhub.pricing.PricingContext;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.StandardVatPolicy;
import hotelhub.pricing.VatPolicy;
import hotelhub.pricing.extras.AirportPickup;
import hotelhub.pricing.extras.BasePriceCalculator;
import hotelhub.pricing.extras.ExtraBed;
import hotelhub.pricing.extras.LateCheckout;
import hotelhub.pricing.extras.PriceCalculator;
import java.time.Clock;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/** Collects required booking values and optional extras before creating a booking. */
public final class BookingBuilder {
    private static final AtomicLong NEXT_ID = new AtomicLong(1);

    private Guest guest;
    private Room room;
    private DateRange stay;
    private boolean extraBed;
    private boolean airportPickup;
    private boolean lateCheckout;
    private String specialRequests = "";
    private final Clock clock;

    public BookingBuilder(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder stay(DateRange stay) {
        this.stay = stay;
        return this;
    }

    public BookingBuilder extraBed(boolean extraBed) {
        this.extraBed = extraBed;
        return this;
    }

    public BookingBuilder airportPickup(boolean airportPickup) {
        this.airportPickup = airportPickup;
        return this;
    }

    public BookingBuilder lateCheckout(boolean lateCheckout) {
        this.lateCheckout = lateCheckout;
        return this;
    }

    public BookingBuilder specialRequests(String specialRequests) {
        this.specialRequests = specialRequests == null ? "" : specialRequests;
        return this;
    }

    public Booking build(PricingPolicy pricingPolicy) {
        return build(pricingPolicy, new StandardVatPolicy());
    }

    public Booking build(PricingPolicy pricingPolicy, VatPolicy vatPolicy) {
        if (guest == null || room == null || stay == null) {
            throw new IncompleteBookingException("Guest, room and dates are required");
        }

        PriceCalculator calculator = new BasePriceCalculator(room, stay.nights());
        if (extraBed) {
            calculator = new ExtraBed(calculator, stay.nights());
        }
        if (airportPickup) {
            calculator = new AirportPickup(calculator);
        }
        if (lateCheckout) {
            calculator = new LateCheckout(calculator);
        }

        PricingContext context = new PricingContext(stay.checkIn(), stay.nights(), guest.level());
        Money adjustedPrice = pricingPolicy.apply(calculator.calculate(), context);
        Money total = vatPolicy.apply(adjustedPrice);
        String id = "B" + NEXT_ID.getAndIncrement();
        return new Booking(id, guest, room, stay, total, States.PENDING, specialRequests, clock);
    }
}
