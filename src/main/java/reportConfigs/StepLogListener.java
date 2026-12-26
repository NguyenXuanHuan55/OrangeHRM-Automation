package reportConfigs;

import io.qameta.allure.listener.StepLifecycleListener;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Writes every Allure @Step to the log, so page objects describe a business step once
 * and it shows up both in the Allure report and in the log file. Nested steps are indented.
 * Registered through META-INF/services/io.qameta.allure.listener.StepLifecycleListener.
 */
public class StepLogListener implements StepLifecycleListener {
    private static final Logger log = LogManager.getLogger("STEP");
    private static final ThreadLocal<Integer> depth = ThreadLocal.withInitial(() -> 0);

    @Override
    public void beforeStepStart(StepResult result) {
        log.info("{}{}", indent(), result.getName());
        depth.set(depth.get() + 1);
    }

    @Override
    public void afterStepStop(StepResult result) {
        depth.set(Math.max(0, depth.get() - 1));
        if (result.getStatus() != null && result.getStatus() != Status.PASSED) {
            log.warn("{}{} -> {}", indent(), result.getName(), result.getStatus());
        }
    }

    private static String indent() {
        return "  ".repeat(depth.get());
    }
}
