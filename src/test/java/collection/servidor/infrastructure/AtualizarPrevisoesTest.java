package collection.servidor.infrastructure;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AtualizarPrevisoesTest {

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

    private static Map<String, Object> registro(String data, double valor) {
        return Map.of("data", data, "valores", List.of(0, valor));
    }
}
