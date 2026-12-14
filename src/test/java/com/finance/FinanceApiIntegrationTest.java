package com.finance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import com.finance.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FinanceApiIntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private TransactionRepository repository;

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> post(String body) throws Exception {
        return client.send(HttpRequest.newBuilder(
                URI.create("http://127.0.0.1:" + port + "/api/transactions"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void createsAndReadsTransactionUsingRealDatabase() throws Exception {
        repository.deleteAll();
        var response = post("""
                {"description":"Integration grocery test","amount":25.50,
                 "date":"2026-12-14","category":"Groceries","type":"EXPENSE"}
                """);
        assertEquals(201, response.statusCode());
        var records = repository.findAll();
        assertEquals(1, records.size());
        var id = records.get(0).getId();
        var get = client.send(HttpRequest.newBuilder(
                URI.create("http://127.0.0.1:" + port + "/api/transactions/" + id))
                .timeout(Duration.ofSeconds(10)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, get.statusCode());
        assertTrue(get.body().contains("Integration grocery test"));
    }

    @Test
    void rejectsNegativeAmount() throws Exception {
        var response = post("""
                {"description":"Invalid expense","amount":-10,
                 "date":"2026-12-14","category":"Groceries","type":"EXPENSE"}
                """);
        assertEquals(400, response.statusCode());
    }
}
