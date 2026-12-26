package utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Dates that stay valid whenever the tests run. The working days are in the next year, inside the last leave period the app offers:
 * a leave there is always "Scheduled" and never "Taken".
 */
public final class Dates {
    private Dates() {
    }

    public static int nextYear() {
        return LocalDate.now().getYear() + 1;
    }

    /** The first Monday of a month of the next year, plus some days: workday(3, 0) Monday, workday(3, 4) Friday, workday(3, 5) Saturday. */
    public static LocalDate workday(int month, int daysAfterMonday) {
        return LocalDate.of(nextYear(), month, 1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY)).plusDays(daysAfterMonday);
    }

    public static LocalDate firstOfNextYear() {
        return LocalDate.of(nextYear(), 1, 1);
    }

    public static LocalDate lastOfNextYear() {
        return LocalDate.of(nextYear(), 12, 31);
    }
}
