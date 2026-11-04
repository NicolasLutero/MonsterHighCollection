package collection.servidor.presentation.crud;

import collection.servidor.application.crud.AcessorioCrudService;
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
public class AcessorioCrudController {

    private final AcessorioCrudService acessorioCrudService;

    public AcessorioCrudController(AcessorioCrudService acessorioCrudService) {
        this.acessorioCrudService = acessorioCrudService;
    }

    @GetMapping("/acessorio")
    public String paginaAcessorio() {
        return "crud/acessorio";
    }

    @GetMapping("/acessorio/api/acessorios")
    @ResponseBody
    public List<Map<String, Object>> listarAcessorios() throws SQLException {
        return acessorioCrudService.listarAcessorios();
    }

    @GetMapping("/acessorio/api/bonecas")
    @ResponseBody
    public List<Map<String, Object>> listarBonecas() throws SQLException {
        return acessorioCrudService.listarBonecas();
    }

    @PostMapping("/acessorio/api/salvar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> salvar(@RequestBody AcessorioCrudService.AcessorioCrudForm form) {
        try {
            Map<String, Object> resultado = acessorioCrudService.salvar(form);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("acessorio", resultado);
            return ResponseEntity.ok(resposta);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao salvar o acessório no banco de dados.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }

    @DeleteMapping("/acessorio/api/{idmh}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> excluir(@PathVariable int idmh) {
        try {
            acessorioCrudService.excluir(idmh);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("idmh", idmh);
            return ResponseEntity.ok(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao excluir o acessório.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }
}
