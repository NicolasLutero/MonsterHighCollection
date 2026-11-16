package collection.servidor.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstimadorPrecoClientTest {

    private HttpServer server;
    private String baseUrl;
    private final AtomicReference<Integer> responseStatus = new AtomicReference<>(200);
    private final AtomicReference<String> responseBody =
            new AtomicReference<>("{\"series_temporais\":{}}");
    private final AtomicReference<String> requestPath = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();
    private EstimadorPrecoClient client;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            requestPath.set(exchange.getRequestURI().getPath());
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = responseBody.get().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(responseStatus.get(), body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        baseUrl = "http://localhost:" + server.getAddress().getPort();
        client = new EstimadorPrecoClient(
                HttpClient.newHttpClient(),
                new ObjectMapper(),
                baseUrl + "/analisar",
                baseUrl + "/analisar_temporario");
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void sendsPersistentAnalysisAsJsonAndParsesItsResponse() {
        Map<String, Object> input = Map.of("ofertas", Map.of("1", 10));

        assertEquals(Map.of("series_temporais", Map.of()), client.analisar(input));
        assertEquals("/analisar", requestPath.get());
        assertEquals("{\"ofertas\":{\"1\":10}}", requestBody.get());
    }

    @Test
    void sendsTemporaryAnalysisToItsConfiguredRoute() {
        assertEquals(Map.of("series_temporais", Map.of()),
                client.analisarTemporariamente(Map.of("ofertas", Map.of())));
        assertEquals("/analisar_temporario", requestPath.get());
    }

    @Test
    void rejectsNonSuccessfulStatusAndMissingSeries() {
        responseStatus.set(502);
        IllegalStateException httpError = assertThrows(IllegalStateException.class,
                () -> client.analisar(Map.of()));
        assertEquals("O estimador respondeu HTTP 502 em /analisar.", httpError.getMessage());

        responseStatus.set(200);
        responseBody.set("{\"erro\":\"indisponivel\"}");
        IllegalStateException invalidResponse = assertThrows(IllegalStateException.class,
                () -> client.analisarTemporariamente(Map.of()));
        assertEquals("A resposta do estimador não contém series_temporais.",
                invalidResponse.getMessage());
    }

    @Test
    void reportsMalformedJsonAsResponseProcessingError() {
        responseBody.set("not-json");

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> client.analisar(Map.of()));

        assertEquals("Erro ao processar a resposta do estimador.", error.getMessage());
    }
}
