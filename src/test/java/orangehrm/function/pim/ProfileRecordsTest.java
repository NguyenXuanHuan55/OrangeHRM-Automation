package orangehrm.function.pim;

import api.core.JsonBody;
import api.core.Resource;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import orangehrm.UiBaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pageObjects.PageGenerator;
import pageObjects.pim.ProfilePO;
import pojo.Person;
import utils.TestNames;
import utils.UploadFiles;

import java.util.List;

/** The records on the screens of an employee: contacts, family, documents, salary, qualifications, memberships, files. */
@Feature("PIM: records of an employee")
public class ProfileRecordsTest extends UiBaseTest {
    private static final String QUALIFICATIONS = "viewQualifications";
    private ProfilePO profile;
    private List<ProfileRecord> records;

    private String catalogue(Resource resource, String what) {
        String name = TestNames.unique(what);
        int id = resource.create(JsonBody.of("name", name)).id();
        cleanup.add(() -> resource.delete(id));
        return name;
    }

    @BeforeClass(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void prepareRecords() {
        profile = PageGenerator.getProfilePage(getDriver());
        String education = catalogue(administration().educations(), "ED");
        String skill = catalogue(administration().skills(), "SK");
        String language = catalogue(administration().languages(), "LA");
        String license = catalogue(administration().licenses(), "LI");
        String membership = catalogue(administration().memberships(), "ME");
        records = List.of(
                ProfileRecord.of("emergency contact", "viewEmergencyContacts", "Assigned Emergency Contacts").required("Name", "Relationship")
                        .fill(p -> {
                            p.enter("Name", "Anna Contact");
                            p.enter("Relationship", "Sister");
                            p.enter("Home Telephone", "0123 456");
                            p.enter("Mobile", "0999 888");
                            return List.of("Anna Contact", "Sister", "0123 456", "0999 888");
                        }).change(p -> {
                            p.enter("Relationship", "Friend");
                            return "Friend";
                        }).limit("Name", 100),
                ProfileRecord.of("dependent", "viewDependents", "Assigned Dependents").required("Name", "Relationship")
                        .fill(p -> {
                            p.enter("Name", "Ben Dependent");
                            p.select("Relationship", "Child");
                            p.enterDate("Date of Birth", "2015-04-30");
                            return List.of("Ben Dependent", "Child", "2015-04-30");
                        }).change(p -> {
                            p.enterDate("Date of Birth", "2016-05-31");
                            return "2016-05-31";
                        }).limit("Name", 100),
                ProfileRecord.of("immigration record", "viewImmigration", "Assigned Immigration Records").required("Number")
                        .fill(p -> {
                            p.chooseRadio("Visa");
                            p.enter("Number", "V-12345");
                            p.enterDate("Issued Date", "2024-01-31");
                            p.enterDate("Expiry Date", "2030-01-31");
                            p.select("Issued By", "Viet Nam");
                            return List.of("V-12345", "VISA", "Viet Nam", "2024-01-31", "2030-01-31");
                        }).change(p -> {
                            p.enterDate("Expiry Date", "2031-01-31");
                            return "2031-01-31";
                        }).limit("Number", 30).end(p -> {
                            p.enterDate("Issued Date", "2024-01-31");
                            p.enterDate("Expiry Date", "2023-01-31");
                        }, "Expiry Date", "Expiry date should be after issued date"),
                ProfileRecord.of("salary component", "viewSalaryList", "Assigned Salary Components")
                        .required("Salary Component", "Currency", "Amount")
                        .fill(p -> {
                            p.enter("Salary Component", "Base salary");
                            p.select("Currency", "United States Dollar");
                            p.select("Pay Frequency", "Monthly");
                            p.enter("Amount", "1500.50");
                            return List.of("Base salary", "1500.50", "United States Dollar", "Monthly");
                        }).change(p -> {
                            p.enter("Amount", "1700");
                            return "1700";
                        }).limit("Salary Component", 100),
                ProfileRecord.of("work experience", QUALIFICATIONS, "Work Experience").required("Company", "Job Title")
                        .fill(p -> {
                            p.enter("Company", "Old Company");
                            p.enter("Job Title", "Junior Tester");
                            p.enterDate("From", "2019-01-01");
                            p.enterDate("To", "2020-12-31");
                            return List.of("Old Company", "Junior Tester", "2019-01-01", "2020-12-31");
                        }).change(p -> {
                            p.enter("Job Title", "Senior Tester");
                            return "Senior Tester";
                        }).limit("Company", 100).end(p -> {
                            p.enterDate("From", "2020-01-01");
                            p.enterDate("To", "2019-01-01");
                        }, "To", "To date should be after from date"),
                ProfileRecord.of("education", QUALIFICATIONS, "Education").required("Level")
                        .fill(p -> {
                            p.select("Level", education);
                            p.enter("Institute", "Test University");
                            p.enter("Year", "2018");
                            p.enter("GPA/Score", "3.5");
                            return List.of(education, "2018", "3.5");
                        }).change(p -> {
                            p.enter("Year", "2019");
                            return "2019";
                        }).limit("Institute", 100).end(p -> {
                            p.enterDate("Start Date", "2020-01-01");
                            p.enterDate("End Date", "2019-01-01");
                        }, "End Date", "End date should be after Start date"),
                ProfileRecord.of("skill", QUALIFICATIONS, "Skills").required("Skill")
                        .fill(p -> {
                            p.select("Skill", skill);
                            p.enter("Years of Experience", "3");
                            return List.of(skill, "3");
                        }).change(p -> {
                            p.enter("Years of Experience", "4");
                            return "4";
                        }).limit("Comments", 100),
                ProfileRecord.of("language", QUALIFICATIONS, "Languages").required("Language", "Fluency", "Competency")
                        .fill(p -> {
                            p.select("Language", language);
                            p.select("Fluency", "Speaking");
                            p.select("Competency", "Good");
                            return List.of(language, "Speaking", "Good");
                        }).change(p -> {
                            p.select("Competency", "Mother Tongue");
                            return "Mother Tongue";
                        }).limit("Comments", 100),
                ProfileRecord.of("license", QUALIFICATIONS, "License").required("License Type")
                        .fill(p -> {
                            p.select("License Type", license);
                            p.enter("License Number", "L-1");
                            p.enterDate("Issued Date", "2024-01-31");
                            p.enterDate("Expiry Date", "2030-01-31");
                            return List.of(license, "2024-01-31", "2030-01-31");
                        }).change(p -> {
                            p.enterDate("Expiry Date", "2031-01-31");
                            return "2031-01-31";
                        }).limit("License Number", 50).end(p -> {
                            p.enterDate("Issued Date", "2024-01-31");
                            p.enterDate("Expiry Date", "2023-01-31");
                        }, "Expiry Date", "Expiry date should be after issued date"),
                ProfileRecord.of("membership", "viewMemberships", "Assigned Memberships").required("Membership")
                        .fill(p -> {
                            p.select("Membership", membership);
                            p.select("Subscription Paid By", "Company");
                            p.enter("Subscription Amount", "100");
                            p.select("Currency", "Euro");
                            p.enterDate("Subscription Commence Date", "2026-01-01");
                            p.enterDate("Subscription Renewal Date", "2027-01-01");
                            return List.of(membership, "Company", "100.00", "Euro", "2026-01-01", "2027-01-01");
                        }).change(p -> {
                            p.enter("Subscription Amount", "120");
                            return "120.00";
                        }).end(p -> {
                            p.enterDate("Subscription Commence Date", "2027-01-01");
                            p.enterDate("Subscription Renewal Date", "2026-01-01");
                        }, "Subscription Renewal Date", "Renewal date should be after the commencing date"),
                ProfileRecord.of("file", "viewEmergencyContacts", "Attachments").required("Select File")
                        .fill(p -> {
                            p.attach("Select File", UploadFiles.TEXT);
                            p.enter("Comment", "First note");
                            return List.of("note.txt", "First note", "text/plain");
                        }).change(p -> {
                            p.enter("Comment", "Second note");
                            return "Second note";
                        }).limit("Comment", 200));
    }

    @DataProvider(name = "records")
    public Object[] all() {
        return records.toArray();
    }

    @DataProvider(name = "periods")
    public Object[] withPeriod() {
        return records.stream().filter(record -> record.wrongEnd != null).toArray();
    }

    @DataProvider(name = "limits")
    public Object[] withLimit() {
        return records.stream().filter(record -> !record.limitedField.isEmpty()).toArray();
    }

    private void openForm(ProfileRecord record, Person person) {
        profile.open(record.screen, person.empNumber());
        profile.add(record.section);
    }

    @Test(dataProvider = "records", description = "PIM-040 A record is added, changed and deleted on the employee's screen")
    public void lifeOfRecord(ProfileRecord record) {
        Person person = people.employee();
        openForm(record, person);
        List<String> expected = record.fill.apply(profile);
        String key = expected.get(0);
        verifyEquals(profile.save(), "Successfully Saved", "toast after Add");
        verifyTrue(profile.row(key).containsAll(expected), "The row shows " + expected + ": " + profile.row(key));

        profile.editRow(key);
        String changed = record.change.apply(profile);
        verifyEquals(profile.save(), "Successfully Updated", "toast after Edit");
        verifyTrue(profile.row(key).contains(changed), "The row shows " + changed + ": " + profile.row(key));

        profile.clickDeleteInRow(key);
        profile.cancelDelete();
        verifyTrue(profile.isRowShown(key), "The record stays after No");
        if (record.name.equals("education")) {
            return; // BUG-001: PIM-044
        }
        profile.clickDeleteInRow(key);
        verifyEquals(profile.confirmDelete(), "Successfully Deleted", "toast after the deletion");
        verifyFalse(profile.isRowShown(key), "The deleted record is still there");
    }

    @Test(dataProvider = "records", description = "PIM-041 An empty form names its required fields; Cancel closes it")
    public void requiredAndCancel(ProfileRecord record) {
        openForm(record, people.employee());
        profile.clickButton("Save");
        for (String field : record.required) {
            verifyError(field, "Required");
        }
        profile.clickButton("Cancel");
        verifyFalse(profile.isButtonShown("Cancel"), "The form is still open");
    }

    @Test(dataProvider = "limits", description = "PIM-042 One character above the limit is refused with the limit")
    public void limits(ProfileRecord record) {
        openForm(record, people.employee());
        profile.enter(record.limitedField, "x".repeat(record.limit + 1));
        verifyError(record.limitedField, "Should not exceed " + record.limit + " characters");
        profile.enter(record.limitedField, "x".repeat(record.limit));
        verifyTrue(profile.isErrorGone(record.limitedField), "The longest text is refused: " + profile.errors());
    }

    @Test(dataProvider = "periods", description = "PIM-043 An end before the start is refused")
    public void wrongPeriod(ProfileRecord record) {
        openForm(record, people.employee());
        record.wrongEnd.accept(profile);
        verifyError(record.endField, record.endMessage);
    }

    @Issue("BUG-001")
    @Test(groups = KNOWN_BUG_GROUP, description = "PIM-044 One education of two is deleted, the other one stays")
    public void deleteOneEducation() {
        Person person = people.employee();
        ProfileRecord education = records.stream().filter(record -> record.name.equals("education")).findFirst().orElseThrow();
        openForm(education, person);
        String key = education.fill.apply(profile).get(0);
        profile.save();
        String other = catalogue(administration().educations(), "ED");
        openForm(education, person);
        profile.select("Level", other);
        profile.save();
        profile.clickDeleteInRow(key);
        profile.clickButton("Yes, Delete");
        verifyTrue(profile.isToastShown(), "A toast answers the deletion");
        attachBugEvidence("BUG-001", "educations after one was deleted");
        profile.open(education.screen, person.empNumber());
        verifyFalse(profile.isRowShown(key), "The deleted education is still there");
        verifyTrue(profile.isRowShown(other), "The other education is still there");
    }
}
