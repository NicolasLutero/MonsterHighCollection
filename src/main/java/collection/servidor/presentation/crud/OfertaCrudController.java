package collection.servidor.presentation.crud;

import collection.servidor.application.crud.OfertaCrudService;
import collection.servidor.application.crud.OfertaImpactoService;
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
public class OfertaCrudController {

    private final OfertaCrudService ofertaCrudService;
    private final OfertaImpactoService ofertaImpactoService;

    public OfertaCrudController(
            OfertaCrudService ofertaCrudService,
            OfertaImpactoService ofertaImpactoService) {
        this.ofertaCrudService = ofertaCrudService;
        this.ofertaImpactoService = ofertaImpactoService;
    }

    @GetMapping("/oferta")
    public String paginaOferta() {
        return "crud/oferta";
    }

    @GetMapping("/oferta/api/ofertas")
    @ResponseBody
    public List<Map<String, Object>> listarOfertas() throws SQLException {
        return ofertaCrudService.listarOfertas();
    }

    @GetMapping("/oferta/api/bonecas")
    @ResponseBody
    public List<Map<String, Object>> listarBonecas() throws SQLException {
        return ofertaCrudService.listarBonecas();
    }

    @GetMapping("/oferta/api/acessorios")
    @ResponseBody
    public List<Map<String, Object>> listarAcessorios() throws SQLException {
        return ofertaCrudService.listarAcessorios();
    }

    @PostMapping("/oferta/api/estimar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> estimar(
            @RequestBody OfertaCrudService.OfertaEstimativaForm form) {
        try {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("valor_previsto", ofertaCrudService.estimar(form));
            return ResponseEntity.ok(resposta);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao calcular a estimativa com os valores dos itens.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }

    @PostMapping("/oferta/api/impacto")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> analisarImpacto(
            @RequestBody OfertaCrudService.OfertaCrudForm form) {
        try {
            return ResponseEntity.ok(ofertaImpactoService.analisar(form));
        } catch (IllegalArgumentException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(resposta);
        } catch (IllegalStateException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("erro", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("erro", "Erro ao consultar as ofertas e itens para a análise de impacto.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }

    @PostMapping("/oferta/api/salvar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> salvar(@RequestBody OfertaCrudService.OfertaCrudForm form) {
        try {
            Map<String, Object> resultado = ofertaCrudService.salvar(form);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("oferta", resultado);
            return ResponseEntity.ok(resposta);
        } catch (IllegalArgumentException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao salvar a oferta no banco de dados.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }

    @DeleteMapping("/oferta/api/{idmh}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> excluir(@PathVariable int idmh) {
        try {
            ofertaCrudService.excluir(idmh);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", true);
            resposta.put("idmh", idmh);
            return ResponseEntity.ok(resposta);
        } catch (SQLException e) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("sucesso", false);
            resposta.put("erro", "Erro ao excluir a oferta.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
        }
    }
}
