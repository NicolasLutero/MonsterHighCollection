package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Colecao;
import collection.servidor.infrastructure.mappers.ColecaoMapper;
import collection.servidor.infrastructure.orm.ColecaoOrm;
import collection.servidor.infrastructure.repositories.ColecaoJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DaoColecao {

    private final ColecaoJpaRepository jpaRepository;
    private final ColecaoMapper mapper;

    public DaoColecao(ColecaoJpaRepository jpaRepository, ColecaoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public Colecao create(int geracao, String nome, int ano) throws SQLException {
        ColecaoOrm orm = new ColecaoOrm(null, geracao, nome, ano);
        return mapper.toDomain(jpaRepository.save(orm));
    }

    @Transactional
    public void atualizar(int idmh, int geracao, String nome, int ano) throws SQLException {
        ColecaoOrm orm = jpaRepository.findById(idmh).orElse(null);
        if (orm != null) {
            orm.setGeracao(geracao);
            orm.setNome(nome);
            orm.setAno(ano);
            jpaRepository.save(orm);
        }
    }

    @Transactional
    public void excluir(int idmh) throws SQLException {
        jpaRepository.deleteById(idmh);
    }

    public List<Integer> getAnosColecoes() throws SQLException {
        return jpaRepository.findDistinctAnosOrderByAnoDesc();
    }

    public Colecao getByIdmh(int idmh) throws SQLException {
        return jpaRepository.findById(idmh).map(mapper::toDomain).orElse(null);
    }

    public List<Colecao> getAll() throws SQLException {
        return jpaRepository.findAllByOrderByNomeAsc().stream()
                .map(mapper::toDomain)
                .toList();
    }

    public List<String> getAllNome() throws SQLException {
        return jpaRepository.findDistinctNomes();
    }

    public List<String> getByObras(List<String> obras) throws SQLException {
        if (obras == null || obras.isEmpty()) {
            return new ArrayList<>();
        }
        return jpaRepository.findDistinctNomesByObrasTitulos(obras);
    }
}