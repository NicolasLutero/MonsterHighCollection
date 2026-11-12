package collection.servidor.presentation;

import collection.servidor.application.VariacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
public class VariacaoController {

    private final VariacaoService variacaoService;

    public VariacaoController(VariacaoService variacaoService) {
        this.variacaoService = variacaoService;
    }

    @GetMapping("/variacoes")
    public Map<String, Object> maioresVariacoes(
            @RequestParam(name = "B") int quantidadeBonecas,
            @RequestParam(name = "A") int quantidadeAcessorios,
            @RequestParam(name = "O") int quantidadeOfertas) {
        if (quantidadeBonecas < 0 || quantidadeAcessorios < 0 || quantidadeOfertas < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "As quantidades B, A e O devem ser maiores ou iguais a zero.");
        }
        return variacaoService.maioresVariacoes(
                quantidadeBonecas, quantidadeAcessorios, quantidadeOfertas);
    }
}
