package api.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The answer of a call: {"data": ..., "meta": ..., "rels": ...}, or {"error": {"status", "message", "data"}}. */
public final class ApiResponse {
    private final String call;
    private final int status;
    private final String contentType;
    private final byte[] bytes;
    private final String location;

    ApiResponse(String call, int status, String contentType, byte[] bytes, String location) {
        this.call = call;
        this.status = status;
        this.contentType = contentType;
        this.bytes = bytes;
        this.location = location;
    }

    public int status() {
        return status;
    }

    public String contentType() {
        return contentType == null ? "" : contentType;
    }

    public String location() {
        return location == null ? "" : location;
    }

    public String text() {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public JsonNode json() {
        try {
            JsonNode node = ApiRequest.JSON.readTree(bytes);
            return node == null ? MissingNode.getInstance() : node;
        } catch (IOException e) {
            return MissingNode.getInstance();
        }
    }

    /** For a call that prepares or cleans up: stops with the answer when it failed. */
    public ApiResponse orFail() {
        if (status < 200 || status > 299) {
            throw new IllegalStateException(call + " answered " + status + ": " + text());
        }
        return this;
    }

    public JsonNode data() {
        return json().path("data");
    }

    /** "jobTitle.name" of the data; "" when it is missing or null. */
    public String field(String dottedPath) {
        return text(data(), dottedPath);
    }

    public int id() {
        return orFail().data().path("id").asInt();
    }

    public JsonNode meta() {
        return json().path("meta");
    }

    public int total() {
        return meta().path("total").asInt(-1);
    }

    /** The values of one field in every row of the data. */
    public List<String> column(String dottedPath) {
        List<String> values = new ArrayList<>();
        data().forEach(row -> values.add(text(row, dottedPath)));
        return values;
    }

    /** The row whose field has this value, or a missing node. */
    public JsonNode row(String dottedPath, Object value) {
        for (JsonNode row : data()) {
            if (text(row, dottedPath).equals(String.valueOf(value))) {
                return row;
            }
        }
        return MissingNode.getInstance();
    }

    public String errorMessage() {
        return text(json(), "error.message");
    }

    /** The names of the fields a 422 answer refuses. */
    public List<String> invalidFields() {
        List<String> names = new ArrayList<>();
        json().path("error").path("data").path("invalidParamKeys").forEach(name -> names.add(name.asText()));
        return names;
    }

    public static String text(JsonNode node, String dottedPath) {
        JsonNode found = node;
        for (String name : dottedPath.split("\\.")) {
            found = found.path(name);
        }
        return found.isNull() || found.isMissingNode() ? "" : found.isValueNode() ? found.asText() : found.toString();
    }

    @Override
    public String toString() {
        return call + " -> " + status + " " + Masking.mask(text());
    }
}
