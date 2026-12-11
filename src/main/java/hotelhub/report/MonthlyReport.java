package hotelhub.report;

import hotelhub.model.Money;
import java.time.YearMonth;

/** Revenue and occupancy totals for one calendar month. */
public record MonthlyReport(YearMonth month, long bookedRoomNights,
                            double occupancyRate, Money revenue) { }
