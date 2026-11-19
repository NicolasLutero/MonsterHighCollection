package collection.servidor.application.crud;

import collection.servidor.domain.Personagem;
import collection.servidor.infrastructure.BD.DaoPersonagem;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PersonagemCrudService {

    private final DaoPersonagem daoPersonagem;

    public PersonagemCrudService(DaoPersonagem daoPersonagem) {
        this.daoPersonagem = daoPersonagem;
    }

    public List<Map<String, Object>> listarPersonagens() throws SQLException {
        return daoPersonagem.getAll().stream()
                .map(this::converterParaMapa)
                .toList();
    }

    public Map<String, Object> salvar(PersonagemCrudForm form) throws SQLException {
        if (form.nome() == null || form.nome().isBlank()) {
            throw new IllegalArgumentException("Nome do personagem é obrigatório.");
        }

        Personagem personagem;

        if (form.idmh() != null && form.idmh() > 0) {
            daoPersonagem.atualizar(form.idmh(), form.nome());
            personagem = daoPersonagem.getByIdmh(form.idmh());
        } else {
            personagem = daoPersonagem.create(form.nome());
        }

        return converterParaMapa(personagem);
    }

    public void excluir(int idmh) throws SQLException {
        daoPersonagem.excluir(idmh);
    }

    private Map<String, Object> converterParaMapa(Personagem personagem) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", personagem.getIdhm());
        mapa.put("nome", personagem.getNome());
        return mapa;
    }

    public record PersonagemCrudForm(Integer idmh, String nome) {}
}
