package collection.servidor.presentation;

import collection.servidor.application.ConsultaService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConsultaControllerTest {

    @Test
    void delegatesAllRoutesToConsultaService() {
        ConsultaService service = mock(ConsultaService.class);
        ConsultaController controller = new ConsultaController(service);
        ConsultaController.DadosConsulta request = new ConsultaController.DadosConsulta(
                List.of(2020), List.of("Filme"), List.of("Linha"), List.of("Draculaura"));
        when(service.listarAnos()).thenReturn(List.of(2020));
        when(service.listarObrasColecaoAno(request.anos())).thenReturn(List.of("Filme"));
        when(service.listarColecoesObras(request.obras())).thenReturn(List.of("Linha"));
        when(service.listarPersonagensColecoes(request.colecoes())).thenReturn(List.of("Draculaura"));
        when(service.listarBonecasColecoesPersonagens(request.colecoes(), request.personagens()))
                .thenReturn(List.of(Map.of("idmh", 1)));
        when(service.listarAcessoriosBoneca("Draculaura")).thenReturn(List.of(Map.of("idmh", 2)));

        assertEquals("consulta", controller.index());
        assertEquals(List.of(2020), controller.listarAnos());
        assertEquals(List.of("Filme"), controller.listarObras(request));
        assertEquals(List.of("Linha"), controller.listarColecoes(request));
        assertEquals(List.of("Draculaura"), controller.listarPersonagens(request));
        assertEquals(List.of(Map.of("idmh", 1)), controller.listarBonecas(request));
        assertEquals(List.of(Map.of("idmh", 2)), controller.listarAcessorios("Draculaura"));
        verify(service).listarBonecasColecoesPersonagens(request.colecoes(), request.personagens());
    }
}
