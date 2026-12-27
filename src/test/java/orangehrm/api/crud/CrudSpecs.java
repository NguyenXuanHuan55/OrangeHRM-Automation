package orangehrm.api.crud;

import api.clients.AdminApi;
import api.clients.ClaimApi;
import api.clients.LeaveApi;
import api.clients.People;
import api.clients.PerformanceApi;
import api.clients.PimApi;
import api.clients.RecruitmentApi;
import api.clients.TimeApi;
import api.core.ApiSession;
import api.core.JsonBody;
import api.core.Resource;
import pojo.Person;
import utils.Cleanup;
import utils.TestNames;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/** Every kind of record the API can create, read, change and delete. */
final class CrudSpecs {
    private final People people;
    private final Cleanup cleanup;
    private final List<CrudSpec> all = new ArrayList<>();

    CrudSpecs(People people, Cleanup cleanup) {
        this.people = people;
        this.cleanup = cleanup;
    }

    synchronized List<CrudSpec> all() {
        if (all.isEmpty()) {
            addAdmin();
            addPimSettings();
            addEmployeeRecords();
            addLeaveTimeClaim();
            addPerformanceRecruitment();
        }
        return all;
    }

    CrudSpec named(String name) {
        return all().stream().filter(spec -> spec.name.equals(name)).findFirst().orElseThrow();
    }

    // ==================== HELPERS ====================

    private static Resource pim(Function<PimApi, Resource> pick) {
        return pick.apply(new PimApi(ApiSession.admin()));
    }

    private static Resource administration(Function<AdminApi, Resource> pick) {
        return pick.apply(new AdminApi(ApiSession.admin()));
    }

    /** A record other records need, made once and deleted after the class. */
    private int make(Resource resource, Map<String, Object> body) {
        int id = resource.create(body).id();
        cleanup.add(() -> resource.delete(id));
        return id;
    }

    private static Supplier<Map<String, Object>> nameOnly(String what) {
        return () -> JsonBody.of("name", TestNames.unique(what));
    }

    private CrudSpec catalogue(String name, String what, Function<AdminApi, Resource> resource, String table, int limit) {
        return CrudSpec.of(name, session -> resource.apply(new AdminApi(session))).body(nameOnly(what)).savedIn(table, "id", "name")
                .required("name").limit("name", limit).unique();
    }

    private CrudSpec ofEmployee(String name, ThreadLocal<Integer> employee, Function<PimApi, Resource> resource, String table, String idColumn,
                                String nameColumn) {
        return CrudSpec.of(name, session -> resource.apply(new PimApi(session))).savedIn(table, idColumn, nameColumn)
                .where(() -> "emp_number = " + employee.get());
    }

    // ==================== ADMIN ====================

