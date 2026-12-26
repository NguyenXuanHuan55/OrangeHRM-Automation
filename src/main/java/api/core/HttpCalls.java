package api.core;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RedirectConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.Cookies;
import io.restassured.specification.RequestSpecification;

/** The one place that uses REST Assured to send; nothing is set on its static configuration. */
final class HttpCalls {
    private static final int TIMEOUT_MS = 60_000;

    private HttpCalls() {
    }

    static RequestSpecification request(Cookies cookies) {
        RestAssuredConfig config = RestAssuredConfig.config()
                .redirect(RedirectConfig.redirectConfig().followRedirects(false))
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", TIMEOUT_MS)
                        .setParam("http.socket.timeout", TIMEOUT_MS));
        return RestAssured.given().config(config).urlEncodingEnabled(true).cookies(cookies);
    }
}
