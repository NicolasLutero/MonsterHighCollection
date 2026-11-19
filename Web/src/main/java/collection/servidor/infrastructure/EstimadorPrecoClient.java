package collection.servidor.infrastructure;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@Component
public class EstimadorPrecoClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final URI analisarUri;
    private final URI analisarTemporariamenteUri;

    @Autowired
    public EstimadorPrecoClient(
            @Value("${estimador.analisar-url:http://localhost:5001/analisar}") String analisarUrl,
            @Value("${estimador.impacto-url:http://localhost:5001/analisar_temporario}")
            String analisarTemporariamenteUrl) {
        this(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build(), new ObjectMapper(), analisarUrl, analisarTemporariamenteUrl);
    }

    EstimadorPrecoClient(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            String analisarUrl,
            String analisarTemporariamenteUrl) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.analisarUri = URI.create(analisarUrl);
        this.analisarTemporariamenteUri = URI.create(analisarTemporariamenteUrl);
    }

    public Map<String, Object> analisar(Map<String, Object> ofertas) {
        return enviar(ofertas, analisarUri, "/analisar");
    }

    public Map<String, Object> analisarTemporariamente(Map<String, Object> ofertas) {
        return enviar(ofertas, analisarTemporariamenteUri, "/analisar_temporario");
    }

    private Map<String, Object> enviar(Map<String, Object> ofertas, URI uri, String rota) {
        try {
            String body = objectMapper.writeValueAsString(ofertas);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "O estimador respondeu HTTP " + response.statusCode() + " em " + rota + ".");
            }

            Map<String, Object> result = objectMapper.readValue(
                    response.body(), new TypeReference<>() {});
            if (!(result.get("series_temporais") instanceof Map<?, ?>)) {
                throw new IllegalStateException(
                        "A resposta do estimador não contém series_temporais.");
            }
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao processar a resposta do estimador.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Requisição ao estimador interrompida.", e);
        }
    }
}
