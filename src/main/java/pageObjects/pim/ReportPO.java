package pageObjects.pim;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.WheelInput;
import pageObjects.OrangeBasePage;
import pageUIs.pim.ReportPUI;

import java.util.List;

/** The form that defines an employee report, and the grid that every report of OrangeHRM is shown in. */
public class ReportPO extends OrangeBasePage {
    public ReportPO(WebDriver driver) {
        super(driver);
    }

    @Step("Add the criterion {criterion}")
    public void addCriterion(String criterion) {
        select("Selection Criteria", criterion);
        clickWhenReady(ReportPUI.PLUS_AFTER, "Selection Criteria");
    }

    @Step("Remove the criterion {criterion}")
    public void removeCriterion(String criterion) {
        clickWhenReady(ReportPUI.CRITERION_REMOVE, criterion);
    }

    public List<String> criteria() {
        return texts(ReportPUI.SELECTED_CRITERIA);
    }

    @Step("Add the field {field} of {group}")
    public void addField(String group, String field) {
        select("Select Display Field Group", group);
        select("Select Display Field", field);
        clickWhenReady(ReportPUI.PLUS_AFTER, "Select Display Field");
    }

    @Step("Remove the field {field}")
    public void removeField(String field) {
        clickWhenReady(ReportPUI.CHIP_REMOVE, field);
    }

    public List<String> fieldGroups() {
        return texts(ReportPUI.SELECTED_GROUPS);
    }

    public List<String> fields() {
        return texts(ReportPUI.CHIPS);
    }

    public String title() {
        waitForElementVisible(ReportPUI.TITLE);
        return getElementText(ReportPUI.TITLE);
    }

    public List<String> reportHeaders() {
        waitForElementVisible(ReportPUI.HEADERS);
        return texts(ReportPUI.HEADERS);
    }

    public List<String> reportCells() {
        waitForElementVisible(ReportPUI.CELLS);
        return texts(ReportPUI.CELLS);
    }

    @Step("Open {text} in the report")
    public void openReportLink(String text) {
        clickWhenReady(ReportPUI.LINK, text);
    }

    public String reportCount() {
        waitForElementVisible(ReportPUI.COUNT);
        return getElementText(ReportPUI.COUNT);
    }

    /** Looks for a text on every page of a report; the grid draws only the rows in sight, so it is scrolled as well. */
    @Step("Look for \"{text}\" in the report")
    public boolean isInReport(String text) {
        waitForElementVisible(ReportPUI.HEADERS);
        for (int number = 1; number <= pageCount(); number++) {
            if (number > 1) {
                goToPage(number);
            }
            for (int scroll = 0; scroll < 15; scroll++) {
                List<String> cells = texts(ReportPUI.CELLS);
                if (cells.contains(text)) {
                    return true;
                }
                if (cells.isEmpty()) {
                    break;
                }
                scrollReport(400);
                if (texts(ReportPUI.CELLS).equals(cells)) {
                    break;
                }
            }
        }
        return false;
    }

    private void scrollReport(int pixels) {
        steady(() -> {
            new Actions(driver).scrollFromOrigin(WheelInput.ScrollOrigin.fromElement(getElement(ReportPUI.CELLS)), 0, pixels).perform();
            return true;
        });
    }
}
