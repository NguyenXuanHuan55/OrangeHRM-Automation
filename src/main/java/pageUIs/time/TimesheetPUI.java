package pageUIs.time;

/** The week of a timesheet. Row 1 is the first activity, day 1 the Monday. */
public class TimesheetPUI {
    private static final String BODY_ROW = "(//tr[contains(@class,'orangehrm-timesheet-table-body-row')])[%s]";
    public static final String PROJECT = "xpath=" + BODY_ROW + "/td[1]//input";
    public static final String ACTIVITY = "xpath=" + BODY_ROW + "/td[2]//div[contains(@class,'oxd-select-text-input')]";
    public static final String DAY = "xpath=" + BODY_ROW + "/td[%s]//input";
    public static final String DAY_COMMENT = "xpath=" + BODY_ROW + "/td[%s]//button";
    public static final String DELETE_ROW = "xpath=" + BODY_ROW + "//i[contains(@class,'bi-trash')]/ancestor::button[1]";
    public static final String ADD_ROW = "xpath=//tr[contains(@class,'orangehrm-timesheet-table-body-row')]//i[contains(@class,'bi-plus')]"
            + "/ancestor::button[1]";
    public static final String CELLS_OF_ROW = "xpath=" + BODY_ROW + "/td";
    public static final String STATUS = "css=.orangehrm-timesheet-footer--title";
    public static final String PERIOD = "css=.orangehrm-timeperiod-picker input";
    public static final String PREVIOUS = "css=.orangehrm-timeperiod-icon.--prev";
    public static final String NEXT = "css=.orangehrm-timeperiod-icon.--next";
    public static final String TOTAL_OF_DAY = "css=.orangehrm-header-total";
}
