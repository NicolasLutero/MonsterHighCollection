package collection.servidor.application.crud;

import collection.servidor.domain.Colecao;
import collection.servidor.infrastructure.BD.DaoColecao;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ColecaoCrudService {

    private final DaoColecao daoColecao;

    public ColecaoCrudService(DaoColecao daoColecao) {
        this.daoColecao = daoColecao;
    }

    public List<Map<String, Object>> listarColecoes() throws SQLException {
        return daoColecao.getAll().stream()
                .map(this::converterParaMapa)
                .toList();
    }

    public Map<String, Object> salvar(ColecaoCrudForm form) throws SQLException {
        if (form.nome() == null || form.nome().isBlank()) {
            throw new IllegalArgumentException("Nome da coleção é obrigatório.");
        }

        if (form.geracao() == null || form.geracao() < 0) {
            throw new IllegalArgumentException("Geração da coleção é obrigatória.");
        }

        if (form.ano() == null || form.ano() < 0) {
            throw new IllegalArgumentException("Ano da coleção é obrigatório.");
        }

        Colecao colecao;

        if (form.idmh() != null && form.idmh() > 0) {
            daoColecao.atualizar(form.idmh(), form.geracao(), form.nome(), form.ano());
            colecao = daoColecao.getByIdmh(form.idmh());
        } else {
            colecao = daoColecao.create(form.geracao(), form.nome(), form.ano());
        }

        return converterParaMapa(colecao);
    }

    public void excluir(int idmh) throws SQLException {
        daoColecao.excluir(idmh);
    }

    private Map<String, Object> converterParaMapa(Colecao colecao) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", colecao.getIdmh());
        mapa.put("geracao", colecao.getGeracao());
        mapa.put("nome", colecao.getNome());
        mapa.put("ano", colecao.getAno());
        return mapa;
    }

    public record ColecaoCrudForm(Integer idmh, Integer geracao, String nome, Integer ano) {}
}
