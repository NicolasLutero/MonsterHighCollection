package collection.servidor.application.crud;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import collection.servidor.infrastructure.EstimadorPrecoClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfertaImpactoServiceTest {

    @Mock
    private DaoOferta daoOferta;

    @Mock
    private DaoBoneca daoBoneca;

    @Mock
    private DaoAcessorio daoAcessorio;

    @Mock
    private EstimadorPrecoClient estimadorPrecoClient;

    private OfertaImpactoService service;

    @BeforeEach
    void setUp() {
        service = new OfertaImpactoService(
                daoOferta, daoBoneca, daoAcessorio, estimadorPrecoClient);
    }

    @Test
    void enviaTodasAsOfertasIncluindoOfertaTemporariaEComparaImpactosSemPersistir()
            throws Exception {
        when(daoBoneca.getAll()).thenReturn(List.of(new Boneca(7, "Draculaura", null, 100)));
        when(daoAcessorio.getAll()).thenReturn(List.of(new Acessorio(4, "Bolsa", null, 20)));
        Map<String, Object> ofertaExistenteNoPayload = Map.of(
                "data", "2026-11-10",
                "valor", 80.0,
                "itens", List.of("B(7)"),
                "conservacoes", List.of(0.8));
        when(daoOferta.montarBodyRequisicao()).thenReturn(
                new HashMap<>(Map.of("1", ofertaExistenteNoPayload)));
        when(daoOferta.getAllDetalhado()).thenReturn(List.of(
                Map.of(
                        "idmh", 1,
                        "data", "2026-11-10",
                        "valor_previsto", new BigDecimal("80.00"),
                        "bonecas", List.of(Map.of("idmh", 7, "conservacao", 0.8)),
                        "acessorios", List.of())));
        when(estimadorPrecoClient.analisarTemporariamente(anyMap())).thenReturn(resposta(
                Map.of("B(7)", 98.0, "A(4)", 20.5)));

        OfertaCrudService.OfertaCrudForm form = new OfertaCrudService.OfertaCrudForm(
                null,
                110.0,
                LocalDate.of(2026, 11, 15),
                List.of(new OfertaCrudService.ItemOfertaForm(7, 1.0)),
                List.of(new OfertaCrudService.ItemOfertaForm(4, 0.5)));

        Map<String, Object> resultado = service.analisar(form);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> bonecas = (List<Map<String, Object>>) resultado.get("bonecas");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> acessorios =
                (List<Map<String, Object>>) resultado.get("acessorios");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> ofertas = (List<Map<String, Object>>) resultado.get("ofertas");

        assertEquals(1, bonecas.size());
        assertEquals(new BigDecimal("-2.0000"), bonecas.getFirst().get("variacao_percentual"));
        assertEquals(1, acessorios.size());
        assertEquals(new BigDecimal("2.5000"), acessorios.getFirst().get("variacao_percentual"));
        assertEquals(2, ofertas.size());
        assertEquals(false, resultado.get("persistido"));
        assertEquals(true, ofertas.stream()
                .anyMatch(oferta -> "Nova oferta (não salva)".equals(oferta.get("nome"))));
        Map<String, Object> novaOferta = ofertas.stream()
                .filter(oferta -> "Nova oferta (não salva)".equals(oferta.get("nome")))
                .findFirst()
                .orElseThrow();
        assertEquals("2026-11-15", novaOferta.get("data"));
        @SuppressWarnings("unchecked")
        Map<String, Object> itemMaisCaro =
                (Map<String, Object>) novaOferta.get("item_mais_caro");
        assertEquals("Draculaura", itemMaisCaro.get("nome"));
        assertEquals(new BigDecimal("98.00"), itemMaisCaro.get("valor_estimado"));

        ArgumentCaptor<Map<String, Object>> payloadCaptor = ArgumentCaptor.forClass(Map.class);
        verify(estimadorPrecoClient).analisarTemporariamente(payloadCaptor.capture());
        Map<String, Object> payload = payloadCaptor.getValue();
        assertEquals(2, payload.size());
        assertEquals(ofertaExistenteNoPayload, payload.get("1"));
        @SuppressWarnings("unchecked")
        Map<String, Object> temporaria =
                (Map<String, Object>) payload.get("__oferta_em_analise__");
        assertEquals(List.of("B(7)", "A(4)"), temporaria.get("itens"));
        assertEquals(List.of(1.0, 0.5), temporaria.get("conservacoes"));
        verifyNoMoreInteractions(daoOferta, daoBoneca, daoAcessorio);
    }

    @Test
    void omiteAlteracoesAbaixoDeUmPorcento() throws Exception {
        when(daoBoneca.getAll()).thenReturn(List.of(new Boneca(7, "Draculaura", null, 100)));
        when(daoAcessorio.getAll()).thenReturn(List.of());
        when(daoOferta.montarBodyRequisicao()).thenReturn(new HashMap<>());
        when(daoOferta.getAllDetalhado()).thenReturn(List.of());
        when(estimadorPrecoClient.analisarTemporariamente(anyMap()))
                .thenReturn(resposta(Map.of("B(7)", 100.99)));

        Map<String, Object> resultado = service.analisar(new OfertaCrudService.OfertaCrudForm(
                null,
                10.0,
                LocalDate.of(2026, 11, 15),
                List.of(new OfertaCrudService.ItemOfertaForm(7, 1.0)),
                List.of()));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> bonecas = (List<Map<String, Object>>) resultado.get("bonecas");
        assertEquals(0, bonecas.size());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> ofertas = (List<Map<String, Object>>) resultado.get("ofertas");
        assertEquals(0, ofertas.size());
    }

    private Map<String, Object> resposta(Map<String, Double> valores) {
        Map<String, Object> series = new HashMap<>();
        valores.forEach((item, valor) -> series.put(item, List.of(
                Map.of("data", "2026-11-15", "valores", List.of(valor, valor, valor)))));
        return Map.of("series_temporais", series);
    }
}
