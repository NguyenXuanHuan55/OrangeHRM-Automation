package orangehrm.api.crud;

import api.core.ApiSession;
import api.core.Resource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/** What the tests of CrudApiTest need to know about one kind of record: how to make one, which rules it has, where it is saved. */
final class CrudSpec {
    final String name;
    final Function<ApiSession, Resource> resource;
    /** A valid new record, different at every call. */
    Supplier<Map<String, Object>> body;
    /** Other valid values for the same record; the same fields as the body unless set. */
    Supplier<Map<String, Object>> change;
    String idField = "id";
    /** The text that names a record: its field in the request and in the answer. */
    String nameField = "name";
    String nameInAnswer = "name";
    String table;
    String idColumn = "id";
    String nameColumn = "name";
    /** For the tables that number the records of each employee on their own: "emp_number = 7". */
    Supplier<String> alsoWhere = () -> "1 = 1";
    /** Set when a deleted record stays in the table with a mark. */
    String deletedMark;
    final List<String> required = new ArrayList<>();
    /** Required in a new record; in a change it may be left out and keeps its value. */
    final Set<String> optionalOnChange = new HashSet<>();
    final Map<String, Integer> limits = new LinkedHashMap<>();
    /** Fields that only take digits, so their longest text is made of digits. */
    final Set<String> digits = new HashSet<>();
    boolean unique;
    /** An id no record has; some ids only go up to 100. */
    int unknownId = 99_999_999;
    /** What the list needs to show every record of the tests. */
    Object[] listQuery = {};
    /** The rules an open bug breaks for this record ("delete", "required:startTime"); CrudBugsApiTest has them. */
    final Set<String> bugs = new HashSet<>();

    private CrudSpec(String name, Function<ApiSession, Resource> resource) {
        this.name = name;
        this.resource = resource;
    }

    static CrudSpec of(String name, Function<ApiSession, Resource> resource) {
        return new CrudSpec(name, resource);
    }

    CrudSpec body(Supplier<Map<String, Object>> newBody) {
        this.body = newBody;
        if (change == null) {
            change = newBody;
        }
        return this;
    }

    CrudSpec change(Supplier<Map<String, Object>> newChange) {
        this.change = newChange;
        return this;
    }

    CrudSpec named(String field, String inAnswer) {
        this.nameField = field;
        this.nameInAnswer = inAnswer;
        return this;
    }

    CrudSpec savedIn(String newTable, String newIdColumn, String newNameColumn) {
        this.table = newTable;
        this.idColumn = newIdColumn;
        this.nameColumn = newNameColumn;
        return this;
    }

    CrudSpec where(Supplier<String> condition) {
        this.alsoWhere = condition;
        return this;
    }

    CrudSpec keepsDeleted(String mark) {
        this.deletedMark = mark;
        return this;
    }

    CrudSpec required(String... fields) {
        required.addAll(List.of(fields));
        return this;
    }

    CrudSpec optionalOnChange(String... fields) {
        optionalOnChange.addAll(List.of(fields));
        return this;
    }

    CrudSpec limit(String field, int length) {
        limits.put(field, length);
        return this;
    }

    CrudSpec limitDigits(String field, int length) {
        digits.add(field);
        return limit(field, length);
    }

    CrudSpec unknownId(int id) {
        this.unknownId = id;
        return this;
    }

    CrudSpec listQuery(Object... query) {
        this.listQuery = query;
        return this;
    }

    CrudSpec bug(String... rules) {
        bugs.addAll(List.of(rules));
        return this;
    }

    boolean follows(String rule) {
        return !bugs.contains(rule);
    }

    CrudSpec unique() {
        this.unique = true;
        return this;
    }

    @Override
    public String toString() {
        return name;
    }
}
