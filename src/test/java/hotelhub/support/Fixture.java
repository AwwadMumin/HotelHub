package hotelhub.support;

import hotelhub.booking.BookingBuilder;
import hotelhub.model.*;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventListener;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.payment.*;
import hotelhub.refund.RefundPolicy;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.service.BookingService;

import java.time.*;
import java.util.*;

/** A booking service wired with in-memory fakes for pricing, payment, refunds and events. */
public class Fixture {
    public final InMemoryBookingRepository bookings = new InMemoryBookingRepository();
    public final List<BookingEvent> events = new ArrayList<>();
    public final Room room = new TestRoom("201", RoomStatus.AVAILABLE);
    public final Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"), null, MembershipLevel.REGULAR);
    public boolean declinePayments;
    public Money refundAmount = Money.of("174.00");
    public final BookingService service;

    public Fixture(LocalDate today) {
        PaymentGateway gateway = new PaymentGateway() {
            public PaymentResult charge(Money amount, String reference) {
                return declinePayments ? PaymentResult.declined("over limit")
                        : PaymentResult.success(new PaymentReceipt("fake", reference));
            }

            public PaymentResult refund(PaymentReceipt original, Money amount) {
                return PaymentResult.success(original);
            }
        };
        BookingEventPublisher publisher = new BookingEventPublisher() {
            public void subscribe(BookingEventListener listener) {
            }

            public void publish(BookingEvent event) {
                events.add(event);
            }
        };
        Map<MembershipLevel, RefundPolicy> refunds = new EnumMap<>(MembershipLevel.class);
        for (MembershipLevel level : MembershipLevel.values()) {
            refunds.put(level, (paid, checkIn, day) -> refundAmount);
        }
        Clock clock = Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new BookingService(bookings, gateway, refunds, publisher, clock);
    }

    public BookingBuilder builder() {
        return new BookingBuilder((r, stay, level, extras) -> Money.of("174.00"), bookings::nextId);
    }

    public Booking booking(int fromDay, int toDay) {
        return builder().guest(guest).room(room)
                .stay(LocalDate.of(2027, 3, fromDay), LocalDate.of(2027, 3, toDay)).build();
    }
}