    private void addAdmin() {
        all.add(catalogue("employment statuses", "ES", AdminApi::employmentStatuses, "ohrm_employment_status", 50));
        all.add(catalogue("job categories", "JC", AdminApi::jobCategories, "ohrm_job_category", 50));
        all.add(catalogue("educations", "ED", AdminApi::educations, "ohrm_education", 100));
        all.add(catalogue("licenses", "LI", AdminApi::licenses, "ohrm_license", 100));
        all.add(catalogue("languages", "LA", AdminApi::languages, "ohrm_language", 120));
        all.add(catalogue("memberships", "ME", AdminApi::memberships, "ohrm_membership", 100));
        all.add(catalogue("nationalities", "NA", AdminApi::nationalities, "ohrm_nationality", 100));
        all.add(catalogue("pay grades", "PG", AdminApi::payGrades, "ohrm_pay_grade", 100).bug("longestText:name"));
        all.add(catalogue("skills", "SK", AdminApi::skills, "ohrm_skill", 120)
                .body(() -> JsonBody.of("name", TestNames.unique("SK"), "description", "Made by a test")).limit("description", 400));
        all.add(CrudSpec.of("job titles", session -> new AdminApi(session).jobTitles())
                .body(() -> JsonBody.of("title", TestNames.unique("JT"), "description", "Made by a test", "note", "", "specification", null))
                .change(() -> JsonBody.of("title", TestNames.unique("JT"), "description", "Changed", "note", "Note",
                        "currentJobSpecification", null, "specification", null))
                .named("title", "title").savedIn("ohrm_job_title", "id", "job_title").keepsDeleted("is_deleted = 1")
                .required("title").limit("title", 100).limit("description", 400).limit("note", 400).unique());
        all.add(CrudSpec.of("locations", session -> new AdminApi(session).locations())
                .body(() -> JsonBody.of("name", TestNames.unique("LO"), "countryCode", "VN", "province", "Binh Duong", "city", "Thu Dau Mot",
                        "address", "1 Test Street", "zipCode", "75000", "phone", "0274 123 4567", "fax", "0274 123 4568", "note", "Note"))
                .savedIn("ohrm_location", "id", "name").required("name", "countryCode").limit("name", 100).limit("province", 50)
                .limit("city", 50).limit("address", 250).limit("zipCode", 30).limit("note", 250).unique().bug("duplicate"));
        all.add(CrudSpec.of("work shifts", session -> new AdminApi(session).workShifts())
                .body(() -> JsonBody.of("name", TestNames.unique("WS"), "hoursPerDay", "8.00", "startTime", "09:00", "endTime", "17:00",
                        "empNumbers", List.of()))
                .savedIn("ohrm_work_shift", "id", "name").required("name", "hoursPerDay", "startTime", "endTime").limit("name", 50)
                .bug("required:startTime"));
        all.add(CrudSpec.of("mail subscribers", session -> new AdminApi(session).subscribers(1))
                .body(() -> JsonBody.of("name", TestNames.unique("SU"), "email", "auto." + TestNames.id().toLowerCase() + "@example.com"))
                .savedIn("ohrm_email_subscriber", "id", "name").required("name", "email").limit("name", 100));
        all.add(CrudSpec.of("OAuth clients", session -> new AdminApi(session).oauthClients())
                .body(() -> JsonBody.of("name", TestNames.unique("OA"), "redirectUri", "https://example.com/callback", "enabled", true,
                        "confidential", false))
                .savedIn("ohrm_oauth2_client", "id", "name").required("name", "redirectUri").limit("name", 80)
                .bug("unknownRecord"));
        all.add(CrudSpec.of("OpenID providers", session -> new AdminApi(session).openIdProviders())
                .body(() -> JsonBody.of("name", TestNames.unique("OP"), "url", "https://example.com/openid", "status", true,
                        "clientId", "client", "clientSecret", "secret"))
                .savedIn("ohrm_openid_provider", "id", "provider_name").keepsDeleted("status = 0")
                .named("name", "providerName").required("name", "url", "clientId").limit("name", 40).limit("clientId", 255)
                .bug("unknownRecord"));
    }

    // ==================== PIM ====================

    private void addPimSettings() {
        all.add(CrudSpec.of("reporting methods", session -> new PimApi(session).reportingMethods()).body(nameOnly("RM"))
                .savedIn("ohrm_emp_reporting_method", "reporting_method_id", "reporting_method_name").required("name").limit("name", 100).unique()
                .bug("duplicate", "unknownRecord"));
        all.add(CrudSpec.of("termination reasons", session -> new PimApi(session).terminationReasons()).body(nameOnly("TR"))
                .savedIn("ohrm_emp_termination_reason", "id", "name").required("name").limit("name", 100).unique());
    }

