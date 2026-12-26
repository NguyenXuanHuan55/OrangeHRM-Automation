package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.GlobalConstants;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/** The mail server of the test installation (Mailpit): every email the application sends ends up here, none leaves the computer. */
public final class Mailbox {
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Duration WAIT = Duration.ofSeconds(15);

    private Mailbox() {
    }

    /** Waits for an email to this address; its subject and text. */
    public static Optional<Email> waitForEmailTo(String address) {
        Instant end = Instant.now().plus(WAIT);
        do {
            JsonNode found = get("search?query=" + URLEncoder.encode("to:\"" + address + "\"", StandardCharsets.UTF_8)).path("messages");
            if (!found.isEmpty()) {
                JsonNode mail = get("message/" + found.get(0).path("ID").asText());
                return Optional.of(new Email(mail.path("Subject").asText(), mail.path("Text").asText() + mail.path("HTML").asText()));
            }
            pause();
        } while (Instant.now().isBefore(end));
        return Optional.empty();
    }

    private static JsonNode get(String path) {
        try {
            HttpResponse<String> answer = HTTP.send(HttpRequest.newBuilder(URI.create(GlobalConstants.MAIL_API_URL + path)).build(),
                    HttpResponse.BodyHandlers.ofString());
            return JSON.readTree(answer.body());
        } catch (IOException e) {
            throw new IllegalStateException("The mail server does not answer at " + GlobalConstants.MAIL_API_URL, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static void pause() {
        java.util.concurrent.locks.LockSupport.parkNanos(Duration.ofMillis(300).toNanos());
    }

    public record Email(String subject, String text) {
    }
}
