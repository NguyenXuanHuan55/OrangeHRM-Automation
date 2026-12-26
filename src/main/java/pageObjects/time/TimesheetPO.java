package pageObjects.time;

import commons.GlobalConstants;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import pageObjects.OrangeBasePage;
import pageUIs.OrangeBasePUI;
import pageUIs.time.TimesheetPUI;

import java.util.List;

/** Time > Timesheets: the week of an employee, to look at and to fill in. */
public class TimesheetPO extends OrangeBasePage {
    private static final int COLUMNS_BEFORE_MONDAY = 2;

    public TimesheetPO(WebDriver driver) {
        super(driver);
    }

    /** The own week that contains a date. */
    public void openMine(String date) {
        openScreen("time/viewMyTimesheet?startDate=" + date);
    }

    public void openOf(int empNumber, String date) {
        openScreen("time/viewTimesheet/employeeId/%s?startDate=" + date, empNumber);
    }

    @Step("Row {row}: project {project}, activity {activity}")
    public void chooseActivity(int row, String project, String activity) {
        String number = String.valueOf(row);
        type(TimesheetPUI.PROJECT, project, number);
        waitFor(GlobalConstants.SHORT_TIMEOUT).until(d -> texts(OrangeBasePUI.HINT_OPTIONS).stream().anyMatch(hint -> hint.contains(project)));
        clickWhenReady(OrangeBasePUI.HINT_OPTIONS);
        clickWhenReady(TimesheetPUI.ACTIVITY, number);
        clickWhenReady(OrangeBasePUI.OPTION, activity);
    }

    /** day: 1 Monday ... 7 Sunday. */
    @Step("Row {row}, day {day}: {hours}")
    public void enterHours(int row, int day, String hours) {
        type(TimesheetPUI.DAY, hours, String.valueOf(row), String.valueOf(day + COLUMNS_BEFORE_MONDAY));
    }

    /** The icon of the comment is there once the day has the focus. */
    @Step("Row {row}, day {day}: comment \"{comment}\"")
    public void addComment(int row, int day, String comment) {
        clickWhenReady(TimesheetPUI.DAY, String.valueOf(row), String.valueOf(day + COLUMNS_BEFORE_MONDAY));
        clickWhenReady(TimesheetPUI.DAY_COMMENT, String.valueOf(row), String.valueOf(day + COLUMNS_BEFORE_MONDAY));
        enterComment(comment);
    }

    @Step("Add a row")
    public void addRow() {
        clickWhenReady(TimesheetPUI.ADD_ROW);
    }

    @Step("Delete row {row}")
    public void deleteRow(int row) {
        clickWhenReady(TimesheetPUI.DELETE_ROW, String.valueOf(row));
    }

    /** Project, activity, Monday ... Sunday, total. */
    public List<String> cellsOfRow(int row) {
        waitForElementVisible(TimesheetPUI.CELLS_OF_ROW, String.valueOf(row));
        return texts(TimesheetPUI.CELLS_OF_ROW, String.valueOf(row));
    }

    /** Waits a moment for the expected status. */
    public String status(String expected) {
        holds(d -> String.join("", texts(TimesheetPUI.STATUS)).equals("Status: " + expected), GlobalConstants.SHORT_TIMEOUT);
        return String.join("", texts(TimesheetPUI.STATUS)).replace("Status: ", "");
    }

    public String period() {
        waitForElementVisible(TimesheetPUI.PERIOD);
        return getElementProperty(TimesheetPUI.PERIOD, "value");
    }

    @Step("Go to the previous week")
    public void previousWeek() {
        clickWhenReady(TimesheetPUI.PREVIOUS);
        waitUntilIdle();
    }

    @Step("Go to the next week")
    public void nextWeek() {
        clickWhenReady(TimesheetPUI.NEXT);
        waitUntilIdle();
    }

    /** "Total Duration (Hours): 8.00" of the attendance screens; waits a moment for the expected one. */
    public String totalDuration(String expected) {
        holds(d -> String.join("", texts(TimesheetPUI.TOTAL_OF_DAY)).endsWith(": " + expected), GlobalConstants.SHORT_TIMEOUT);
        return String.join("", texts(TimesheetPUI.TOTAL_OF_DAY)).replaceAll(".*: ", "");
    }
}
