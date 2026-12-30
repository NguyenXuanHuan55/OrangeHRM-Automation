package orangehrm.function.pim;

import api.core.JsonBody;
import io.qameta.allure.Feature;
import orangehrm.UiBaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pojo.Person;
import utils.TestNames;

import java.util.List;

@Feature("PIM: employee list")
public class EmployeeListTest extends UiBaseTest {
    private Person person;
    private Person boss;
    private String jobTitle;
    private String status;
    private String unit;

    @BeforeClass(alwaysRun = true)
    public void prepareEmployee() {
        person = people.employee();
        boss = people.employee();
        people.supervises(boss, person);
        jobTitle = TestNames.unique("JT");
        int job = administration().jobTitles().create(JsonBody.of("title", jobTitle, "description", "", "specification", null, "note", "")).id();
        cleanup.add(() -> administration().jobTitles().delete(job));
        status = TestNames.unique("ES");
        int employment = administration().employmentStatuses().create(JsonBody.of("name", status)).id();
        cleanup.add(() -> administration().employmentStatuses().delete(employment));
        unit = TestNames.unique("SU");
        int subunit = administration().subunits().create(JsonBody.of("name", unit, "unitId", "", "description", "", "parentId", 1)).id();
        cleanup.add(() -> administration().subunits().deleteOne(subunit));
        pim().jobDetails(person.empNumber()).replace(JsonBody.of("joinedDate", null, "jobTitleId", job, "empStatusId", employment, "jobCategoryId",
                null, "subunitId", subunit, "locationId", null)).orFail();
    }

    @BeforeMethod(alwaysRun = true)
    public void openList() {
        page.openScreen("pim/viewEmployeeList");
    }

    private void verifyOnlyPersonFound(String by) {
        page.search();
        verifyEquals(page.column("Id"), List.of(person.employeeId()), "employees found by " + by);
    }

    @Test(groups = SMOKE_GROUP, description = "PIM-001 The list shows an employee with job title, status, unit and supervisor")
    public void columns() {
        page.enter("Employee Id", person.employeeId());
        verifyOnlyPersonFound("id");
        verifyEquals(page.recordCount(), "(1) Record Found", "count");
        verifyEquals(page.cell(person.employeeId(), "First (& Middle) Name"), person.firstName(), "first name");
        verifyEquals(page.cell(person.employeeId(), "Last Name"), person.lastName(), "last name");
        verifyEquals(page.cell(person.employeeId(), "Job Title"), jobTitle, "job title");
        verifyEquals(page.cell(person.employeeId(), "Employment Status"), status, "employment status");
        verifyEquals(page.cell(person.employeeId(), "Sub Unit"), unit, "unit");
        verifyEquals(page.cell(person.employeeId(), "Supervisor"), boss.shortName(), "supervisor");
    }

    @Test(description = "PIM-002 The list is searched by name, job title, status, unit and supervisor")
    public void filters() {
        page.pick("Employee Name", person.firstName(), person.shortName());
        verifyOnlyPersonFound("name");
        page.resetSearch();
        page.select("Job Title", jobTitle);
        verifyOnlyPersonFound("job title");
        page.resetSearch();
        page.select("Employment Status", status);
        verifyOnlyPersonFound("employment status");
        page.resetSearch();
        page.select("Sub Unit", unit);
        verifyOnlyPersonFound("unit");
        page.resetSearch();
        page.pick("Supervisor Name", boss.firstName(), boss.shortName());
        verifyOnlyPersonFound("supervisor");
    }

    @Test(description = "PIM-003 A former employee is found among the past employees only")
    public void pastEmployees() {
        Person former = people.formerEmployee();
        page.enter("Employee Id", former.employeeId());
        page.search();
        verifyEquals(page.rowCount(), 0, "among the current employees");
        verifyEquals(page.optionsOf("Include"), List.of("Current Employees Only", "Current and Past Employees", "Past Employees Only"), "choices");
        page.select("Include", "Past Employees Only");
        page.search();
        verifyEquals(page.column("Id"), List.of(former.employeeId()), "among the past employees");
        verifyTrue(page.cell(former.employeeId(), "Last Name").contains("(Past Employee)")
                || page.cell(former.employeeId(), "First (& Middle) Name").contains("(Past Employee)"), "The list marks a past employee");
    }

    @Test(description = "PIM-004 Reset empties the search and shows the whole list again")
    public void reset() {
        page.enter("Employee Id", "no such id");
        page.search();
        verifyEquals(page.recordCount(), "No Records Found", "count for an unknown id");
        page.resetSearch();
        verifyEquals(page.valueOf("Employee Id"), "", "employee id after Reset");
        verifyTrue(page.rowCount() > 1, "The whole list is back");
    }

    @Test(description = "PIM-005 The list is sorted by last name in both directions")
    public void sort() {
        for (String direction : List.of("Ascending", "Descending")) {
            page.sortBy("Last Name", direction);
            List<String> names = page.column("Last Name").stream().map(String::toLowerCase).toList();
            List<String> sorted = names.stream().sorted(direction.equals("Ascending") ? java.util.Comparator.naturalOrder()
                    : java.util.Comparator.reverseOrder()).toList();
            verifyEquals(names, sorted, "last names, " + direction);
        }
    }

    @Test(description = "PIM-006 The pencil opens the employee; the trash icon deletes them after a question")
    public void openAndDelete() {
        Person other = people.employee();
        page.enter("Employee Id", other.employeeId());
        page.search();
        page.clickDeleteInRow(other.employeeId());
        page.cancelDelete();
        page.editRow(other.employeeId());
        verifyEquals(page.currentScreen(), "pim/viewPersonalDetails/empNumber/" + other.empNumber(), "screen of the pencil");
        openList();
        page.enter("Employee Id", other.employeeId());
        page.search();
        page.clickDeleteInRow(other.employeeId());
        verifyEquals(page.confirmDelete(), "Successfully Deleted", "toast");
        verifyFalse(page.isRowShown(other.employeeId()), "The deleted employee is listed");
        verifyStatusOf(other, 422);
    }

    private void verifyStatusOf(Person other, int status) {
        verifyEquals(pim().employees().get(other.empNumber()).status(), status, "answer of the API for the deleted employee");
    }

    @Test(description = "PIM-007 A name that was typed but not picked from the suggestions is still searched")
    public void typedName() {
        verifyEquals(page.suggestions("Employee Name", "no such person"), List.of("No Records Found"), "suggestions for an unknown name");
        page.enter("Employee Name", person.firstName());
        page.search();
        verifyEquals(page.column("Id"), List.of(person.employeeId()), "employees found by a typed name");
    }
}
