package orangehrm.function.pim;

import pageObjects.pim.ProfilePO;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** One kind of record on the screens of an employee: a section with a table, whose form opens inside the page. */
final class ProfileRecord {
    final String name;
    final String screen;
    final String section;
    /** Fills in the form and returns the texts its row must show; the first one names the row. */
    Function<ProfilePO, List<String>> fill;
    List<String> required;
    /** Changes the open record and returns a text its row must show then. */
    Function<ProfilePO, String> change;
    /** A field with its limit, "" when the form has none. */
    String limitedField = "";
    int limit;
    /** Types an end before the start; the message then stands under endField. */
    Consumer<ProfilePO> wrongEnd;
    String endField;
    String endMessage;

    private ProfileRecord(String name, String screen, String section) {
        this.name = name;
        this.screen = screen;
        this.section = section;
    }

    static ProfileRecord of(String name, String screen, String section) {
        return new ProfileRecord(name, screen, section);
    }

    ProfileRecord fill(Function<ProfilePO, List<String>> newFill) {
        this.fill = newFill;
        return this;
    }

    ProfileRecord required(String... fields) {
        this.required = List.of(fields);
        return this;
    }

    ProfileRecord change(Function<ProfilePO, String> newChange) {
        this.change = newChange;
        return this;
    }

    ProfileRecord limit(String field, int length) {
        this.limitedField = field;
        this.limit = length;
        return this;
    }

    ProfileRecord end(Consumer<ProfilePO> newWrongEnd, String field, String message) {
        this.wrongEnd = newWrongEnd;
        this.endField = field;
        this.endMessage = message;
        return this;
    }

    @Override
    public String toString() {
        return name;
    }
}