    private void addEmployeeRecords() {
        // One employee per thread: the server numbers the records of an employee itself and two at once may get the same number
        ThreadLocal<Integer> employees = ThreadLocal.withInitial(() -> people.employee().empNumber());
        all.add(ofEmployee("emergency contacts", employees, api -> api.emergencyContacts(employees.get()), "hs_hr_emp_emergency_contacts", "eec_seqno", "eec_name")
                .body(() -> JsonBody.of("name", TestNames.unique("EC"), "relationship", "Friend", "homePhone", "123", "officePhone", "456",
                        "mobilePhone", "789"))
                .required("name", "relationship").limit("name", 100).limit("relationship", 100)
                .limitDigits("homePhone", 30).limitDigits("mobilePhone", 30).limitDigits("officePhone", 30).unknownId(99));
        all.add(ofEmployee("dependents", employees, api -> api.dependents(employees.get()), "hs_hr_emp_dependents", "ed_seqno", "ed_name")
                .body(() -> JsonBody.of("name", TestNames.unique("DE"), "relationshipType", "other", "relationship", "Cousin",
                        "dateOfBirth", "2015-04-30"))
                .required("name", "relationshipType").limit("name", 100).limit("relationship", 100).unknownId(99));
        all.add(ofEmployee("immigration records", employees, api -> api.immigrations(employees.get()), "hs_hr_emp_passport", "ep_seqno", "ep_passport_num")
                .body(() -> JsonBody.of("number", TestNames.unique("IM"), "issuedDate", "2020-01-31", "expiryDate", "2030-01-31", "type", 1,
                        "status", "OK", "reviewDate", "2029-01-31", "countryCode", "VN", "comment", "Note"))
                .named("number", "number").required("number", "type").limit("number", 30).limit("status", 30).limit("comment", 250)
                .unknownId(99));
        all.add(ofEmployee("work experience", employees, api -> api.workExperiences(employees.get()), "hs_hr_emp_work_experience", "eexp_seqno", "eexp_employer")
                .body(() -> JsonBody.of("company", TestNames.unique("WE"), "jobTitle", "Tester", "fromDate", "2015-01-01",
                        "toDate", "2016-12-31", "comment", "Note"))
                .named("company", "company").required("company", "jobTitle").limit("company", 100).limit("jobTitle", 120).limit("comment", 200)
                .bug("unknownRecord"));
        int education = make(administration(AdminApi::educations), JsonBody.of("name", TestNames.unique("ED")));
        all.add(ofEmployee("educations of an employee", employees, api -> api.educations(employees.get()), "ohrm_emp_education", "id", "institute")
                .body(() -> JsonBody.of("educationId", education, "institute", TestNames.unique("IN"), "major", "Testing", "year", 2010,
                        "score", "3.9", "startDate", "2006-09-01", "endDate", "2010-06-30"))
                .change(() -> JsonBody.of("institute", TestNames.unique("IN"), "major", "Law", "year", 2011, "score", "3.5",
                        "startDate", "2007-09-01", "endDate", "2011-06-30"))
                .named("institute", "institute").limit("institute", 100).limit("major", 100).limit("score", 25)
                .bug("delete"));
        int payGrade = make(administration(AdminApi::payGrades), JsonBody.of("name", TestNames.unique("PG")));
        administration(api -> api.payGradeCurrencies(payGrade)).create(JsonBody.of("currencyId", "USD", "minSalary", "100", "maxSalary", "9000"))
                .orFail();
        all.add(ofEmployee("salary components", employees, api -> api.salaryComponents(employees.get()), "hs_hr_emp_basicsalary", "id", "salary_component")
                .body(() -> JsonBody.of("salaryComponent", TestNames.unique("SA"), "payGradeId", payGrade, "currencyId", "USD",
                        "salaryAmount", "1500", "payFrequencyId", 4, "comment", "Note", "addDirectDeposit", false))
                .named("salaryComponent", "salaryName").required("salaryComponent", "currencyId", "salaryAmount")
                .limit("salaryComponent", 100).limit("comment", 250));
    }

    // ==================== LEAVE, TIME, CLAIM ====================

