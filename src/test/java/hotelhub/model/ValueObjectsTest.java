package hotelhub.model;

import hotelhub.exception.InvalidEmailException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValueObjectsTest {
    @Test
    void moneyRoundsOnlyWhenAsked() {
        Money total = Money.of("1510")
                .times(new BigDecimal("1.20"))
                .times(new BigDecimal("0.90"))
                .times(new BigDecimal("0.90"))
                .times(new BigDecimal("1.16"));
        assertEquals(0, new BigDecimal("1702.5552").compareTo(total.amount()));
        assertEquals(Money.of("1702.56"), total.round());
    }

    @Test
    void stayMayStartOnPreviousCheckOutDay() {
        DateRange booked = range(10, 13);
        assertTrue(booked.overlaps(range(12, 14)));
        assertFalse(booked.overlaps(range(13, 15)));
        assertEquals(3, booked.nights());
        assertThrows(IllegalArgumentException.class, () -> range(10, 10));
    }

    @Test
    void rejectsInvalidEmail() {
        assertThrows(InvalidEmailException.class, () -> new Email("ahmad.mail.com"));
    }

    @Test
    void emailAndStayUseReadableDisplayValues() {
        assertEquals("ahmad@mail.com", new Email("ahmad@mail.com").toString());
        assertEquals("2027-03-10 to 2027-03-13", range(10, 13).toString());
    }

    private static DateRange range(int from, int to) {
        return new DateRange(LocalDate.of(2027, 3, from), LocalDate.of(2027, 3, to));
    }
}
