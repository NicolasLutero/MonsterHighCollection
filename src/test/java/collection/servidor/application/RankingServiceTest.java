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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RankingServiceTest {

    @Mock
    private DaoBoneca daoBoneca;

    @Mock
    private DaoAcessorio daoAcessorio;

    @Mock
    private DaoOferta daoOferta;

    private RankingService service;

    @BeforeEach
    void setUp() {
        service = new RankingService(daoBoneca, daoAcessorio, daoOferta);
    }

    @Test
    void classificaCategoriasPorVariacaoAtualContraSeteDiasAtras() throws Exception {
        Colecao colecao = new Colecao(3, "1", "Sweet 1600", 2011);
        Boneca bonecaAlta = new Boneca(1, "Draculaura", colecao, 120, 20.0);
        Boneca bonecaQueda = new Boneca(2, "Frankie", colecao, 90, -10.0);
        when(daoBoneca.getAll()).thenReturn(List.of(bonecaQueda, bonecaAlta));
        when(daoAcessorio.getAll()).thenReturn(List.of(
                new Acessorio(5, "Bolsa", bonecaAlta, 30, 5.0)));
        when(daoOferta.getAll()).thenReturn(List.of(
                new Oferta(20, 100, 130, LocalDate.of(2026, 11, 12), -5.0),
                new Oferta(21, 200, 190, LocalDate.of(2026, 11, 13), 10.0)));
        when(daoOferta.getItensDetalhadosPorOferta()).thenReturn(Map.of(
                20, Map.of(
                        "bonecas", List.of(),
                        "acessorios", List.of(Map.of(
                                "nome", "Bolsa",
                                "boneca", Map.of("nome", "Draculaura")))),
                21, Map.of("bonecas", List.of(), "acessorios", List.of())));

        Map<String, Object> result = service.obterRankings();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> dolls = (List<Map<String, Object>>) result.get("bonecas");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> accessories =
                (List<Map<String, Object>>) result.get("acessorios");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> offers = (List<Map<String, Object>>) result.get("ofertas");

        assertEquals(List.of(1, 2), dolls.stream().map(item -> item.get("idmh")).toList());
        assertEquals("Sweet 1600", dolls.getFirst().get("linha"));
        assertEquals(100.0, dolls.getFirst().get("valor_previsto_7_dias"));
        assertEquals(List.of(5), accessories.stream().map(item -> item.get("idmh")).toList());
        assertEquals("Draculaura", accessories.getFirst().get("boneca"));
        assertEquals(List.of(21, 20), offers.stream().map(item -> item.get("idmh")).toList());
        assertEquals(135.0, offers.getLast().get("valor_previsto_7_dias"));
        assertEquals(List.of("Bolsa (Draculaura)"), offers.getLast().get("itens"));
    }
}
