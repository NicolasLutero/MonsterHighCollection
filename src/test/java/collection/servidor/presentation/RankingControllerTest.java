package collection.servidor.presentation;

import collection.servidor.application.RankingService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RankingControllerTest {

    @Test
    void servesRankingPageAndDelegatesApiData() {
        RankingService service = mock(RankingService.class);
        RankingController controller = new RankingController(service);
        Map<String, Object> rankings = Map.of("ofertas", java.util.List.of());
        when(service.obterRankings()).thenReturn(rankings);

        assertEquals("ranking", controller.paginaRanking());
        assertEquals(rankings, controller.obterRankings());
    }
}
