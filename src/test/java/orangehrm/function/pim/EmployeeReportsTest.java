package orangehrm.function.pim;

import io.qameta.allure.Feature;
import orangehrm.UiBaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pageObjects.PageGenerator;
import pageObjects.pim.ReportPO;
import pojo.Person;
import utils.TestNames;

import java.util.List;

@Feature("PIM: employee reports")
public class EmployeeReportsTest extends UiBaseTest {
    private static final String LIST = "pim/viewDefinedPredefinedReports";
    private Person person;
    private ReportPO report;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "openBrowser")
    public void prepareEmployee() {
        report = PageGenerator.getReportPage(getDriver());
        person = people.employee();
    }

    @BeforeMethod(alwaysRun = true)
    public void openForm() {
        report.openScreen("pim/definePredefinedReport");
    }

    private void fillReport(String name) {
        report.enter("Report Name", name);
        report.addCriterion("Employee Name");
        report.pick("Employee Name", person.firstName(), person.shortName());
        report.addField("Personal", "Employee Id");
        report.addField("Personal", "Employee Last Name");
    }

    private void deleteLater(String name) {
        cleanup.add(() -> pim().definedReports().deleteAll(pim().definedReports().list("name", name).column("id")));
    }

    @Test(description = "PIM-050 A report is defined and shows the chosen fields of the chosen employee")
    public void defineAndRun() {
        String name = TestNames.unique("RP");
        deleteLater(name);
        fillReport(name);
        verifyEquals(report.fieldGroups(), List.of("Personal"), "chosen field groups");
        verifyEquals(report.fields(), List.of("Employee Id", "Employee Last Name"), "chosen fields");
        verifyEquals(report.save(), "Successfully Saved", "toast");
        verifyTrue(report.isOnScreen("pim/displayPredefinedReport"), "Save leads to the report");
        report.waitUntilLoaded();
        verifyEquals(report.title(), name, "title of the report");
        verifyEquals(report.reportCells(), List.of(person.employeeId(), person.lastName()), "cells of the report");
        verifyEquals(report.reportCount(), "(1) Record Found", "count");
        verifyTrue(report.reportHeaders().containsAll(List.of("Employee Id", "Employee Last Name")), "headers: " + report.reportHeaders());
    }

    @Test(description = "PIM-051 A report is found, renamed, run from the list and deleted")
    public void findChangeAndDelete() {
        String name = TestNames.unique("RP");
        deleteLater(name);
        fillReport(name);
        report.save();
        report.openScreen(LIST);
        report.pick("Report Name", name);
        report.search();
        verifyEquals(report.column("Name"), List.of(name), "reports found");
        report.editRow(name);
        verifyEquals(report.valueOf("Report Name", name), name, "name in the form");
        verifyEquals(report.criteria(), List.of("Employee Name"), "criteria in the form");
        report.enter("Report Name", name + "B");
        report.removeField("Employee Last Name");
        verifyEquals(report.save(), "Successfully Updated", "toast");
        report.openScreen(LIST);
        report.pick("Report Name", name + "B");
        report.search();
        report.clickRowIcon(name + "B", "bi-file-text-fill");
        verifyTrue(report.isOnScreen("pim/displayPredefinedReport"), "The icon opens the report");
        report.waitUntilLoaded();
        verifyEquals(report.reportCells(), List.of(person.employeeId()), "cells after a field was removed");
        report.openScreen(LIST);
        report.pick("Report Name", name + "B");
        report.search();
        report.clickDeleteInRow(name + "B");
        verifyEquals(report.confirmDelete(), "Successfully Deleted", "toast");
        verifyFalse(report.isRowShown(name + "B"), "The deleted report is listed");
    }

    @Test(description = "PIM-052 A report needs a name and at least one field")
    public void required() {
        report.clickButton("Save");
        verifyError("Report Name", "Required");
        report.enter("Report Name", TestNames.unique("RP"));
        report.clickButton("Save");
        verifyEquals(report.toast(), "At least one display field should be added", "toast");
        verifyEquals(report.currentScreen(), "pim/definePredefinedReport", "screen");
    }

    @Test(description = "PIM-053 The name of a report has at most 250 characters and must be free")
    public void nameRules() {
        String name = TestNames.unique("RP");
        deleteLater(name);
        fillReport(name);
        report.save();
        openForm();
        report.enter("Report Name", name);
        verifyError("Report Name", "Already exists");
        report.enter("Report Name", "x".repeat(251));
        verifyError("Report Name", "Should not exceed 250 characters");
    }

    @Test(description = "PIM-054 A criterion is taken away again; Cancel leads to the list")
    public void removeCriterionAndCancel() {
        report.addCriterion("Gender");
        report.addCriterion("Job Title");
        verifyEquals(report.criteria(), List.of("Gender", "Job Title"), "criteria");
        report.removeCriterion("Gender");
        verifyEquals(report.criteria(), List.of("Job Title"), "criteria after one was removed");
        report.clickButton("Cancel");
        verifyTrue(report.isOnScreen(LIST), "Cancel leads to the list");
    }
}
