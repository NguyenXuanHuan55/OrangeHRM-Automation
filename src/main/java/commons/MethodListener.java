package commons;

import java.util.List;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.Reporter;
import org.testng.internal.Utils;

public class MethodListener implements IInvokedMethodListener {
    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult result) {
        // A service beside the app (mail, LDAP, OpenID) that does not answer: its tests are skipped with the reason, instead of failing
        // one by one (Preflight)
        String[] groups = method.isTestMethod() ? method.getTestMethod().getGroups() : new String[0];
        String reason = Preflight.skipReason(groups);
        if (reason != null) {
            throw new SkipException(reason);
        }
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        Reporter.setCurrentTestResult(result);
        if (method.isTestMethod()) {
            VerificationFailures allFailures = VerificationFailures.getFailures();
            if (result.getStatus() == ITestResult.SKIP) {
                // a skipped test (SkipException, a service that is down) stays skipped: its exception is not a failure to merge
                allFailures.clearFailuresForTest(result);
                return;
            }

            // Add an existing failure for the result to the failure list.
            if (result.getThrowable() != null) {
                allFailures.addFailureForTest(result, result.getThrowable());
            }

            List<Throwable> failures = allFailures.getFailuresForTest(result);
            allFailures.clearFailuresForTest(result);
            int size = failures.size();

            if (size > 0) {
                result.setStatus(ITestResult.FAILURE);
                if (size == 1) {
                    result.setThrowable(failures.get(0));
                } else {
                    StringBuilder message = new StringBuilder("Multiple failures (").append(size).append("):\n");
                    for (int i = 0; i < size - 1; i++) {
                        message.append("Failure ").append(i + 1).append(" of ").append(size).append("\n");
                        message.append(Utils.longStackTrace(failures.get(i), false)).append("\n");
                    }
                    Throwable last = failures.get(size - 1);
                    message.append("Failure ").append(size).append(" of ").append(size).append("\n");
                    message.append(last.toString());
                    // Only verification failures -> AssertionError, so reports show "failed";
                    // if a technical error (timeout, missing element...) is among them, keep "broken".
                    boolean onlyAssertions = failures.stream().allMatch(AssertionError.class::isInstance);
                    Throwable merged = onlyAssertions
                            ? new AssertionError(message.toString())
                            : new RuntimeException(message.toString());
                    merged.setStackTrace(last.getStackTrace());
                    result.setThrowable(merged);
                }
            }
        }
    }
}
