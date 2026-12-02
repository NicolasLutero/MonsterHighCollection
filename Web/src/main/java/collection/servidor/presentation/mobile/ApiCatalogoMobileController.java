package collection.servidor.presentation.mobile;

import collection.servidor.application.ConsultaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mobile/v1/catalog")
public class ApiCatalogoMobileController {

    private final ConsultaService consultaService;

    public ApiCatalogoMobileController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/dolls")
    public List<Map<String, Object>> listarBonecas() {
        return consultaService.listarBonecasColecoesPersonagens(null, null);
    }

    @GetMapping("/dolls/{dollId}/accessories")
    public List<Map<String, Object>> listarAcessorios(@PathVariable int dollId) {
        return consultaService.listarAcessoriosBoneca(dollId);
    }
}
