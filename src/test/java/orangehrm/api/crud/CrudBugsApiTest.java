package orangehrm.api.crud;

import api.core.ApiResponse;
import api.core.JsonBody;
import api.core.Resource;
import database.Database;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import orangehrm.api.ApiBaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pojo.Person;
import utils.TestNames;

import java.util.List;
import java.util.Map;

/** The rules of CrudApiTest that an open bug breaks. These tests fail until the bug is fixed. */
@Feature("API: rules every record shares")
public class CrudBugsApiTest extends ApiBaseTest {
    private final CrudSpecs specs = new CrudSpecs(people, cleanup);

    @Issue("BUG-001")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-CRUD-013 One education record of an employee can be deleted, the others stay")
    public void deleteOneEducation() {
        int education = administration().educations().create(JsonBody.of("name", TestNames.unique("ED"))).id();
        cleanup.add(() -> administration().educations().delete(education));
        Person employee = people.employee();
        Resource records = pim().educations(employee.empNumber());
        int first = records.create(JsonBody.of("educationId", education, "institute", "First school")).id();
        int second = records.create(JsonBody.of("educationId", education, "institute", "Second school")).id();

        verifyStatus(records.delete(first), 200);
        verifyEquals(records.list().column("id"), List.of(String.valueOf(second)), "records left");
        verifyEquals(Database.count("ohrm_emp_education", "id = ?", first), 0, "rows of the deleted record in the database");
    }

    @Issue("BUG-002")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-CRUD-014 A pay grade name of 100 characters is saved")
    public void longPayGradeName() {
        String name = TestNames.ofLength(100);
        ApiResponse created = administration().payGrades().create(JsonBody.of("name", name));
        verifyStatus(created, 200);
        if (created.status() == 200) {
            cleanup.add(() -> administration().payGrades().delete(created.id()));
            verifyEquals(created.field("name"), name, "name in the answer");
        }
    }

    @Issue("BUG-003")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-CRUD-015 A work shift without a start time is refused, not answered with a server error")
    public void workShiftWithoutStartTime() {
        CrudSpec spec = specs.named("work shifts");
        verifyRefuses(administration().workShifts().create(JsonBody.without(spec.body.get(), "startTime")), "startTime");
    }

    @Issue("BUG-004")
    @Test(groups = KNOWN_BUG_GROUP, description = "API-CRUD-016 Changing an unknown work experience answers 404, not a server error")
    public void unknownWorkExperience() {
        ApiResponse answer = pim().workExperiences(people.employee().empNumber())
                .update(99_999_999, JsonBody.of("company", "None", "jobTitle", "None"));
        verifyStatus(answer, 404);
    }

    @DataProvider(name = "withoutUniqueCheck")
    public Object[] withoutUniqueCheck() {
        return new Object[]{specs.named("locations"), specs.named("reporting methods"), specs.named("vacancies")};
    }

    @Issue("BUG-005")
    @Test(groups = KNOWN_BUG_GROUP, dataProvider = "withoutUniqueCheck",
            description = "API-CRUD-017 The server refuses a name the form calls already used")
    public void duplicateName(CrudSpec spec) {
        Map<String, Object> body = spec.body.get();
        Resource resource = spec.resource.apply(admin());
        int first = resource.create(body).id();
        cleanup.add(() -> resource.delete(first));
        ApiResponse second = resource.create(body);
        if (second.status() == 200) {
            cleanup.add(() -> resource.delete(second.id()));
        }
        verifyRefuses(second, "name");
    }

    @DataProvider(name = "silentDeletes")
    public Object[] silentDeletes() {
        return new Object[]{specs.named("OAuth clients"), specs.named("OpenID providers"), specs.named("reporting methods")};
    }

    @Issue("BUG-006")
    @Test(groups = KNOWN_BUG_GROUP, dataProvider = "silentDeletes",
            description = "API-CRUD-018 Deleting an unknown record answers 404 like every other record")
    public void deleteUnknownRecord(CrudSpec spec) {
        verifyStatus(spec.resource.apply(admin()).delete(99_999_999), 404);
    }
}
