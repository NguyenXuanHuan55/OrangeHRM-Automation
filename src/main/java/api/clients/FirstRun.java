package api.clients;

import api.core.ApiSession;
import api.core.JsonBody;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * What an administrator sets once after the installation: without the start of the leave period and the first day of the week of the
 * timesheets, the Leave and the Time module answer 403.
 */
public final class FirstRun {
    private static final AtomicBoolean DONE = new AtomicBoolean();

    private FirstRun() {
    }

    public static void prepare() {
        if (DONE.getAndSet(true)) {
            return;
        }
        LeaveApi leave = new LeaveApi(ApiSession.admin());
        if (!leave.leavePeriod().list().meta().path("leavePeriodDefined").asBoolean()) {
            leave.leavePeriod().replace(JsonBody.of("startMonth", 1, "startDay", 1)).orFail();
        }
        TimeApi time = new TimeApi(ApiSession.admin());
        if (time.customers().list("limit", 1).status() == 403) {
            time.timesheetPeriod().replace(JsonBody.of("startDay", 1)).orFail();
        }
        AdminApi admin = new AdminApi(ApiSession.admin());
        if (admin.emailConfiguration().list().field("smtpHost").isEmpty()) {
            // The mail server of docker-compose.yml: it keeps every email and sends none on
            admin.emailConfiguration().replace(JsonBody.of("mailType", "smtp", "sentAs", "hr@example.com", "smtpHost", "mail", "smtpPort", 1025,
                    "smtpUsername", "", "smtpPassword", "", "smtpAuthType", "none", "smtpSecurityType", "none")).orFail();
        }
    }
}
