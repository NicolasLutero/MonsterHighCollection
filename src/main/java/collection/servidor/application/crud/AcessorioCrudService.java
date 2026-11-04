package collection.servidor.application.crud;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AcessorioCrudService {

    private final DaoAcessorio daoAcessorio;
    private final DaoBoneca daoBoneca;

    public AcessorioCrudService(DaoAcessorio daoAcessorio, DaoBoneca daoBoneca) {
        this.daoAcessorio = daoAcessorio;
        this.daoBoneca = daoBoneca;
    }

    public List<Map<String, Object>> listarAcessorios() throws SQLException {
        return daoAcessorio.getAllDetalhado();
    }

    public List<Map<String, Object>> listarBonecas() throws SQLException {
        return daoBoneca.getAll().stream()
                .map(this::converterBonecaParaMapa)
                .toList();
    }

    public Map<String, Object> salvar(AcessorioCrudForm form) throws SQLException {
        if (form.nome() == null || form.nome().isBlank()) {
            throw new IllegalArgumentException("Nome do acessório é obrigatório.");
        }

        if (form.boneca() == null || form.boneca() <= 0) {
            throw new IllegalArgumentException("Selecione a boneca associada ao acessório.");
        }

        if (daoBoneca.getByIdmh(form.boneca()) == null) {
            throw new IllegalArgumentException("Boneca selecionada não foi encontrada.");
        }

        Acessorio acessorio;

        if (form.idmh() != null && form.idmh() > 0) {
            daoAcessorio.atualizar(form.idmh(), form.nome(), form.boneca());
            acessorio = daoAcessorio.getByIdmh(form.idmh());
        } else {
            acessorio = daoAcessorio.create(form.nome(), form.boneca());
        }

        return converterParaMapa(acessorio);
    }

    public void excluir(int idmh) throws SQLException {
        daoAcessorio.excluir(idmh);
    }

    private Map<String, Object> converterParaMapa(Acessorio acessorio) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", acessorio.getIdmh());
        mapa.put("nome", acessorio.getNome());
        mapa.put("valor_estimado", acessorio.getValorEstimado());

        if (acessorio.getBoneca() != null) {
            mapa.put("boneca", Map.of(
                    "idmh", acessorio.getBoneca().getIdmh(),
                    "nome", acessorio.getBoneca().getNome()
            ));
        }

        return mapa;
    }

    private Map<String, Object> converterBonecaParaMapa(Boneca boneca) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", boneca.getIdmh());
        mapa.put("nome", boneca.getNome());
        return mapa;
    }

    public record AcessorioCrudForm(Integer idmh, String nome, Integer boneca) {}
}
