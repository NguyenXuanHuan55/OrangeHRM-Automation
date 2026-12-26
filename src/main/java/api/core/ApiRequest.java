package api.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.qameta.allure.Allure;
import io.restassured.builder.MultiPartSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.MultiPartSpecification;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One call of the REST API, "admin/job-titles/{id}" being the path after /api/v2/. Every call is a step of the report with its request
 * and answer (passwords masked) and a line of the coverage record (CallRecord).
 */
public final class ApiRequest {
    /** Exactly this text: with any other header OrangeHRM sends a refused call to the login page. */
    private static final String JSON_ONLY = "application/json";
    private static final Logger log = LogManager.getLogger(ApiRequest.class);
    static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final String API = "api/v2/";

    private final ApiSession session;
    private final String method;
    private final String prefix;
    private final String path;
    private final Map<String, Object> query = new LinkedHashMap<>();
    private final Map<String, String> fields = new LinkedHashMap<>();
    private MultiPartSpecification file;
    private String token;
    private Object body;

    private ApiRequest(ApiSession session, String method, String prefix, String path) {
        this.session = session;
        this.method = method;
        this.prefix = prefix;
        this.path = path;
    }

    /** "GET", "admin/job-titles/{id}", 7 */
    public static ApiRequest of(ApiSession session, String method, String path, Object... pathValues) {
        return new ApiRequest(session, method, API, fill(path, pathValues));
    }

    /** A page or a file, "pim/viewPhoto/empNumber/{empNumber}" being the path after index.php/. */
    public static ApiRequest page(ApiSession session, String path, Object... pathValues) {
        return new ApiRequest(session, "GET", "", fill(path, pathValues));
    }

    /** A form sent to a page, as another application does that asks for a token: "oauth2/token". */
    public static ApiRequest form(ApiSession session, String path, Map<String, String> fields) {
        ApiRequest request = new ApiRequest(session, "POST", "", path);
        request.fields.putAll(fields);
        return request;
    }

    private static String fill(String path, Object... values) {
        String filled = path;
        for (Object value : values) {
            filled = filled.replaceFirst("\\{\\w+}", String.valueOf(value));
        }
        return filled;
    }

    /** "limit", 50, "sortField", "u.userName"; a null value is left out. */
    public ApiRequest query(Object... namesAndValues) {
        query.putAll(JsonBody.of(namesAndValues));
        return this;
    }

    public ApiRequest body(Object jsonBody) {
        this.body = jsonBody;
        return this;
    }

    /** A file sent with the fields of a form. */
    public ApiRequest file(String field, String name, String type, String content) {
        this.file = new MultiPartSpecBuilder(content.getBytes(StandardCharsets.UTF_8)).controlName(field).fileName(name).mimeType(type).build();
        return this;
    }

    /** The token of an OAuth client instead of the cookie of a session. */
    public ApiRequest bearer(String accessToken) {
        this.token = accessToken;
        return this;
    }

    public ApiResponse send() {
        return Allure.step(method + " " + path + (query.isEmpty() ? "" : " " + query) + " as " + session.who(), this::sendInStep);
    }

    private ApiResponse sendInStep() {
        RequestSpecification call = HttpCalls.request(session.cookies()).accept(prefix.isEmpty() ? "*/*" : JSON_ONLY);
        query.forEach((name, value) -> call.queryParam(name, value));
        if (file != null) {
            call.multiPart(file);
            fields.forEach(call::multiPart);
        } else if (!fields.isEmpty()) {
            call.contentType(ContentType.URLENC).formParams(fields);
        }
        if (token != null) {
            call.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            call.contentType(ContentType.JSON).body(json(body));
            Allure.addAttachment("Request", "application/json", Masking.mask(json(body)));
        }
        Response answer = call.request(method, ApiSession.baseUrl() + prefix + path);
        session.keep(answer.getDetailedCookies());
        ApiResponse response = new ApiResponse(method + " " + path, answer.statusCode(), answer.getContentType(), answer.asByteArray(),
                answer.getHeader("Location"));
        if (prefix.isEmpty()) {
            CallRecord.screen(path);
        } else {
            CallRecord.api(method, path, response.status());
        }
        log.info("{} {} {} -> {} ({} ms)", method, path, query.isEmpty() ? "" : query, response.status(), answer.time());
        log.debug("Answer {}", prefix.isEmpty() ? response.contentType() : Masking.mask(response.text()));
        if (!prefix.isEmpty()) {
            Allure.addAttachment("Answer " + response.status(), "application/json", Masking.mask(response.text()));
        }
        return response;
    }

    private static String json(Object value) {
        try {
            return JSON.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Not a JSON body: " + value, e);
        }
    }
}
