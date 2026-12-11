package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.report.MonthlyReport;
import java.time.YearMonth;
import java.util.Objects;

/** Calculates monthly occupancy and revenue reports. */
public final class ReportService {
    private final RoomRepository rooms;
    private final BookingRepository bookings;
    public ReportService(RoomRepository rooms, BookingRepository bookings) {
        this.rooms = Objects.requireNonNull(rooms);
        this.bookings = Objects.requireNonNull(bookings);
    }
    public MonthlyReport report(YearMonth month) {
        long roomNights=0; Money revenue=Money.ZERO;
        for (Booking booking : bookings.findAll()) {
            long start=Math.max(booking.stay().checkIn().toEpochDay(),month.atDay(1).toEpochDay());
            long end=Math.min(booking.stay().checkOut().toEpochDay(),month.plusMonths(1).atDay(1).toEpochDay());
            if(booking.countsTowardOccupancy()&&end>start) roomNights+=end-start;
            if(YearMonth.from(booking.stay().checkIn()).equals(month))
                revenue = revenue.plus(booking.revenueContribution(booking.refundAmount()));
        }
        int roomCount=rooms.findAll().size();
        double rate=roomCount==0?0:100.0*roomNights/(roomCount*month.lengthOfMonth());
        return new MonthlyReport(month, roomNights, rate, revenue.round());
    }
}
