package api.clients;

import api.core.ApiSession;
import api.core.JsonBody;
import api.core.Resource;
import io.qameta.allure.Step;
import pojo.Person;
import utils.Cleanup;
import utils.TestNames;

import java.util.Map;

/** Employees and accounts a test needs before it starts. What it makes is deleted by the test class. */
public final class People {
    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_ESS = 2;
    /** The password of every account the tests make, on this local copy only. */
    public static final String PASSWORD = "Auto@Test123";

    private final Cleanup cleanup;

    public People(Cleanup cleanup) {
        this.cleanup = cleanup;
    }

    private static Resource employees() {
        return new PimApi(ApiSession.admin()).employees();
    }

    private static Resource users() {
        return new AdminApi(ApiSession.admin()).users();
    }

    @Step("Prepare an employee")
    public Person employee() {
        String id = TestNames.id();
        return employee("Auto" + id, "", "Tester");
    }

    @Step("Prepare the employee {firstName} {middleName} {lastName}")
    public Person employee(String firstName, String middleName, String lastName) {
        String employeeId = TestNames.id();
        int empNumber = employees().create(JsonBody.of("firstName", firstName, "middleName", middleName, "lastName", lastName,
                "employeeId", employeeId)).orFail().data().path("empNumber").asInt();
        cleanup.add(() -> employees().delete(empNumber));
        return new Person(empNumber, employeeId, firstName, middleName, lastName, 0, "", "");
    }

    /** An employee who can log in and sees only their own data. */
    public Person employeeWithAccount() {
        return withAccount(employee(), ROLE_ESS);
    }

    public Person administrator() {
        return withAccount(employee(), ROLE_ADMIN);
    }

    @Step("Prepare an account for {person}")
    public Person withAccount(Person person, int role) {
        String username = "auto." + TestNames.id().toLowerCase();
        int userId = users().create(Map.of("username", username, "password", PASSWORD, "status", true, "userRoleId", role,
                "empNumber", person.empNumber())).id();
        cleanup.add(() -> users().delete(userId));
        return new Person(person.empNumber(), person.employeeId(), person.firstName(), person.middleName(), person.lastName(), userId,
                username, PASSWORD);
    }

    /** Someone who has left: with an account, terminated in the past. */
    public Person formerEmployee() {
        Person person = employeeWithAccount();
        terminate(person);
        return person;
    }

    @Step("Terminate {person}")
    public void terminate(Person person) {
        PimApi pim = new PimApi(ApiSession.admin());
        int reason = Integer.parseInt(pim.terminationReasons().list("limit", 1).column("id").get(0));
        pim.terminations(person.empNumber()).create(JsonBody.of("terminationReasonId", reason, "date", "2026-01-31", "note", null)).orFail();
    }

    /** Makes the first one the supervisor of the second. */
    @Step("Make {supervisor} the supervisor of {subordinate}")
    public void supervises(Person supervisor, Person subordinate) {
        new PimApi(ApiSession.admin()).supervisors(subordinate.empNumber())
                .create(JsonBody.of("empNumber", supervisor.empNumber(), "reportingMethodId", 1)).orFail();
    }

    public static ApiSession logIn(Person person) {
        return ApiSession.logIn(person.username(), person.password());
    }
}
