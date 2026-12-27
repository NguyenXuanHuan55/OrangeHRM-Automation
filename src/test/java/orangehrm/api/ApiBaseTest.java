package orangehrm.api;

import api.clients.FirstRun;
import api.clients.People;
import api.core.ApiResponse;
import commons.TestCaseBase;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeSuite;
import orangehrm.Clients;
import utils.Cleanup;

/** What every API test shares. No browser; the soft assertions are the ones of the UI tests (commons.TestCaseBase). */
public abstract class ApiBaseTest extends TestCaseBase implements Clients {
    protected final Cleanup cleanup = new Cleanup();
    protected final People people = new People(cleanup);

    @BeforeSuite(alwaysRun = true)
    public void setUpApplication() {
        FirstRun.prepare();
    }

    @AfterClass(alwaysRun = true)
    public void removeTestData() {
        cleanup.run();
    }

    protected void verifyStatus(ApiResponse answer, int expected) {
        verifyEquals(answer.status(), expected, "status of " + answer);
    }

    /** 422, and the answer names the field. */
    protected void verifyRefuses(ApiResponse answer, String field) {
        verifyStatus(answer, 422);
        verifyTrue(answer.invalidFields().contains(field), "The answer names " + field + ", but it names " + answer.invalidFields());
    }
}
