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
        return consultaService.listarObrasColecaoAno(dados.anos());
    }

    @PostMapping("/colecoes")
    @ResponseBody
    public Object listarColecoes(@RequestBody DadosConsulta dados) {
        return consultaService.listarColecoesObras(dados.obras());
    }

    @PostMapping("/personagens")
    @ResponseBody
    public Object listarPersonagens(@RequestBody DadosConsulta dados) {
        return consultaService.listarPersonagensColecoes(dados.colecoes());
    }

    @PostMapping("/bonecas")
    @ResponseBody
    public Object listarBonecas(@RequestBody DadosConsulta dados) {
        return consultaService.listarBonecasColecoesPersonagens(
                dados.colecoes(),
                dados.personagens()
        );
    }

    @GetMapping("/acessorio")
    @ResponseBody
    public Object listarAcessorios(@RequestParam String nome) {
        return consultaService.listarAcessoriosBoneca(nome);
    }

    public record DadosConsulta(
            java.util.List<Integer> anos,
            java.util.List<String> obras,
            java.util.List<String> colecoes,
            java.util.List<String> personagens
    ) {}
}
