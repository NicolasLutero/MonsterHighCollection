package collection.servidor.presentation.crud;

import collection.servidor.application.crud.ColecaoCrudService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/crud")
public class ColecaoCrudController {

    private final ColecaoCrudService colecaoCrudService;

    public ColecaoCrudController(ColecaoCrudService colecaoCrudService) {
        this.colecaoCrudService = colecaoCrudService;
    }

    @GetMapping("/colecao")
    public String paginaColecao() {
        return "crud/colecao";
    }

    @GetMapping("/colecao/api/colecoes")
    @ResponseBody
    public List<Map<String, Object>> listarColecoes() throws SQLException {
        return colecaoCrudService.listarColecoes();
    }

    @PostMapping("/colecao/api/salvar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> salvar(@RequestBody ColecaoCrudService.ColecaoCrudForm form) {
        try {
            Map<String, Object> resultado = colecaoCrudService.salvar(form);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("colecao", resultado);
            return ResponseEntity.ok(resposta);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao salvar a coleção no banco de dados.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }

    @DeleteMapping("/colecao/api/{idmh}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> excluir(@PathVariable int idmh) {
        try {
            colecaoCrudService.excluir(idmh);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("idmh", idmh);
            return ResponseEntity.ok(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao excluir a coleção.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }
}
