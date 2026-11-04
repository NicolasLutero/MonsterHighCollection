package collection.servidor.presentation.crud;

import collection.servidor.application.crud.BonecaCrudService;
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
public class BonecaCrudController {

    private final BonecaCrudService bonecaCrudService;

    public BonecaCrudController(BonecaCrudService bonecaCrudService) {
        this.bonecaCrudService = bonecaCrudService;
    }

    @GetMapping("/boneca")
    public String paginaBoneca() {
        return "crud/boneca";
    }

    @GetMapping("/boneca/api/bonecas")
    @ResponseBody
    public List<Map<String, Object>> listarBonecas() throws SQLException {
        return bonecaCrudService.listarBonecas();
    }

    @GetMapping("/boneca/api/colecoes")
    @ResponseBody
    public List<Map<String, Object>> listarColecoes() throws SQLException {
        return bonecaCrudService.listarColecoes();
    }

    @GetMapping("/boneca/api/personagens")
    @ResponseBody
    public List<Map<String, Object>> listarPersonagens() throws SQLException {
        return bonecaCrudService.listarPersonagens();
    }

    @PostMapping("/boneca/api/salvar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> salvar(
            @RequestBody BonecaCrudService.BonecaCrudForm form) {

        try {
            Map<String, Object> resultado = bonecaCrudService.salvar(form);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("boneca", resultado);
            return ResponseEntity.ok(resposta);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao salvar a boneca no banco de dados.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }

    @DeleteMapping("/boneca/api/{idmh}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> excluir(@PathVariable int idmh) {
        try {
            bonecaCrudService.excluir(idmh);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("idmh", idmh);
            return ResponseEntity.ok(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao excluir a boneca.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }
}
