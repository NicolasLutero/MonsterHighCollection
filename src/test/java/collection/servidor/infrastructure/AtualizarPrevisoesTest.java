package collection.servidor.infrastructure;

import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class AtualizarPrevisoesTest {

    @Mock private DaoOferta daoOferta;
    @Mock private DaoBoneca daoBoneca;
    @Mock private DaoAcessorio daoAcessorio;
    @Mock private EstimadorPrecoClient estimadorPrecoClient;

    @Test
    void calculaVariacaoUsandoRegistroMaisRecenteAteSeteDiasAntes() {
        Map<String, Object> atual = registro("2025-11-04", 120);
        List<Map<String, Object>> historico = List.of(
                registro("2025-10-27", 100),
                registro("2025-10-20", 80),
                atual
        );

        assertEquals(
                new BigDecimal("20.0"),
                AtualizarPrevisoes.calcularVariacao(historico, atual)
        );
    }

    @Test
    void retornaVariacaoNegativaQuandoEstimativaCai() {
        Map<String, Object> atual = registro("2025-11-04", 90);
        List<Map<String, Object>> historico = List.of(
                registro("2025-10-28", 100),
                atual
        );

        assertEquals(
                new BigDecimal("-10.0"),
                AtualizarPrevisoes.calcularVariacao(historico, atual)
        );
    }

    @Test
    void deixaVariacaoIndisponivelSemReferenciaDeSeteDias() {
        Map<String, Object> atual = registro("2025-11-04", 120);
        List<Map<String, Object>> historico = List.of(
                registro("2025-10-29", 100),
                atual
        );

        assertNull(AtualizarPrevisoes.calcularVariacao(historico, atual));
    }

    @Test
    void updatesDollsAccessoriesAndOfferTotalsFromLatestEstimatorSeries() throws Exception {
        Map<String, Object> series = Map.of(
                "B(10)", List.of(registro("2026-11-09", 100), registro("2026-11-16", 125)),
                "A(20)", List.of(registro("2026-11-16", 40)),
                "X(30)", List.of(registro("2026-11-16", 80)),
                "B(40)", List.of());
        when(daoOferta.montarBodyRequisicao()).thenReturn(Map.of("4", Map.of()));
        when(estimadorPrecoClient.analisar(Map.of("4", Map.of())))
                .thenReturn(Map.of("series_temporais", series));

        new AtualizarPrevisoes(daoOferta, daoBoneca, daoAcessorio, estimadorPrecoClient).atualizar();

        verify(daoBoneca).atualizarValoresEstimados(
                Map.of(10, 125.0f), Map.of(10, new BigDecimal("25.0")));
        verify(daoAcessorio).atualizarValoresEstimados(
                eq(Map.of(20, 40.0f)),
                argThat(variations -> variations.containsKey(20) && variations.get(20) == null));
        verify(daoOferta).atualizarValoresPrevistosPelosItens();
    }

    @Test
    void rejectsMissingSeriesAndMalformedEstimatorValues() throws Exception {
        when(daoOferta.montarBodyRequisicao()).thenReturn(Map.of());
        when(estimadorPrecoClient.analisar(Map.of())).thenReturn(Map.of());
        AtualizarPrevisoes updater =
                new AtualizarPrevisoes(daoOferta, daoBoneca, daoAcessorio, estimadorPrecoClient);

        assertThrows(IllegalStateException.class, updater::atualizar);

        when(estimadorPrecoClient.analisar(Map.of()))
                .thenReturn(Map.of("series_temporais", Map.of(
                        "B(1)", List.of(Map.of("data", "2026-11-16", "valores", List.of(1))))));
        assertThrows(IllegalArgumentException.class, updater::atualizar);
    }

    @Test
    void rejectsMalformedIdentifiersAndPreservesDatabaseCause() throws Exception {
        when(daoOferta.montarBodyRequisicao()).thenReturn(Map.of());
        when(estimadorPrecoClient.analisar(Map.of())).thenReturn(Map.of(
                "series_temporais", Map.of(
                        "B(bad)", List.of(registro("2026-11-16", 2)))));
        AtualizarPrevisoes updater =
                new AtualizarPrevisoes(daoOferta, daoBoneca, daoAcessorio, estimadorPrecoClient);
        assertThrows(NumberFormatException.class, updater::atualizar);

        java.sql.SQLException failure = new java.sql.SQLException("database failure");
        when(daoOferta.montarBodyRequisicao()).thenThrow(failure);
        IllegalStateException error = assertThrows(IllegalStateException.class, updater::atualizar);
        assertEquals(failure, error.getCause());
    }

    private static Map<String, Object> registro(String data, double valor) {
        return Map.of("data", data, "valores", List.of(0, valor));
    }
}
