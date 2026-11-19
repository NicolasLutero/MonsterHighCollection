package collection.servidor.presentation.crud;

import collection.servidor.application.crud.ColecaoCrudService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ColecaoCrudControllerTest {

    @Mock
    private ColecaoCrudService service;

    private ColecaoCrudController controller;

    @BeforeEach
    void setUp() {
        controller = new ColecaoCrudController(service);
    }

    @Test
    void mapsPageAndList() throws Exception {
        List<Map<String, Object>> colecoes = List.of(Map.of("idmh", 1));
        when(service.listarColecoes()).thenReturn(colecoes);

        assertEquals("crud/colecao", controller.paginaColecao());
        assertEquals(colecoes, controller.listarColecoes());
    }

    @Test
    void salvarMapsSuccessValidationAndDatabaseErrors() throws Exception {
        Map<String, Object> colecao = Map.of("idmh", 1);
        when(service.salvar(null)).thenReturn(colecao)
                .thenThrow(new IllegalArgumentException("inválida"))
                .thenThrow(new SQLException());
        ResponseEntity<Map<String, Object>> success = controller.salvar(null);
        assertEquals(HttpStatus.OK, success.getStatusCode());
        assertEquals(Map.of("sucesso", true, "colecao", colecao), success.getBody());

        ResponseEntity<Map<String, Object>> invalid = controller.salvar(null);
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());
        assertEquals(Map.of("sucesso", false, "erro", "inválida"), invalid.getBody());

        ResponseEntity<Map<String, Object>> databaseError = controller.salvar(null);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, databaseError.getStatusCode());
        assertEquals(Map.of("sucesso", false,
                "erro", "Erro ao salvar a coleção no banco de dados."), databaseError.getBody());
    }

    @Test
    void excluirMapsSuccessAndDatabaseError() throws Exception {
        ResponseEntity<Map<String, Object>> success = controller.excluir(9);
        assertEquals(HttpStatus.OK, success.getStatusCode());
        assertEquals(Map.of("sucesso", true, "idmh", 9), success.getBody());

        doThrow(new SQLException()).when(service).excluir(9);
        ResponseEntity<Map<String, Object>> databaseError = controller.excluir(9);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, databaseError.getStatusCode());
        assertEquals(Map.of("sucesso", false, "erro", "Erro ao excluir a coleção."),
                databaseError.getBody());
    }
}
