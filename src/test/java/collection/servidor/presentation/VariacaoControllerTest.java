package collection.servidor.presentation;

import collection.servidor.application.VariacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VariacaoControllerTest {

    @Test
    void delegatesValidCountsAndRejectsEachNegativeCount() {
        VariacaoService service = mock(VariacaoService.class);
        VariacaoController controller = new VariacaoController(service);
        Map<String, Object> result = Map.of("bonecas", java.util.List.of());
        when(service.maioresVariacoes(1, 2, 3)).thenReturn(result);

        assertEquals(result, controller.maioresVariacoes(1, 2, 3));
        verify(service).maioresVariacoes(1, 2, 3);
        assertThrows(ResponseStatusException.class, () -> controller.maioresVariacoes(-1, 0, 0));
        assertThrows(ResponseStatusException.class, () -> controller.maioresVariacoes(0, -1, 0));
        assertThrows(ResponseStatusException.class, () -> controller.maioresVariacoes(0, 0, -1));
    }
}
