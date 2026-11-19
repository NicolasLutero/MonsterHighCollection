package collection.servidor.presentation;

import collection.servidor.application.RankingService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/ranking")
    public String paginaRanking() {
        return "ranking";
    }

    @GetMapping("/ranking/api")
    @ResponseBody
    public Map<String, Object> obterRankings() {
        return rankingService.obterRankings();
    }
}
