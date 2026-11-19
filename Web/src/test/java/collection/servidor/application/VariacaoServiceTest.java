package collection.servidor.application;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Colecao;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VariacaoServiceTest {

    @Mock private DaoBoneca daoBoneca;
    @Mock private DaoAcessorio daoAcessorio;
    @Mock private DaoOferta daoOferta;

    private VariacaoService service;

    @BeforeEach
    void setUp() {
        service = new VariacaoService(daoBoneca, daoAcessorio, daoOferta);
    }

    @Test
    void returnsOrderedPositiveAndNegativeVariationsForAllItemTypes() throws Exception {
        Colecao line = new Colecao(2, "1", "Sweet 1600", 2011);
        Boneca doll = new Boneca(1, "Draculaura", line, 100, 12.0);
        when(daoBoneca.getAll()).thenReturn(List.of(
                new Boneca(2, "Frankie", line, 80, -5.0), doll,
                new Boneca(3, "Cleo", line, 70, 0.0),
                new Boneca(4, "Ghoulia", line, 50, null)));
        when(daoAcessorio.getAll()).thenReturn(List.of(
                new Acessorio(5, "Bolsa", doll, 20, 3.0),
                new Acessorio(6, "Sapato", doll, 10, -2.0)));
        when(daoOferta.getAll()).thenReturn(List.of(
                new Oferta(8, 100, 110, LocalDate.of(2026, 11, 1), 8.0),
                new Oferta(9, 120, 115, LocalDate.of(2026, 11, 2), -4.0)));
        when(daoOferta.getItensDetalhadosPorOferta()).thenReturn(Map.of(
                8, Map.of("bonecas", List.of(1), "acessorios", List.of(5))));

        Map<String, Object> result = service.maioresVariacoes(5, 5, 5);

        assertEquals(1, ids(result, "bonecasPositivas").getFirst());
        assertEquals(2, ids(result, "bonecasNegativas").getFirst());
        assertEquals(5, ids(result, "acessoriosPositivos").getFirst());
        assertEquals(6, ids(result, "acessoriosNegativos").getFirst());
        assertEquals(8, ids(result, "ofertasPositivas").getFirst());
        assertEquals(9, ids(result, "ofertasNegativas").getFirst());

        @SuppressWarnings("unchecked")
        Map<String, Object> mappedDoll =
                ((List<Map<String, Object>>) result.get("bonecasPositivas")).getFirst();
        @SuppressWarnings("unchecked")
        Map<String, Object> mappedAccessory =
                ((List<Map<String, Object>>) result.get("acessoriosPositivos")).getFirst();
        @SuppressWarnings("unchecked")
        Map<String, Object> mappedOffer =
                ((List<Map<String, Object>>) result.get("ofertasPositivas")).getFirst();
        assertEquals(Map.of("idmh", 2, "nome", "Sweet 1600", "geracao", "1", "ano", 2011),
                mappedDoll.get("linha"));
        assertEquals(1, ((Map<?, ?>) mappedAccessory.get("boneca")).get("idmh"));
        assertEquals(List.of(1), mappedOffer.get("bonecas"));
    }

    @Test
    void respectsRequestedLimitsAndReturnsEmptyListsForZero() throws Exception {
        when(daoBoneca.getAll()).thenReturn(List.of(new Boneca(1, "Draculaura", null, 100, 3.0)));
        when(daoAcessorio.getAll()).thenReturn(List.of());
        when(daoOferta.getAll()).thenReturn(List.of());
        when(daoOferta.getItensDetalhadosPorOferta()).thenReturn(Map.of());

        Map<String, Object> empty = service.maioresVariacoes(0, 0, 0);
        assertEquals(List.of(), empty.get("bonecasPositivas"));
        assertEquals(List.of(), empty.get("bonecasNegativas"));
        Map<String, Object> withDoll = service.maioresVariacoes(1, 0, 0);
        assertEquals(1, ids(withDoll, "bonecasPositivas").size());
        @SuppressWarnings("unchecked")
        Map<String, Object> doll =
                ((List<Map<String, Object>>) withDoll.get("bonecasPositivas")).getFirst();
        assertEquals(null, doll.get("linha"));
    }

    @Test
    void rejectsNegativeLimitsAndWrapsPersistenceErrors() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> service.maioresVariacoes(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.maioresVariacoes(0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> service.maioresVariacoes(0, 0, -1));

        when(daoBoneca.getAll()).thenThrow(new SQLException("database unavailable"));
        assertThrows(IllegalStateException.class, () -> service.maioresVariacoes(1, 1, 1));
    }

    private static List<Integer> ids(Map<String, Object> result, String key) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) result.get(key);
        return items.stream().map(item -> (Integer) item.get("idmh")).toList();
    }
}
