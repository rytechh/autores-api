package com.rytechh.autoresapi;

import java.net.URI;
import java.net.http.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class AutoresApiApplicationTests {
    private final HttpClient client = HttpClient.newHttpClient();
    private String base;
    private String token;

    private String request(String method, String path, String body, int status) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), method + " " + path + " " + response.body());
        return response.body();
    }

    @Test
    void authenticatedCatalogLifecycle() throws Exception {
        try (org.springframework.context.ConfigurableApplicationContext context = SpringApplication.run(AutoresApiApplication.class,
                "--server.port=0")) {
            base = "http://localhost:" + context.getEnvironment().getProperty("local.server.port") + "/api/";
            request("GET", "authors", "", 401);
            String credentials = """
                    {"email":"ana@example.org","password":"test-only"}
                    """;
            String registration = credentials.replace("{", "{\"name\":\"Ana\",");
            request("POST", "auth/register", registration.replace("test-only", "short"), 400);
            String created = request("POST", "auth/register", registration, 201);
            assertFalse(created.contains("password") || created.contains("test-only"));
            request("POST", "auth/register", registration.replace("ana@", "ANA@"), 409);
            request("POST", "auth/login", credentials.replace("test-only", "wrong-password"), 401);
            request("POST", "auth/login", credentials.replace("ana@", "unknown@"), 401);
            token = "invalid";
            request("GET", "works", "", 401);
            token = null;
            ObjectMapper json = new ObjectMapper();
            token = json.readTree(request("POST", "auth/login", credentials, 200)).get("accessToken").asString();
            String author = """
                    {"name":"Ana","country":"Brasil","cpf":"529.982.247-25","email":"ana@example.org"}
                    """;
            request("POST", "authors", author.replace("529.982.247-25", ""), 400);
            request("POST", "authors", author.replace("ana@example.org", "invalid"), 400);
            request("POST", "authors", author, 201);
            request("POST", "authors", author.replace("ana@", "other@").replace("529.982.247-25", "52998224725"), 409);
            String other = """
                    {"name":"Maria","country":"Chile"}
                    """;
            long second = json.readTree(request("POST", "authors", other, 201)).get("id").asLong();
            request("PUT", "authors/" + second, author.replace("529.982.247-25", "")
                    .replace("Brasil", "Chile").replace("ana@", "ANA@"), 409);
            request("PUT", "authors/1", author.replace("Ana", "Anita"), 200);
            assertTrue(request("GET", "authors/1", "", 200).contains("Anita"));
            String work = """
                    {"details":{"name":"Lua","publicationDate":"2024-01-01"},"authorIds":[1,%d]}
                    """.formatted(second);
            request("POST", "works", work.replace("2024-01-01", ""), 400);
            request("POST", "works", work, 201);
            request("POST", "works", work.replace("publicationDate", "exhibitionDate"), 201);
            assertEquals(2, json.readTree(request("GET", "works/1", "", 200)).get("authorIds").size());
            request("DELETE", "authors/1", "", 409);
            request("PUT", "works/1", work.replace("1,", ""), 200);
            request("DELETE", "works/2", "", 204);
            request("DELETE", "authors/1", "", 204);
            request("GET", "authors/1", "", 404);
            request("DELETE", "works/1", "", 204);
            assertEquals("[]", request("GET", "works", "", 200));
        }
    }
}
