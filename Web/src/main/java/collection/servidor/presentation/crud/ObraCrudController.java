package collection.servidor.presentation.crud;

import collection.servidor.application.crud.ObraCrudService;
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
public class ObraCrudController {

    private final ObraCrudService obraCrudService;

    public ObraCrudController(ObraCrudService obraCrudService) {
        this.obraCrudService = obraCrudService;
    }

    @GetMapping("/obra")
    public String paginaObra() {
        return "crud/obra";
    }

    @GetMapping("/obra/api/obras")
    @ResponseBody
    public List<Map<String, Object>> listarObras() throws SQLException {
        return obraCrudService.listarObras();
    }

    @PostMapping("/obra/api/salvar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> salvar(@RequestBody ObraCrudService.ObraCrudForm form) {
        try {
            Map<String, Object> resultado = obraCrudService.salvar(form);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("obra", resultado);
            return ResponseEntity.ok(resposta);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao salvar a obra no banco de dados.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }

    @DeleteMapping("/obra/api/{idmh}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> excluir(@PathVariable int idmh) {
        try {
            obraCrudService.excluir(idmh);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("idmh", idmh);
            return ResponseEntity.ok(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao excluir a obra.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }
}
