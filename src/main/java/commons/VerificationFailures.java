package commons;

import org.testng.ITestResult;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe store of soft-assertion failures, grouped by test result.
 */
public final class VerificationFailures {
    private static final VerificationFailures INSTANCE = new VerificationFailures();

    private final Map<ITestResult, List<Throwable>> failures = new ConcurrentHashMap<>();

    private VerificationFailures() {
    }

    public static VerificationFailures getFailures() {
        return INSTANCE;
    }

    public List<Throwable> getFailuresForTest(ITestResult result) {
        List<Throwable> exceptions = failures.get(result);
        return exceptions == null ? List.of() : List.copyOf(exceptions);
    }

    public void addFailureForTest(ITestResult result, Throwable throwable) {
        failures.computeIfAbsent(result, key -> new CopyOnWriteArrayList<>()).add(throwable);
    }

    public void clearFailuresForTest(ITestResult result) {
        failures.remove(result);
    }
}
