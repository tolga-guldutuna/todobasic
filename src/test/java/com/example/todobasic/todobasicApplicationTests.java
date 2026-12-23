package com.example.todobasic;

import com.example.todobasic.entity.ToDo;
import com.example.todobasic.repository.ToDoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class todobasicApplicationTests {

    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");
    private static final String PASSWORD = "example-password";

    @LocalServerPort
    int port;

    @Autowired
    ToDoRepository todos;

    @Test
    void registrationLoginTodoCrudAndAuthorization() throws Exception {
        Browser alice = new Browser();
        Browser bob = new Browser();
        assertThat(alice.get("/todo/create").statusCode()).isEqualTo(302);
        assertThat(alice.get("/register").statusCode()).isEqualTo(200);
        assertThat(alice.post("/register", Map.of("username", "alice", "password", PASSWORD,
                "matchingPassword", "mismatch"), "/register").body()).contains("Password not matching");
        register(alice, "alice");
        register(bob, "bob");
        assertThat(bob.post("/register", Map.of("username", "alice", "password", PASSWORD,
                "matchingPassword", PASSWORD), "/register").body()).contains("Username already registered");
        login(alice, "alice");
        login(bob, "bob");

        assertThat(alice.get("/").body()).contains("No data");
        assertThat(alice.get("/todo/create").statusCode()).isEqualTo(200);
        assertThat(alice.post("/todo/create", Map.of("id", "0", "title", ""), "/todo/create").statusCode())
                .isEqualTo(200);
        assertThat(alice.post("/todo/create", todoForm("0", "first todo"), "/todo/create").statusCode())
                .isEqualTo(302);
        assertThat(alice.get("/").body()).contains("first todo", "alice");
        assertThat(bob.get("/").body()).doesNotContain("first todo");
        ToDo original = todos.findAll().iterator().next();
        String id = original.getId().toString();
        String editPath = "/todo/" + id;
        String deletePath = "/todo/delete/" + id;
        assertThat(alice.get(editPath).body()).contains("first todo");
        assertThat(bob.get(editPath).statusCode()).isEqualTo(404);
        assertThat(bob.post("/todo/create", todoForm(id, "stolen"), "/todo/create").statusCode())
                .isEqualTo(404);
        assertThat(bob.post(deletePath, Map.of(), "/").statusCode()).isEqualTo(404);
        assertThat(alice.get(deletePath).statusCode()).isEqualTo(405);
        assertThat(alice.sendPost(deletePath, Map.of()).statusCode()).isEqualTo(403);
        assertThat(alice.post("/todo/create", todoForm(id, "updated todo"), editPath).statusCode())
                .isEqualTo(302);
        ToDo updated = todos.findById(original.getId()).orElseThrow();
        assertThat(updated.getCreatedDate()).isEqualTo(original.getCreatedDate());
        assertThat(updated.getTitle()).isEqualTo("updated todo");
        assertThat(alice.post(deletePath, Map.of(), "/").statusCode()).isEqualTo(302);
        assertThat(alice.get("/").body()).contains("No data");
        assertThat(alice.post("/logout", Map.of(), "/").statusCode()).isEqualTo(302);
        assertThat(alice.get("/").statusCode()).isEqualTo(302);
    }

    private void register(Browser browser, String username) throws Exception {
        var response = browser.post("/register", Map.of("username", username, "password", PASSWORD,
                "matchingPassword", PASSWORD), "/register");
        assertThat(response.statusCode()).isEqualTo(302);
        assertThat(response.headers().firstValue("Location").orElseThrow()).endsWith("/login");
    }

    private void login(Browser browser, String username) throws Exception {
        var response = browser.post("/authenticateTheUser", Map.of("username", username, "password", PASSWORD), "/login");
        assertThat(response.statusCode()).isEqualTo(302);
        assertThat(browser.get("/").statusCode()).isEqualTo(200);
    }

    private Map<String, String> todoForm(String id, String title) {
        return Map.of("id", id, "title", title, "description", "Task details",
                "targetDate", "2027-01-01", "status", "TO_BE_HELD");
    }

    private class Browser {
        private final HttpClient client = HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();

        private HttpResponse<String> get(String path) throws Exception {
            return client.send(HttpRequest.newBuilder(uri(path)).GET().build(), HttpResponse.BodyHandlers.ofString());
        }

        private HttpResponse<String> post(String path, Map<String, String> fields, String tokenPage) throws Exception {
            var form = new java.util.HashMap<>(fields);
            var matcher = CSRF.matcher(get(tokenPage).body());
            assertThat(matcher.find()).as("CSRF token on %s", tokenPage).isTrue();
            form.put("_csrf", matcher.group(1));
            return sendPost(path, form);
        }

        private HttpResponse<String> sendPost(String path, Map<String, String> fields) throws Exception {
            String body = fields.entrySet().stream()
                    .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                    .collect(Collectors.joining("&"));
            return client.send(HttpRequest.newBuilder(uri(path))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
        }

        private URI uri(String path) {
            return URI.create("http://localhost:" + port + path);
        }
    }
}
