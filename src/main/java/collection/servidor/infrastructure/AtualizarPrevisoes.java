package collection.servidor.infrastructure;

import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.time.LocalDate;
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
            Map<Integer, BigDecimal> variacoesBonecas = new java.util.HashMap<>();
            Map<Integer, BigDecimal> variacoesAcessorios = new java.util.HashMap<>();

            for (Map.Entry<String, Object> entrada : series.entrySet()) {

                String identificador = entrada.getKey();

                List<Map<String, Object>> historico =
                        (List<Map<String, Object>>) entrada.getValue();

                Map<String, Object> registroAtual = historico.stream()
                        .max(java.util.Comparator.comparing(
                                registro -> LocalDate.parse((String) registro.get("data"))
                        ))
                        .orElse(null);

                if (registroAtual == null) {
                    continue;
                }

                BigDecimal valorAtual = valorEstimado(registroAtual);
                BigDecimal variacao = calcularVariacao(historico, registroAtual);

                if (identificador.startsWith("B(")) {
                    int idmh = Integer.parseInt(
                            identificador.substring(2, identificador.length() - 1)
                    );
                    valoresBonecas.put(idmh, valorAtual.floatValue());
                    variacoesBonecas.put(idmh, variacao);

                } else if (identificador.startsWith("A(")) {
                    int idmh = Integer.parseInt(
                            identificador.substring(2, identificador.length() - 1)
                    );
                    valoresAcessorios.put(idmh, valorAtual.floatValue());
                    variacoesAcessorios.put(idmh, variacao);
                }
            }

            daoBoneca.atualizarValoresEstimados(valoresBonecas, variacoesBonecas);
            daoAcessorio.atualizarValoresEstimados(valoresAcessorios, variacoesAcessorios);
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

    @SuppressWarnings("unchecked")
    private static BigDecimal valorEstimado(Map<String, Object> registro) {
        List<Number> valores = (List<Number>) registro.get("valores");
        if (valores == null || valores.size() < 2 || valores.get(1) == null) {
            throw new IllegalArgumentException("Registro do estimador sem valor previsto válido.");
        }
        return BigDecimal.valueOf(valores.get(1).doubleValue());
    }

    static BigDecimal calcularVariacao(
            List<Map<String, Object>> historico,
            Map<String, Object> registroAtual) {
        LocalDate dataAtual = LocalDate.parse((String) registroAtual.get("data"));
        BigDecimal valorAnterior = historico.stream()
                .filter(registro -> !LocalDate.parse((String) registro.get("data"))
                        .isAfter(dataAtual.minusDays(7)))
                .max(java.util.Comparator.comparing(
                        registro -> LocalDate.parse((String) registro.get("data"))
                ))
                .map(AtualizarPrevisoes::valorEstimado)
                .orElse(null);
        return valorAnterior == null ? null : valorEstimado(registroAtual).subtract(valorAnterior);
    }
}
