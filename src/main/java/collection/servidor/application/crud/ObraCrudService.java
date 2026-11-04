package collection.servidor.application.crud;

import collection.servidor.domain.Obra;
import collection.servidor.infrastructure.BD.DaoObra;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ObraCrudService {

    private final DaoObra daoObra;

    public ObraCrudService(DaoObra daoObra) {
        this.daoObra = daoObra;
    }

    public List<Map<String, Object>> listarObras() throws SQLException {
        return daoObra.getAll().stream()
                .map(this::converterParaMapa)
                .toList();
    }

    public Map<String, Object> salvar(ObraCrudForm form) throws SQLException {
        if (form.titulo() == null || form.titulo().isBlank()) {
            throw new IllegalArgumentException("Título da obra é obrigatório.");
        }

        if (form.ano() == null || form.ano() < 0) {
            throw new IllegalArgumentException("Ano da obra é obrigatório.");
        }

        Obra obra;

        if (form.idmh() != null && form.idmh() > 0) {
            daoObra.atualizar(form.idmh(), form.titulo(), form.ano());
            obra = daoObra.getByIdmh(form.idmh());
        } else {
            obra = daoObra.create(form.titulo(), form.ano());
        }

        return converterParaMapa(obra);
    }

    public void excluir(int idmh) throws SQLException {
        daoObra.excluir(idmh);
    }

    private Map<String, Object> converterParaMapa(Obra obra) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", obra.getIdmh());
        mapa.put("titulo", obra.getTitulo());
        mapa.put("ano", obra.getAno());
        return mapa;
    }

    public record ObraCrudForm(Integer idmh, String titulo, Integer ano) {}
}
