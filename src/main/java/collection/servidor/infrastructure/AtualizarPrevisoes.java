package collection.servidor.infrastructure;

import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AtualizarPrevisoes {

    private final DaoOferta daoOferta;
    private final DaoBoneca daoBoneca;
    private final DaoAcessorio daoAcessorio;
    private final EstimadorPrecoClient estimadorPrecoClient;

    public AtualizarPrevisoes(
            DaoOferta daoOferta,
            DaoBoneca daoBoneca,
            DaoAcessorio daoAcessorio,
            EstimadorPrecoClient estimadorPrecoClient) {
        this.daoOferta = daoOferta;
        this.daoBoneca = daoBoneca;
        this.daoAcessorio = daoAcessorio;
        this.estimadorPrecoClient = estimadorPrecoClient;
    }

    public void atualizar() {
        try {
            Map<String, Object> resultado =
                    estimadorPrecoClient.analisar(daoOferta.montarBodyRequisicao());
            Object seriesObjeto = resultado.get("series_temporais");
            if (!(seriesObjeto instanceof Map<?, ?> series)) {
                throw new IllegalStateException(
                        "A resposta do estimador não contém series_temporais.");
            }

            Map<Integer, Float> valoresBonecas = new HashMap<>();
            Map<Integer, Float> valoresAcessorios = new HashMap<>();
            Map<Integer, BigDecimal> variacoesBonecas = new HashMap<>();
            Map<Integer, BigDecimal> variacoesAcessorios = new HashMap<>();

            for (Map.Entry<?, ?> entrada : series.entrySet()) {
                if (!(entrada.getKey() instanceof String identificador)
                        || !(entrada.getValue() instanceof List<?> historico)) {
                    throw new IllegalArgumentException(
                            "A série do estimador possui um identificador ou histórico inválido.");
                }

                Map<String, Object> registroAtual = historico.stream()
                        .filter(Map.class::isInstance)
                        .map(registro -> (Map<String, Object>) registro)
                        .max(java.util.Comparator.comparing(
                                registro -> LocalDate.parse((String) registro.get("data"))))
                        .orElse(null);
                if (registroAtual == null) {
                    continue;
                }

                BigDecimal valorAtual = valorEstimado(registroAtual);
                BigDecimal variacao = calcularVariacao(
                        historico.stream()
                                .filter(Map.class::isInstance)
                                .map(registro -> (Map<String, Object>) registro)
                                .toList(),
                        registroAtual);

                if (identificador.startsWith("B(")) {
                    int idmh = idDoIdentificador(identificador);
                    valoresBonecas.put(idmh, valorAtual.floatValue());
                    variacoesBonecas.put(idmh, variacao);
                } else if (identificador.startsWith("A(")) {
                    int idmh = idDoIdentificador(identificador);
                    valoresAcessorios.put(idmh, valorAtual.floatValue());
                    variacoesAcessorios.put(idmh, variacao);
                }
            }

            daoBoneca.atualizarValoresEstimados(valoresBonecas, variacoesBonecas);
            daoAcessorio.atualizarValoresEstimados(valoresAcessorios, variacoesAcessorios);
            daoOferta.atualizarValoresPrevistosPelosItens();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao consultar ou atualizar os valores estimados no banco.", e);
        }
    }

    private int idDoIdentificador(String identificador) {
        if (!identificador.endsWith(")")) {
            throw new IllegalArgumentException("Identificador de item inválido: " + identificador);
        }
        return Integer.parseInt(identificador.substring(2, identificador.length() - 1));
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
                        registro -> LocalDate.parse((String) registro.get("data"))))
                .map(AtualizarPrevisoes::valorEstimado)
                .orElse(null);
        return valorAnterior == null ? null : valorEstimado(registroAtual).subtract(valorAnterior);
    }
}
