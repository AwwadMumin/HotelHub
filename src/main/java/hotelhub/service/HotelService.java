package hotelhub.service;

import hotelhub.housekeeping.HousekeepingTask;
import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Money;
import hotelhub.model.room.Room;
import hotelhub.payment.PaymentResult;
import hotelhub.pricing.PricingPolicy;
import hotelhub.refund.RefundPolicy;
import hotelhub.report.MonthlyReport;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

/** Thin application facade coordinating the focused domain services. */
public final class HotelService {
    private final BookingService bookings;
    private final PaymentService payments;
    private final HousekeepingService housekeeping;
    private final ReportService reports;

    public HotelService(BookingService bookings, PaymentService payments,
                        HousekeepingService housekeeping, ReportService reports) {
        this.bookings = Objects.requireNonNull(bookings);
        this.payments = Objects.requireNonNull(payments);
        this.housekeeping = Objects.requireNonNull(housekeeping);
        this.reports = Objects.requireNonNull(reports);
    }

    public void setPricing(PricingPolicy pricing) { bookings.setPricing(pricing); }
    public void setRefundPolicy(RefundPolicy refunds) { bookings.setRefundPolicy(refunds); }
    public void setProvider(String provider) { payments.setProvider(provider); }

    public Booking create(Guest guest, String roomNumber, DateRange stay,
                          boolean extraBed, boolean airportPickup,
                          boolean lateCheckout, String specialRequests) {
        return bookings.create(guest, roomNumber, stay, extraBed, airportPickup, lateCheckout, specialRequests);
    }

    public PaymentResult pay(String id) { return bookings.pay(id); }
    public Money cancel(String id) { return bookings.cancel(id); }
    public void checkIn(String id) { bookings.checkIn(id); }
    public void checkOut(String id) { bookings.checkOut(id); }
    public void markNoShow(String id) { bookings.markNoShow(id); }
    public void clean(String roomNumber) { housekeeping.clean(roomNumber); }
    public List<HousekeepingTask> tasks() { return housekeeping.tasks(); }
    public List<Booking> allBookings() { return bookings.allBookings(); }
    public List<Room> allRooms() { return bookings.allRooms(); }
    public void undo() { bookings.undo(); }
    public void redo() { bookings.redo(); }
    public MonthlyReport report(YearMonth month) { return reports.report(month); }
}