    private void addLeaveTimeClaim() {
        all.add(CrudSpec.of("leave types", session -> new LeaveApi(session).leaveTypes())
                .body(() -> JsonBody.of("name", TestNames.unique("LT"), "situational", false))
                .savedIn("ohrm_leave_type", "id", "name").keepsDeleted("deleted = 1").required("name").limit("name", 50).unique());
        java.util.concurrent.atomic.AtomicInteger day = new java.util.concurrent.atomic.AtomicInteger();
        // Far away from the dates the leave tests use; one day belongs to one holiday
        Supplier<String> freeDay = () -> java.time.LocalDate.of(2041, 1, 1).plusDays(day.getAndIncrement()).toString();
        all.add(CrudSpec.of("holidays", session -> new LeaveApi(session).holidays())
                .body(() -> JsonBody.of("name", TestNames.unique("HO"), "date", freeDay.get(), "length", 0, "recurring", false))
                .savedIn("ohrm_holiday", "id", "description").required("name", "date").limit("name", 200)
                .listQuery("fromDate", "2041-01-01", "toDate", "2049-12-31"));
        all.add(CrudSpec.of("customers", session -> new TimeApi(session).customers())
                .body(() -> JsonBody.of("name", TestNames.unique("CU"), "description", "Made by a test"))
                .savedIn("ohrm_customer", "customer_id", "name").keepsDeleted("is_deleted = 1").required("name").limit("name", 50)
                .limit("description", 255).unique());
        TimeApi time = new TimeApi(ApiSession.admin());
        int customer = make(time.customers(), JsonBody.of("name", TestNames.unique("CU"), "description", ""));
        all.add(CrudSpec.of("projects", session -> new TimeApi(session).projects())
                .body(() -> JsonBody.of("customerId", customer, "name", TestNames.unique("PR"), "description", "Made by a test",
                        "projectAdminsEmpNumbers", List.of()))
                .savedIn("ohrm_project", "project_id", "name").keepsDeleted("is_deleted = 1").required("name", "customerId").limit("name", 100)
                .limit("description", 256));
        int project = make(time.projects(), JsonBody.of("customerId", customer, "name", TestNames.unique("PR"), "description", null,
                "projectAdminsEmpNumbers", List.of()));
        all.add(CrudSpec.of("project activities", session -> new TimeApi(session).activities(project)).body(nameOnly("AC"))
                .savedIn("ohrm_project_activity", "activity_id", "name").keepsDeleted("is_deleted = 1").required("name").limit("name", 100));
        all.add(CrudSpec.of("claim events", session -> new ClaimApi(session).events())
                .body(() -> JsonBody.of("name", TestNames.unique("EV"), "description", "Made by a test", "status", true))
                .savedIn("ohrm_claim_event", "id", "name").keepsDeleted("is_deleted = 1").required("name").optionalOnChange("name").limit("name", 100)
                .limit("description", 1000).unique());
        all.add(CrudSpec.of("expense types", session -> new ClaimApi(session).expenseTypes())
                .body(() -> JsonBody.of("name", TestNames.unique("EX"), "description", "Made by a test", "status", true))
                .savedIn("ohrm_expense_type", "id", "name").keepsDeleted("is_deleted = 1").required("name").optionalOnChange("name").limit("name", 100)
                .limit("description", 1000).unique());
    }

    // ==================== PERFORMANCE, RECRUITMENT ====================

    private void addPerformanceRecruitment() {
        int jobTitle = make(administration(AdminApi::jobTitles), JsonBody.of("title", TestNames.unique("JT"), "description", "", "note", "",
                "specification", null));
        all.add(CrudSpec.of("KPIs", session -> new PerformanceApi(session).kpis())
                .body(() -> JsonBody.of("title", TestNames.unique("KP"), "jobTitleId", jobTitle, "minRating", 0, "maxRating", 10,
                        "isDefault", false))
                .named("title", "title").savedIn("ohrm_kpi", "id", "kpi_indicators").keepsDeleted("deleted_at is not null")
                .required("title", "jobTitleId", "minRating", "maxRating").limit("title", 100));
        Person employee = people.employee();
        Person reviewer = people.employee();
        all.add(CrudSpec.of("performance trackers", session -> new PerformanceApi(session).configTrackers())
                .body(() -> JsonBody.of("trackerName", TestNames.unique("TK"), "empNumber", employee.empNumber(),
                        "reviewerEmpNumbers", List.of(reviewer.empNumber())))
                .named("trackerName", "trackerName").savedIn("ohrm_performance_track", "id", "tracker_name").keepsDeleted("status = 2")
                .listQuery("sortField", "performanceTracker.trackerName")
                .required("trackerName", "empNumber", "reviewerEmpNumbers").limit("trackerName", 200));
        all.add(CrudSpec.of("vacancies", session -> new RecruitmentApi(session).vacancies())
                .body(() -> JsonBody.of("name", TestNames.unique("VA"), "jobTitleId", jobTitle, "employeeId", employee.empNumber(),
                        "numOfPositions", 2, "description", "Made by a test", "status", true, "isPublished", false))
                .savedIn("ohrm_job_vacancy", "id", "name").required("name", "jobTitleId", "employeeId").limit("name", 100).unique()
                .bug("duplicate"));
        all.add(CrudSpec.of("candidates", session -> new RecruitmentApi(session).candidates())
                .body(() -> JsonBody.of("firstName", "Auto" + TestNames.id(), "middleName", "", "lastName", "Candidate",
                        "email", "candidate@example.com", "contactNumber", "0123456789", "keywords", "java", "comment", "Note",
                        "dateOfApplication", "2026-01-15", "consentToKeepData", false))
                .named("firstName", "firstName").savedIn("ohrm_job_candidate", "id", "first_name")
                .required("firstName", "lastName", "email").limit("firstName", 30).limit("middleName", 30).limit("lastName", 30)
                .limit("keywords", 250).limit("comment", 250));
    }
}
