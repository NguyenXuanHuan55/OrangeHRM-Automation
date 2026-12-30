package orangehrm.function;

import api.core.ApiResponse;
import com.fasterxml.jackson.databind.JsonNode;
import orangehrm.UiBaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.TestNames;

import java.util.List;

/** The rules every simple list of records follows. Each module has a class that names its lists. */
public abstract class CatalogueTest extends UiBaseTest {
    protected abstract List<Catalogue> catalogues();

    @DataProvider(name = "catalogues")
    public Object[] all() {
        return catalogues().toArray();
    }

    @DataProvider(name = "uniqueNames")
    public Object[] withUniqueNames() {
        return catalogues().stream().filter(catalogue -> catalogue.asksForUniqueName).toArray();
    }

    /** A record made through the API, deleted after the class. */
    private String record(Catalogue catalogue) {
        String name = catalogue.newName();
        int id = catalogue.resource.create(catalogue.body.apply(name)).id();
        cleanup.add(() -> catalogue.resource.delete(id));
        return name;
    }

    /** A record made in the browser has no id here yet: it is found by its name when the class ends. */
    private void deleteLater(Catalogue catalogue, String name) {
        cleanup.add(() -> {
            ApiResponse list = catalogue.resource.list("limit", 0);
            for (JsonNode row : list.data()) {
                if (row.toString().contains("\"" + name + "\"")) {
                    catalogue.resource.delete(row.path("id").asInt());
                }
            }
        });
    }

    private void openAddForm(Catalogue catalogue) {
        page.openScreen(catalogue.listPath);
        page.clickButton("Add");
        page.waitUntilLoaded();
    }

    @Test(dataProvider = "catalogues", description = "CAT-001 A new record is saved and listed")
    public void add(Catalogue catalogue) {
        String name = catalogue.newName();
        deleteLater(catalogue, name);
        openAddForm(catalogue);
        page.enter(catalogue.nameField, name);
        catalogue.otherFields.accept(page);
        if (catalogue.toastStays) {
            verifyEquals(page.save(), "Successfully Saved", "toast");
        } else {
            page.clickButton("Save");
        }
        verifyTrue(page.isOnScreen(catalogue.savedPath), "Save leads to " + catalogue.savedPath + ", not to " + page.currentScreen());
        page.openScreen(catalogue.listPath);
        verifyTrue(page.isRowShown(name), "The new record is in the list");
    }

    @Test(dataProvider = "catalogues", description = "CAT-002 An empty form says which fields are required and saves nothing")
    public void required(Catalogue catalogue) {
        openAddForm(catalogue);
        page.clickButton("Save");
        verifyError(catalogue.nameField, "Required");
        for (String field : catalogue.otherRequired) {
            verifyError(field, "Required");
        }
        verifyEquals(page.errors().size(), 1 + catalogue.otherRequired.length, "messages");
        verifyFalse(page.isToastShown(), "A toast says something was saved");
    }

    @Test(dataProvider = "catalogues", description = "CAT-003 The longest name is taken, one character more is refused with the limit")
    public void longestName(Catalogue catalogue) {
        openAddForm(catalogue);
        page.enter(catalogue.nameField, TestNames.ofLength(catalogue.nameLimit + 1));
        verifyError(catalogue.nameField, "Should not exceed " + catalogue.nameLimit + " characters");
        page.enter(catalogue.nameField, TestNames.ofLength(catalogue.nameLimit));
        verifyTrue(page.isErrorGone(catalogue.nameField), "The longest name is refused: " + page.errors());
    }

    @Test(dataProvider = "uniqueNames", description = "CAT-004 A name in use is refused")
    public void repeatedName(Catalogue catalogue) {
        String name = record(catalogue);
        openAddForm(catalogue);
        page.enter(catalogue.nameField, name);
        verifyError(catalogue.nameField, "Already exists");
    }

    @Test(dataProvider = "catalogues", description = "CAT-005 A record is renamed; saving it unchanged is allowed")
    public void edit(Catalogue catalogue) {
        String name = record(catalogue);
        page.openScreen(catalogue.listPath);
        page.editRow(name);
        verifyEquals(page.valueOf(catalogue.nameField, name), name, "name in the form");
        String changed = catalogue.newName();
        page.enter(catalogue.nameField, changed);
        verifyEquals(page.save(), "Successfully Updated", "toast");
        page.openScreen(catalogue.listPath);
        verifyTrue(page.isRowShown(changed), "The new name is in the list");
        verifyFalse(page.isRowShown(name), "The old name is still in the list");
        page.editRow(changed);
        page.valueOf(catalogue.nameField, changed);
        verifyEquals(page.save(), "Successfully Updated", "toast for an unchanged record");
    }

    @Test(dataProvider = "catalogues", description = "CAT-006 Cancel leaves the form without saving")
    public void cancel(Catalogue catalogue) {
        String name = catalogue.newName();
        openAddForm(catalogue);
        page.enter(catalogue.nameField, name);
        page.clickButton("Cancel");
        verifyTrue(page.isOnScreen(catalogue.listPath), "Cancel leads to the list, not to " + page.currentScreen());
        page.waitUntilLoaded();
        verifyFalse(page.isRowShown(name), "The cancelled record is in the list");
    }

    @Test(dataProvider = "catalogues", description = "CAT-007 The trash icon asks first: No keeps the record, Yes deletes it")
    public void deleteOne(Catalogue catalogue) {
        String name = record(catalogue);
        page.openScreen(catalogue.listPath);
        page.clickDeleteInRow(name);
        verifyTrue(page.dialogText().contains("The selected record will be permanently deleted"), "question: " + page.dialogText());
        page.cancelDelete();
        verifyTrue(page.isRowShown(name), "The record stays after No");
        page.clickDeleteInRow(name);
        verifyEquals(page.confirmDelete(), "Successfully Deleted", "toast");
        verifyFalse(page.isRowShown(name), "The deleted record is in the list");
    }

    @Test(dataProvider = "catalogues", description = "CAT-008 Ticked records are deleted together, the others stay")
    public void deleteSelected(Catalogue catalogue) {
        String first = record(catalogue);
        String second = record(catalogue);
        String other = record(catalogue);
        page.openScreen(catalogue.listPath);
        page.tickRows(first, second);
        verifyTrue(page.recordCount().startsWith("(2) Records Selected"), "The list counts the ticked records: " + page.recordCount());
        page.clickDeleteSelected();
        verifyEquals(page.confirmDelete(), "Successfully Deleted", "toast");
        verifyFalse(page.isRowShown(first) || page.isRowShown(second), "The deleted records are in the list");
        verifyTrue(page.isRowShown(other), "The record that was not ticked stays");
    }
}
