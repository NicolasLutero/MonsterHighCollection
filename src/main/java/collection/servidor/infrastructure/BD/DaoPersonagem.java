package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Personagem;
import collection.servidor.infrastructure.mappers.PersonagemMapper;
import collection.servidor.infrastructure.orm.PersonagemOrm;
import collection.servidor.infrastructure.repositories.PersonagemJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DaoPersonagem {

    private final PersonagemJpaRepository jpaRepository;
    private final PersonagemMapper mapper;

    public DaoPersonagem(PersonagemJpaRepository jpaRepository, PersonagemMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public Personagem create(String nome) throws SQLException {
        PersonagemOrm orm = new PersonagemOrm(null, nome);
        return mapper.toDomain(jpaRepository.save(orm));
    }

    @Transactional
    public void atualizar(int idmh, String nome) throws SQLException {
        PersonagemOrm orm = jpaRepository.findById(idmh).orElse(null);
        if (orm != null) {
            orm.setNome(nome);
            jpaRepository.save(orm);
        }
    }

    @Transactional
    public void excluir(int idmh) throws SQLException {
        jpaRepository.deleteById(idmh);
    }

    public Personagem getByIdmh(int idmh) throws SQLException {
        return jpaRepository.findById(idmh).map(mapper::toDomain).orElse(null);
    }

    public List<Personagem> getAll() throws SQLException {
        return jpaRepository.findAllByOrderByNomeAsc().stream()
                .map(mapper::toDomain)
                .toList();
    }

    public List<String> getAllNome() throws SQLException {
        return jpaRepository.findDistinctNomes();
    }

    public List<String> getByColecoes(List<String> colecoes) throws SQLException {
        if (colecoes == null || colecoes.isEmpty()) {
            return new ArrayList<>();
        }
        return jpaRepository.findDistinctNomesByColecoes(colecoes);
    }
}