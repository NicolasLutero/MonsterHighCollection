package collection.servidor.presentation.crud;

import collection.servidor.application.crud.OfertaCrudService;
import collection.servidor.application.crud.OfertaImpactoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfertaCrudControllerTest {

    @Mock
    private OfertaCrudService service;

    @Mock
    private OfertaImpactoService impactoService;

    private OfertaCrudController controller;

    @BeforeEach
    void setUp() {
        controller = new OfertaCrudController(service, impactoService);
    }

    @Test
    void mapsPageAndLists() throws Exception {
        List<Map<String, Object>> ofertas = List.of(Map.of("idmh", 1));
        List<Map<String, Object>> bonecas = List.of(Map.of("idmh", 2));
        List<Map<String, Object>> acessorios = List.of(Map.of("idmh", 3));
        when(service.listarOfertas()).thenReturn(ofertas);
        when(service.listarBonecas()).thenReturn(bonecas);
        when(service.listarAcessorios()).thenReturn(acessorios);

        assertEquals("crud/oferta", controller.paginaOferta());
        assertEquals(ofertas, controller.listarOfertas());
        assertEquals(bonecas, controller.listarBonecas());
        assertEquals(acessorios, controller.listarAcessorios());
    }

    @Test
    void estimarMapsSuccessValidationAndDatabaseErrors() throws Exception {
        BigDecimal estimate = new BigDecimal("125.50");
        when(service.estimar(null)).thenReturn(estimate)
                .thenThrow(new IllegalArgumentException("itens inválidos"))
                .thenThrow(new SQLException());

        ResponseEntity<Map<String, Object>> success = controller.estimar(null);
        assertEquals(HttpStatus.OK, success.getStatusCode());
        assertEquals(Map.of("sucesso", true, "valor_previsto", estimate), success.getBody());

        ResponseEntity<Map<String, Object>> invalid = controller.estimar(null);
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());
        assertEquals(Map.of("sucesso", false, "erro", "itens inválidos"), invalid.getBody());

        ResponseEntity<Map<String, Object>> databaseError = controller.estimar(null);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, databaseError.getStatusCode());
        assertEquals(Map.of("sucesso", false,
                "erro", "Erro ao calcular a estimativa com os valores dos itens."),
                databaseError.getBody());
    }

    @Test
    void analisarImpactoMapsSuccessValidationServiceStateAndDatabaseErrors() throws Exception {
        Map<String, Object> impact = Map.of("impacto", 10);
        when(impactoService.analisar(null)).thenReturn(impact)
                .thenThrow(new IllegalArgumentException("formulário inválido"))
                .thenThrow(new IllegalStateException("estimativa indisponível"))
                .thenThrow(new SQLException());

        ResponseEntity<Map<String, Object>> success = controller.analisarImpacto(null);
        assertEquals(HttpStatus.OK, success.getStatusCode());
        assertEquals(impact, success.getBody());

        ResponseEntity<Map<String, Object>> invalid = controller.analisarImpacto(null);
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());
        assertEquals(Map.of("erro", "formulário inválido"), invalid.getBody());

        ResponseEntity<Map<String, Object>> serviceError = controller.analisarImpacto(null);
        assertEquals(HttpStatus.BAD_GATEWAY, serviceError.getStatusCode());
        assertEquals(Map.of("erro", "estimativa indisponível"), serviceError.getBody());

        ResponseEntity<Map<String, Object>> databaseError = controller.analisarImpacto(null);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, databaseError.getStatusCode());
        assertEquals(Map.of("erro",
                "Erro ao consultar as ofertas e itens para a análise de impacto."),
                databaseError.getBody());
    }

    @Test
    void salvarMapsSuccessValidationAndDatabaseErrors() throws Exception {
        Map<String, Object> oferta = Map.of("idmh", 1);
        when(service.salvar(null)).thenReturn(oferta)
                .thenThrow(new IllegalArgumentException("oferta inválida"))
                .thenThrow(new SQLException());

        ResponseEntity<Map<String, Object>> success = controller.salvar(null);
        assertEquals(HttpStatus.OK, success.getStatusCode());
        assertEquals(Map.of("sucesso", true, "oferta", oferta), success.getBody());

        ResponseEntity<Map<String, Object>> invalid = controller.salvar(null);
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());
        assertEquals(Map.of("sucesso", false, "erro", "oferta inválida"), invalid.getBody());

        ResponseEntity<Map<String, Object>> databaseError = controller.salvar(null);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, databaseError.getStatusCode());
        assertEquals(Map.of("sucesso", false,
                "erro", "Erro ao salvar a oferta no banco de dados."), databaseError.getBody());
    }

    @Test
    void excluirMapsSuccessAndDatabaseError() throws Exception {
        ResponseEntity<Map<String, Object>> success = controller.excluir(9);
        assertEquals(HttpStatus.OK, success.getStatusCode());
        assertEquals(Map.of("sucesso", true, "idmh", 9), success.getBody());

        doThrow(new SQLException()).when(service).excluir(9);
        ResponseEntity<Map<String, Object>> databaseError = controller.excluir(9);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, databaseError.getStatusCode());
        assertEquals(Map.of("sucesso", false, "erro", "Erro ao excluir a oferta."),
                databaseError.getBody());
    }
}
