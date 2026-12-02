package collection.servidor.presentation.mobile;

import collection.servidor.application.ConsultaService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiCatalogoMobileControllerTest {

    @Test
    void listsAllDollsUsingTheCatalogService() {
        ConsultaService service = mock(ConsultaService.class);
        ApiCatalogoMobileController controller = new ApiCatalogoMobileController(service);
        List<Map<String, Object>> dolls = List.of(Map.of(
                "idmh", 1,
                "nome", "Draculaura",
                "colecao", "Sweet 1600",
                "personagens", List.of("Draculaura"),
                "valor_estimado", 125.0,
                "variacao_7_dias", 2.5));
        when(service.listarBonecasColecoesPersonagens(null, null)).thenReturn(dolls);

        assertEquals(dolls, controller.listarBonecas());
        verify(service).listarBonecasColecoesPersonagens(null, null);
    }

    @Test
    void reportsHealthWithoutQueryingTheCatalog() {
        ApiCatalogoMobileController controller = new ApiCatalogoMobileController(mock(ConsultaService.class));

        assertEquals(Map.of("status", "UP"), controller.health());
    }

    @Test
    void listsAccessoriesForTheRequestedDoll() {
        ConsultaService service = mock(ConsultaService.class);
        ApiCatalogoMobileController controller = new ApiCatalogoMobileController(service);
        List<Map<String, Object>> accessories = List.of(Map.of("idmh", 2, "nome", "Bolsa"));
        when(service.listarAcessoriosBoneca(1)).thenReturn(accessories);

        assertEquals(accessories, controller.listarAcessorios(1));
        verify(service).listarAcessoriosBoneca(1);
    }
}
