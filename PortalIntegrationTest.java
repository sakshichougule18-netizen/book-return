package com.bookexchange;

import com.bookexchange.config.AppConfig;
import com.bookexchange.util.JsonUtil;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end HTTP + MySQL integration test.
 * Runs automatically whenever a MySQL 8 instance is reachable on the configured host/port.
 */
class PortalIntegrationTest {

    @Test
    @SuppressWarnings("unchecked")
    void endToEndStudentAndAdminWorkflow() throws Exception {
        AppConfig baseConfig = AppConfig.load(Path.of("config/application.properties"));

        // Skip gracefully if MySQL is not running in this environment
        boolean mysqlUp = false;
        try (Connection c = DriverManager.getConnection(
                baseConfig.getServerJdbcUrl(),
                baseConfig.getDbUsername(),
                baseConfig.getDbPassword())) {
            mysqlUp = c.isValid(2);
        } catch (Exception ignored) {}
        Assumptions.assumeTrue(mysqlUp, "MySQL server is not running; skipping DB integration test.");

        // Use port 0 so OS assigns an ephemeral port
        Path tempConfigFile = Files.createTempFile("bookbridge-test-", ".properties");
        Files.writeString(tempConfigFile,
                "server.port=0\n"
                + "server.webDir=web\n"
                + "server.uploadDir=uploads\n"
                + "db.host=" + baseConfig.getDbHost() + "\n"
                + "db.port=" + baseConfig.getDbPort() + "\n"
                + "db.name=" + baseConfig.getDbName() + "\n"
                + "db.username=" + baseConfig.getDbUsername() + "\n"
                + "db.password=" + baseConfig.getDbPassword() + "\n"
                + "db.autoInit=true\n"
                + "db.sqlFile=database/book_exchange_db.sql\n"
                + "auth.secret=TestSecret2026\n"
                + "auth.sessionHours=1\n",
                StandardCharsets.UTF_8);

        AppConfig testConfig = AppConfig.load(tempConfigFile);
        Main app = new Main(testConfig);
        app.start();
        String baseUrl = "http://localhost:" + app.getPort();

        try {
            HttpClient studentClient = HttpClient.newBuilder()
                    .cookieHandler(new CookieManager())
                    .build();
            HttpClient requesterClient = HttpClient.newBuilder()
                    .cookieHandler(new CookieManager())
                    .build();
            HttpClient adminClient = HttpClient.newBuilder()
                    .cookieHandler(new CookieManager())
                    .build();

            // 1. Static frontend page serves cleanly
            HttpResponse<String> homeResp = studentClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/index.html")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, homeResp.statusCode());
            assertTrue(homeResp.body().contains("BookBridge"));

            // 2. Register a new student
            String uniqueEmail = "teststudent-" + System.currentTimeMillis() + "@college.edu";
            HttpResponse<String> regResp = postJson(studentClient, baseUrl + "/api/auth/register", Map.of(
                    "fullName", "Test Student",
                    "email", uniqueEmail,
                    "password", "Pass@123",
                    "department", "Computer Science",
                    "semester", 4,
                    "phone", "9998887776"
            ));
            assertEquals(201, regResp.statusCode(), regResp.body());

            // 3. CREATE: Student adds a new book listing (and test validation rejects blank title)
            HttpResponse<String> invalidBookResp = postJson(studentClient, baseUrl + "/api/books", Map.of(
                    "title", "   ",
                    "author", "Andrew Tanenbaum",
                    "subject", "Computer Networks",
                    "category", "Computer Science",
                    "semester", 5,
                    "condition", "LIKE_NEW",
                    "price", 310,
                    "description", "Invalid blank title."
            ));
            assertEquals(400, invalidBookResp.statusCode(), invalidBookResp.body());

            HttpResponse<String> createBookResp = postJson(studentClient, baseUrl + "/api/books", Map.of(
                    "title", "Computer Networks Integration Test Book",
                    "author", "Andrew Tanenbaum",
                    "subject", "Computer Networks",
                    "category", "Computer Science",
                    "semester", 5,
                    "condition", "LIKE_NEW",
                    "price", 310,
                    "exchangePreference", "Swap or Cash",
                    "description", "Clean textbook for integration verification."
            ));
            assertEquals(201, createBookResp.statusCode(), createBookResp.body());
            Map<String, Object> createdBookBody = JsonUtil.fromJson(createBookResp.body(), Map.class);
            Map<String, Object> bookMap = (Map<String, Object>) createdBookBody.get("book");
            long createdBookId = ((Number) bookMap.get("id")).longValue();

            // 4. READ: Verify book appears in search and single-book lookup
            HttpResponse<String> searchResp = studentClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/books?q=Tanenbaum")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, searchResp.statusCode());
            assertTrue(searchResp.body().contains("Computer Networks Integration Test Book"));

            HttpResponse<String> readOneResp = studentClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/books/" + createdBookId)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, readOneResp.statusCode());
            assertTrue(readOneResp.body().contains("Andrew Tanenbaum"));

            // 5. UPDATE: Verify another student gets 403, then owner updates details and MySQL persists them
            HttpResponse<String> priyaLogin = postJson(requesterClient, baseUrl + "/api/auth/login", Map.of(
                    "email", "priya@college.edu",
                    "password", "Student@123"
            ));
            assertEquals(200, priyaLogin.statusCode());

            HttpResponse<String> unauthorizedUpdate = putJson(requesterClient, baseUrl + "/api/books/" + createdBookId, Map.of(
                    "title", "Hacked Title",
                    "author", "Someone",
                    "subject", "Networks",
                    "category", "Computer Science",
                    "semester", 5,
                    "condition", "GOOD",
                    "price", 100,
                    "description", "Unauthorized edit attempt."
            ));
            assertEquals(403, unauthorizedUpdate.statusCode(), unauthorizedUpdate.body());

            HttpResponse<String> updateBookResp = putJson(studentClient, baseUrl + "/api/books/" + createdBookId, Map.of(
                    "title", "Computer Networks (5th Edition)",
                    "author", "Andrew S. Tanenbaum",
                    "subject", "Computer Networks",
                    "category", "Computer Science",
                    "semester", 6,
                    "condition", "GOOD",
                    "price", 275.50,
                    "exchangePreference", "Swap for Compiler Design",
                    "description", "Updated edition and price saved to MySQL.",
                    "status", "AVAILABLE"
            ));
            assertEquals(200, updateBookResp.statusCode(), updateBookResp.body());

            HttpResponse<String> verifyUpdateResp = studentClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/books/" + createdBookId)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, verifyUpdateResp.statusCode());
            Map<String, Object> updatedBookMap = (Map<String, Object>) JsonUtil.fromJson(verifyUpdateResp.body(), Map.class).get("book");
            assertEquals("Computer Networks (5th Edition)", updatedBookMap.get("title"));
            assertEquals("Andrew S. Tanenbaum", updatedBookMap.get("author"));
            assertEquals(6, ((Number) updatedBookMap.get("semester")).intValue());
            assertEquals(275.50, ((Number) updatedBookMap.get("price")).doubleValue(), 0.01);

            // 6. Exchange workflow: Priya requests the updated book, owner accepts -> book becomes EXCHANGED
            HttpResponse<String> reqResp = postJson(requesterClient, baseUrl + "/api/requests", Map.of(
                    "bookId", createdBookId,
                    "offeredBookTitle", "Signals and Systems",
                    "message", "Can we swap tomorrow?"
            ));
            assertEquals(201, reqResp.statusCode());
            long requestId = ((Number) JsonUtil.fromJson(reqResp.body(), Map.class).get("requestId")).longValue();

            HttpResponse<String> acceptResp = postJson(studentClient,
                    baseUrl + "/api/requests/" + requestId + "/accept",
                    Map.of("responseNote", "Meet at library!"));
            assertEquals(200, acceptResp.statusCode());

            HttpResponse<String> checkBookResp = studentClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/books/" + createdBookId)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            Map<String, Object> reloadedBook = (Map<String, Object>) JsonUtil.fromJson(checkBookResp.body(), Map.class).get("book");
            assertEquals("EXCHANGED", reloadedBook.get("status"));

            // 7. DELETE: Unauthorized student gets 403, then owner deletes book from MySQL -> 404 on subsequent READ
            HttpResponse<String> unauthorizedDelete = requesterClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/books/" + createdBookId)).DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(403, unauthorizedDelete.statusCode(), unauthorizedDelete.body());

            HttpResponse<String> ownerDeleteResp = studentClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/books/" + createdBookId)).DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, ownerDeleteResp.statusCode(), ownerDeleteResp.body());

            HttpResponse<String> afterDeleteResp = studentClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/books/" + createdBookId)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(404, afterDeleteResp.statusCode());

            // 8. Admin signs in, checks stats, and cleans up temporary test student
            HttpResponse<String> adminLogin = postJson(adminClient, baseUrl + "/api/auth/login", Map.of(
                    "email", "admin@college.edu",
                    "password", "Admin@123"
            ));
            assertEquals(200, adminLogin.statusCode());

            HttpResponse<String> statsResp = adminClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/admin/stats")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, statsResp.statusCode());

            // Clean up test user
            HttpResponse<String> usersResp = adminClient.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/admin/users")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            List<Map<String, Object>> usersList = (List<Map<String, Object>>) JsonUtil.fromJson(usersResp.body(), Map.class).get("users");
            for (Map<String, Object> u : usersList) {
                if (uniqueEmail.equals(u.get("email"))) {
                    long uid = ((Number) u.get("id")).longValue();
                    adminClient.send(
                            HttpRequest.newBuilder(URI.create(baseUrl + "/api/admin/users/" + uid)).DELETE().build(),
                            HttpResponse.BodyHandlers.ofString());
                }
            }
        } finally {
            app.stop();
            Files.deleteIfExists(tempConfigFile);
        }
    }

    private static HttpResponse<String> postJson(HttpClient client, String url, Object body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtil.toJson(body)))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> putJson(HttpClient client, String url, Object body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(JsonUtil.toJson(body)))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }
}
