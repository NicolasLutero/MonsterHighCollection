package collection.servidor.application.crud;

import collection.servidor.domain.Boneca;
import collection.servidor.domain.Colecao;
import collection.servidor.domain.Personagem;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoColecao;
import collection.servidor.infrastructure.BD.DaoPersonagem;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BonecaCrudService {

    private final DaoBoneca daoBoneca;
    private final DaoColecao daoColecao;
    private final DaoPersonagem daoPersonagem;

    public BonecaCrudService(
            DaoBoneca daoBoneca,
            DaoColecao daoColecao,
            DaoPersonagem daoPersonagem) {
        this.daoBoneca = daoBoneca;
        this.daoColecao = daoColecao;
        this.daoPersonagem = daoPersonagem;
    }

    public List<Map<String, Object>> listarBonecas() throws SQLException {
        return daoBoneca.getAllDetalhado();
    }

    public List<Map<String, Object>> listarColecoes() throws SQLException {
        List<Map<String, Object>> colecoes = new ArrayList<>();

        for (Colecao colecao : daoColecao.getAll()) {
            Map<String, Object> item = new HashMap<>();
            item.put("idmh", colecao.getIdmh());
            item.put("nome", colecao.getNome());
            item.put("ano", colecao.getAno());
            item.put("geracao", colecao.getGeracao());
            colecoes.add(item);
        }

        return colecoes;
    }

    public List<Map<String, Object>> listarPersonagens() throws SQLException {
        List<Map<String, Object>> personagens = new ArrayList<>();

        for (Personagem personagem : daoPersonagem.getAll()) {
            Map<String, Object> item = new HashMap<>();
            item.put("idmh", personagem.getIdhm());
            item.put("nome", personagem.getNome());
            personagens.add(item);
        }

        return personagens;
    }

    public Map<String, Object> salvar(BonecaCrudForm form) throws SQLException {
        if (form.nome() == null || form.nome().isBlank()) {
            throw new IllegalArgumentException("Nome da boneca é obrigatório.");
        }

        if (form.colecao() == null) {
            throw new IllegalArgumentException("Selecione a coleção da boneca.");
        }

        if (form.personagem() == null) {
            throw new IllegalArgumentException("Selecione o personagem da boneca.");
        }

        Colecao colecao = daoColecao.getByIdmh(form.colecao());
        if (colecao == null) {
            throw new IllegalArgumentException("Coleção informada não foi encontrada.");
        }

        Personagem personagem = daoPersonagem.getByIdmh(form.personagem());
        if (personagem == null) {
            throw new IllegalArgumentException("Personagem informado não foi encontrado.");
        }

        Boneca boneca;

        if (form.idmh() != null && form.idmh() > 0) {
            daoBoneca.atualizar(form.idmh(), form.nome(), form.colecao());
            daoBoneca.removerAssociacoesPersonagens(form.idmh());
            daoBoneca.associarPersonagem(form.idmh(), form.personagem());
            boneca = daoBoneca.getByIdmh(form.idmh());
        } else {
            boneca = daoBoneca.create(form.nome(), form.colecao());
            daoBoneca.associarPersonagem(boneca.getIdmh(), form.personagem());
        }

        return converterParaMapa(boneca);
    }

    public void excluir(int idmh) throws SQLException {
        daoBoneca.excluir(idmh);
    }

    private Map<String, Object> converterParaMapa(Boneca boneca) throws SQLException {
        Map<String, Object> mapa = new HashMap<>();

        mapa.put("idmh", boneca.getIdmh());
        mapa.put("nome", boneca.getNome());

        if (boneca.getColecao() != null) {
            mapa.put("colecao", Map.of(
                    "idmh", boneca.getColecao().getIdmh(),
                    "nome", boneca.getColecao().getNome(),
                    "ano", boneca.getColecao().getAno(),
                    "geracao", boneca.getColecao().getGeracao()
            ));
        }

        List<Map<String, Object>> personagens = new ArrayList<>();
        for (Map<String, Object> item : daoBoneca.getPersonagensDaBoneca(boneca.getIdmh())) {
            personagens.add(item);
        }
        mapa.put("personagens", personagens);

        return mapa;
    }

    public record BonecaCrudForm(
            Integer idmh,
            String nome,
            Integer colecao,
            Integer personagem
    ) {}
}
