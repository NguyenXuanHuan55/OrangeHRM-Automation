package orangehrm.api.crud;

import api.core.ApiResponse;
import api.core.JsonBody;
import api.core.Resource;
import database.Database;
import io.qameta.allure.Feature;
import orangehrm.api.ApiBaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.TestNames;

import java.util.List;
import java.util.Map;

/** The rules every catalogue and every list of the API shares, checked on each of them; CrudSpecs says what is special to one. */
@Feature("API: rules every record shares")
public class CrudApiTest extends ApiBaseTest {
    private final CrudSpecs specs = new CrudSpecs(people, cleanup);

    @DataProvider(name = "records", parallel = true)
    public Object[] records(java.lang.reflect.Method test) {
        return specs.all().stream().filter(spec -> spec.follows(test.getName())).toArray();
    }

    @DataProvider(name = "requiredFields", parallel = true)
    public Object[][] requiredFields(java.lang.reflect.Method test) {
        boolean change = test.getName().equals("requiredFieldOnUpdate");
        return specs.all().stream().flatMap(spec -> spec.required.stream()
                .filter(field -> !(change && spec.optionalOnChange.contains(field)))
                .filter(field -> spec.follows("required:" + field)).map(field -> new Object[]{spec, field})).toArray(Object[][]::new);
    }

    @DataProvider(name = "limits", parallel = true)
    public Object[][] limits(java.lang.reflect.Method test) {
        return specs.all().stream().flatMap(spec -> spec.limits.entrySet().stream()
                .filter(limit -> spec.follows(test.getName() + ":" + limit.getKey()))
                .map(limit -> new Object[]{spec, limit.getKey(), limit.getValue()})).toArray(Object[][]::new);
    }

    @DataProvider(name = "uniqueRecords", parallel = true)
    public Object[] uniqueRecords() {
        return specs.all().stream().filter(spec -> spec.unique && spec.follows("duplicate")).toArray();
    }

    private Resource resource(CrudSpec spec) {
        return spec.resource.apply(admin());
    }

    private ApiResponse list(CrudSpec spec, Object... paging) {
        Object[] query = new Object[paging.length + spec.listQuery.length];
        System.arraycopy(paging, 0, query, 0, paging.length);
        System.arraycopy(spec.listQuery, 0, query, paging.length, spec.listQuery.length);
        return resource(spec).list(query);
    }

    private static String textOf(CrudSpec spec, String field, int length) {
        return spec.digits.contains(field) ? "1".repeat(length) : TestNames.ofLength(length);
    }

    private ApiResponse create(CrudSpec spec, Map<String, Object> body) {
        ApiResponse created = resource(spec).create(body);
        String id = created.field(spec.idField);
        if (!id.isEmpty()) {
            cleanup.add(() -> resource(spec).delete(id));
        }
        return created;
    }

    private String savedName(CrudSpec spec, Object id) {
        return Database.value("select " + spec.nameColumn + " from " + spec.table + " where " + spec.idColumn + " = ? and "
                + spec.alsoWhere.get(), id);
    }

    @Test(dataProvider = "records", description = "API-CRUD-001 A new record is returned, listed and saved")
    public void create(CrudSpec spec) {
        Map<String, Object> body = spec.body.get();
        ApiResponse created = create(spec, body);
        verifyStatus(created, 200);
        String id = created.orFail().field(spec.idField);
        String name = String.valueOf(body.get(spec.nameField));

        verifyEquals(created.field(spec.nameInAnswer), name, "name in the answer");
        ApiResponse read = resource(spec).get(id);
        verifyStatus(read, 200);
        verifyEquals(read.field(spec.nameInAnswer), name, "name when read again");
        verifyEquals(savedName(spec, id), name, "name in the database");
        verifyTrue(list(spec, "limit", 0).column(spec.idField).contains(id), "The list has the new record");
    }

    @Test(dataProvider = "records", description = "API-CRUD-002 A change is returned and saved")
    public void update(CrudSpec spec) {
        String id = create(spec, spec.body.get()).orFail().field(spec.idField);
        Map<String, Object> change = spec.change.get();
        String newName = String.valueOf(change.get(spec.nameField));

        ApiResponse updated = resource(spec).update(id, change);
        verifyStatus(updated, 200);
        verifyEquals(updated.field(spec.nameInAnswer), newName, "name in the answer");
        verifyEquals(resource(spec).get(id).field(spec.nameInAnswer), newName, "name when read again");
        verifyEquals(savedName(spec, id), newName, "name in the database");
    }

    @Test(dataProvider = "records", description = "API-CRUD-003 Two deleted records are gone, a third one stays")
    public void delete(CrudSpec spec) {
        String first = create(spec, spec.body.get()).orFail().field(spec.idField);
        String second = create(spec, spec.body.get()).orFail().field(spec.idField);
        String third = create(spec, spec.body.get()).orFail().field(spec.idField);

        verifyStatus(resource(spec).delete(first, second), 200);
        List<String> left = list(spec, "limit", 0).column(spec.idField);
        verifyFalse(left.contains(first) || left.contains(second), "The list still has a deleted record");
        verifyTrue(left.contains(third), "The list still has the third record");
        String condition = spec.idColumn + " = ? and " + spec.alsoWhere.get();
        if (spec.deletedMark == null) {
            verifyEquals(Database.count(spec.table, condition, first), 0, "rows of the deleted record in the database");
        } else {
            verifyEquals(Database.count(spec.table, condition + " and " + spec.deletedMark, first), 1, "rows marked as deleted");
        }
        verifyEquals(Database.count(spec.table, condition, third), 1, "rows of the third record in the database");
    }

