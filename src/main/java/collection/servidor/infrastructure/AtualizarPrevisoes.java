package collection.servidor.infrastructure;

import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AtualizarPrevisoes {
    public static void ajustaValoresPrevistos(DaoOferta daoOferta, DaoBoneca daoBoneca, DaoAcessorio daoAcessorio) {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            Map<String, Object> ofertas =
                    daoOferta.montarBodyRequisicao();

            String body = objectMapper.writeValueAsString(ofertas);

            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:5001/analisar"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpClient cliente = HttpClient.newHttpClient();

            HttpResponse<String> resposta = cliente.send(
                    requisicao,
                    HttpResponse.BodyHandlers.ofString()
            );


            if (resposta.statusCode() < 200 || resposta.statusCode() >= 300) {
                return;
            }

            Map<String, Object> resultado = objectMapper.readValue(
                    resposta.body(),
                    new com.fasterxml.jackson.core.type.TypeReference<
                            Map<String, Object>>() {}
            );

            Map<String, Object> series =
                    (Map<String, Object>) resultado.get("series_temporais");

            Map<Integer, Float> valoresBonecas = new java.util.HashMap<>();
            Map<Integer, Float> valoresAcessorios = new java.util.HashMap<>();

            for (Map.Entry<String, Object> entrada : series.entrySet()) {

                String identificador = entrada.getKey();

                List<Map<String, Object>> historico =
                        (List<Map<String, Object>>) entrada.getValue();

                Map<String, Object> registroAtual = historico.stream()
                        .max(java.util.Comparator.comparing(
                                registro -> (String) registro.get("data")
                        ))
                        .orElse(null);

                if (registroAtual == null) {
                    continue;
                }

                List<Number> valores =
                        (List<Number>) registroAtual.get("valores");

                float valorEstimado = valores.get(1).floatValue();

                if (identificador.startsWith("B(")) {
                    int idmh = Integer.parseInt(
                            identificador.substring(2, identificador.length() - 1)
                    );
                    valoresBonecas.put(idmh, valorEstimado);

                } else if (identificador.startsWith("A(")) {
                    int idmh = Integer.parseInt(
                            identificador.substring(2, identificador.length() - 1)
                    );
                    valoresAcessorios.put(idmh, valorEstimado);
                }
            }

            daoBoneca.atualizarValoresEstimados(valoresBonecas);
            daoAcessorio.atualizarValoresEstimados(valoresAcessorios);
            daoOferta.atualizarValoresPrevistosPelosItens();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao atualizar os valores estimados no banco.", e
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Erro ao processar a comunicação com o estimador.", e
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "Requisição ao estimador interrompida.", e
            );
        }
    }
}
