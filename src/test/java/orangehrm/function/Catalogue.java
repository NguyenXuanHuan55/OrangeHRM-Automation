package orangehrm.function;

import api.core.JsonBody;
import api.core.Resource;
import pageObjects.OrangeBasePage;
import utils.TestNames;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/** One list of records with an Add form: where it is, what its fields are called, which rules the form has. */
public final class Catalogue {
    final String name;
    final String listPath;
    final String nameField;
    final String nameColumn;
    final int nameLimit;
    final Resource resource;
    /** The request that makes a record with this name, for the records a test only needs. */
    Function<String, Map<String, Object>> body = record -> JsonBody.of("name", record);
    /** Fills in what else the Add form requires. */
    Consumer<OrangeBasePage> otherFields = page -> { };
    String[] otherRequired = {};
    /** The screen after Save; the list unless set. */
    String savedPath;
    boolean asksForUniqueName = true;
    /** False when the form leaves the page in the moment it shows its toast: nobody can read that toast for sure. */
    boolean toastStays = true;

    private Catalogue(String name, String listPath, String nameField, String nameColumn, int nameLimit, Resource resource) {
        this.name = name;
        this.listPath = listPath;
        this.nameField = nameField;
        this.nameColumn = nameColumn;
        this.nameLimit = nameLimit;
        this.resource = resource;
        this.savedPath = listPath;
    }

    public static Catalogue of(String name, String listPath, String nameField, String nameColumn, int nameLimit, Resource resource) {
        return new Catalogue(name, listPath, nameField, nameColumn, nameLimit, resource);
    }

    public Catalogue body(Function<String, Map<String, Object>> newBody) {
        this.body = newBody;
        return this;
    }

    public Catalogue alsoRequires(Consumer<OrangeBasePage> fill, String... fields) {
        this.otherFields = fill;
        this.otherRequired = fields;
        return this;
    }

    public Catalogue afterSave(String path) {
        this.savedPath = path;
        return this;
    }

    public Catalogue toastLeavesAtOnce() {
        this.toastStays = false;
        return this;
    }

    public Catalogue repeatedNamesAllowed() {
        this.asksForUniqueName = false;
        return this;
    }

    String newName() {
        return TestNames.unique("UI");
    }

    @Override
    public String toString() {
        return name;
    }
}
