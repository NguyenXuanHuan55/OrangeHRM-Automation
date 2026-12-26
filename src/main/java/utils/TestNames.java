package utils;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/** Names no other test and no other run uses. All start with AUTO, so what a stopped run left behind is easy to see and to remove. */
public final class TestNames {
    public static final String PREFIX = "AUTO-";
    // Five random characters, then a counter: "AUTO-JOB-K3Z9Q0A". Two runs at the same time get different ones
    private static final String RUN = ThreadLocalRandom.current().ints(5, 0, 36).mapToObj(digit -> Integer.toString(digit, 36))
            .collect(Collectors.joining()).toUpperCase(Locale.ROOT);
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestNames() {
    }

    public static String unique(String what) {
        return PREFIX + what + "-" + id();
    }

    /** A unique text of exactly this length. */
    public static String ofLength(int length) {
        String start = id();
        return start.length() >= length ? start.substring(start.length() - length) : start + "x".repeat(length - start.length());
    }

    /** A password of this length that is strong enough: a refusal is about the length. */
    public static String strongPassword(int length) {
        return "Auto@Test1".repeat(length / 10 + 1).substring(0, length);
    }

    /** At most 8 characters, for an employee id or a username. */
    public static String id() {
        String number = Integer.toString(COUNTER.incrementAndGet(), 36).toUpperCase(Locale.ROOT);
        return RUN + (number.length() == 1 ? "0" : "") + number;
    }
}
