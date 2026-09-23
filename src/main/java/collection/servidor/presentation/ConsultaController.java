package collection.servidor.presentation;

import collection.servidor.application.ConsultaService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/consulta")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping("/")
    public String index() {
        return "consulta";
    }

    @GetMapping("/anos")
    @ResponseBody
    public Object listarAnos() {
        return consultaService.listarAnos();
    }

    @PostMapping("/obras")
    @ResponseBody
    public Object listarObras(@RequestBody DadosConsulta dados) {
        return consultaService.listarObrasLinhaAno(dados.anos());
    }

    @PostMapping("/linhas")
    @ResponseBody
    public Object listarLinhas(@RequestBody DadosConsulta dados) {
        return consultaService.listarLinhasObras(dados.obras());
    }

    @PostMapping("/personagens")
    @ResponseBody
    public Object listarPersonagens(@RequestBody DadosConsulta dados) {
        return consultaService.listarPersonagensLinhas(dados.linhas());
    }

    @PostMapping("/bonecas")
    @ResponseBody
    public Object listarBonecas(@RequestBody DadosConsulta dados) {
        return consultaService.listarBonecasLinhasPersonagens(
                dados.linhas(),
                dados.personagens()
        );
    }

    public record DadosConsulta(
            java.util.List<Integer> anos,
            java.util.List<String> obras,
            java.util.List<String> linhas,
            java.util.List<String> personagens
    ) {}
}