    @Test(dataProvider = "requiredFields", description = "API-CRUD-004 A record without a required field is refused")
    public void requiredField(CrudSpec spec, String field) {
        ApiResponse answer = create(spec, JsonBody.without(spec.body.get(), field));
        verifyRefuses(answer, field);
    }

    @Test(dataProvider = "requiredFields", description = "API-CRUD-005 A change without a required field is refused and changes nothing")
    public void requiredFieldOnUpdate(CrudSpec spec, String field) {
        Map<String, Object> body = spec.body.get();
        String id = create(spec, body).orFail().field(spec.idField);
        verifyRefuses(resource(spec).update(id, JsonBody.without(spec.change.get(), field)), field);
        verifyEquals(savedName(spec, id), String.valueOf(body.get(spec.nameField)), "name in the database");
    }

    @Test(dataProvider = "limits", description = "API-CRUD-006 The longest allowed text is saved in full, in a new record and in a changed one")
    public void longestText(CrudSpec spec, String field, int limit) {
        String text = textOf(spec, field, limit);
        ApiResponse created = create(spec, JsonBody.with(spec.body.get(), field, text));
        verifyStatus(created, 200);
        if (created.status() == 200) {
            ApiResponse read = resource(spec).get(created.field(spec.idField));
            verifyTrue(read.data().toString().contains("\"" + text + "\""), "The whole text of " + limit + " characters is read back");
        }
        String changed = create(spec, spec.body.get()).orFail().field(spec.idField);
        String newText = textOf(spec, field, limit);
        verifyStatus(resource(spec).update(changed, JsonBody.with(spec.change.get(), field, newText)), 200);
        verifyTrue(resource(spec).get(changed).data().toString().contains("\"" + newText + "\""), "The whole text is read back after a change");
    }

    @Test(dataProvider = "limits", description = "API-CRUD-007 A text one character too long is refused, in a new record and in a changed one")
    public void tooLongText(CrudSpec spec, String field, int limit) {
        verifyRefuses(create(spec, JsonBody.with(spec.body.get(), field, textOf(spec, field, limit + 1))), field);
        String id = create(spec, spec.body.get()).orFail().field(spec.idField);
        verifyRefuses(resource(spec).update(id, JsonBody.with(spec.change.get(), field, textOf(spec, field, limit + 1))), field);
    }

    @Test(dataProvider = "uniqueRecords", description = "API-CRUD-008 A second record with the same name is refused")
    public void duplicate(CrudSpec spec) {
        Map<String, Object> body = spec.body.get();
        String id = create(spec, body).orFail().field(spec.idField);
        Map<String, Object> second = JsonBody.with(spec.body.get(), spec.nameField, body.get(spec.nameField));
        verifyRefuses(create(spec, second), spec.nameField);

        String other = create(spec, spec.body.get()).orFail().field(spec.idField);
        verifyRefuses(resource(spec).update(other, second), spec.nameField);
        verifyStatus(resource(spec).update(id, body), 200);
    }

    @Test(dataProvider = "records", description = "API-CRUD-009 Reading, changing and deleting an unknown record is refused")
    public void unknownRecord(CrudSpec spec) {
        verifyStatus(resource(spec).get(spec.unknownId), 404);
        verifyStatus(resource(spec).update(spec.unknownId, spec.change.get()), 404);
        verifyStatus(resource(spec).delete(spec.unknownId), 404);
    }

    @Test(dataProvider = "records", description = "API-CRUD-010 Accents, quotes and HTML come back as they were typed")
    public void specialCharacters(CrudSpec spec) {
        if (!spec.limits.containsKey(spec.nameField)) {
            return;
        }
        String text = "Đặng \"Ü\" <b>&'% " + TestNames.id();
        ApiResponse created = create(spec, JsonBody.with(spec.body.get(), spec.nameField, text));
        verifyStatus(created, 200);
        if (created.status() == 200) {
            String id = created.field(spec.idField);
            verifyEquals(resource(spec).get(id).field(spec.nameInAnswer), text, "text when read again");
            verifyEquals(savedName(spec, id), text, "text in the database");
        }
    }

    @Test(dataProvider = "records", description = "API-CRUD-011 The list keeps to limit and offset and counts every record")
    public void paging(CrudSpec spec) {
        create(spec, spec.body.get()).orFail();
        create(spec, spec.body.get()).orFail();
        ApiResponse all = list(spec, "limit", 0);
        ApiResponse firstPage = list(spec, "limit", 1);
        ApiResponse secondPage = list(spec, "limit", 1, "offset", 1);
        verifyEquals(firstPage.data().size(), 1, "records on a page of one");
        verifyTrue(all.total() >= 2 && all.total() == all.data().size(), "The total " + all.total() + " counts the " + all.data().size() + " records");
        verifyFalse(firstPage.column(spec.idField).equals(secondPage.column(spec.idField)), "Two pages show the same record");
        verifyRefuses(list(spec, "limit", -1), "limit");
    }

    @Test(dataProvider = "records", description = "API-CRUD-012 A field the record does not have is refused")
    public void unknownField(CrudSpec spec) {
        verifyRefuses(create(spec, JsonBody.with(spec.body.get(), "autoUnknownField", "x")), "autoUnknownField");
    }
}
