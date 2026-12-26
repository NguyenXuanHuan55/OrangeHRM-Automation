package api.core;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * One resource of the API as one user sees it. OrangeHRM gives all of them the same shape: the collection takes GET, POST and DELETE
 * with {"ids": [...]}, one record takes GET and PUT.
 */
public class Resource {
    private final ApiSession session;
    private final String path;

    public Resource(ApiSession session, String path, Object... pathValues) {
        String filled = path;
        for (Object value : pathValues) {
            filled = filled.replaceFirst("\\{\\w+}", String.valueOf(value));
        }
        this.session = session;
        this.path = filled;
    }

    /** A resource below this one: "{id}/comments". */
    public Resource sub(String subPath, Object... pathValues) {
        return new Resource(session, path + "/" + subPath, pathValues);
    }

    public ApiResponse list(Object... query) {
        return ApiRequest.of(session, "GET", path).query(query).send();
    }

    public ApiResponse get(Object id, Object... query) {
        return ApiRequest.of(session, "GET", path + "/" + id).query(query).send();
    }

    public ApiResponse create(Map<String, Object> body) {
        return ApiRequest.of(session, "POST", path).body(body).send();
    }

    public ApiResponse update(Object id, Map<String, Object> body) {
        return ApiRequest.of(session, "PUT", path + "/" + id).body(body).send();
    }

    /** PUT on the resource itself, for the ones that are a single record (a setting, the job details of an employee). */
    public ApiResponse replace(Map<String, Object> body) {
        return ApiRequest.of(session, "PUT", path).body(body).send();
    }

    public ApiResponse delete(Object... ids) {
        return deleteAll(Arrays.asList(ids));
    }

    public ApiResponse deleteAll(List<?> ids) {
        // Some resources only take whole numbers, so an id read back as text becomes a number again
        List<Object> numbers = ids.stream().map(id -> String.valueOf(id).matches("\\d{1,9}") ? Integer.valueOf(String.valueOf(id)) : (Object) id)
                .toList();
        return ApiRequest.of(session, "DELETE", path).body(JsonBody.of("ids", numbers)).send();
    }

    /** DELETE of one record by its own address, without a body. */
    public ApiResponse deleteOne(Object id) {
        return ApiRequest.of(session, "DELETE", path + "/" + id).send();
    }

    /** DELETE of the resource itself, for the ones that are a single record. */
    public ApiResponse remove() {
        return ApiRequest.of(session, "DELETE", path).send();
    }

    /** DELETE of the resource itself with a body of its own. */
    public ApiResponse deleteBody(Map<String, Object> body) {
        return ApiRequest.of(session, "DELETE", path).body(body).send();
    }
}
