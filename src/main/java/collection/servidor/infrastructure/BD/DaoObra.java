package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Obra;
import collection.servidor.infrastructure.mappers.ObraMapper;
import collection.servidor.infrastructure.orm.ObraOrm;
import collection.servidor.infrastructure.repositories.ObraJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DaoObra {

    private final ObraJpaRepository jpaRepository;
    private final ObraMapper mapper;

    public DaoObra(ObraJpaRepository jpaRepository, ObraMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public Obra create(String titulo, int ano) throws SQLException {
        ObraOrm orm = new ObraOrm(null, titulo, ano);
        return mapper.toDomain(jpaRepository.save(orm));
    }

    @Transactional
    public void atualizar(int idmh, String titulo, int ano) throws SQLException {
        ObraOrm orm = jpaRepository.findById(idmh).orElse(null);
        if (orm != null) {
            orm.setTitulo(titulo);
            orm.setAno(ano);
            jpaRepository.save(orm);
        }
    }

    @Transactional
    public void excluir(int idmh) throws SQLException {
        jpaRepository.deleteById(idmh);
    }

    public Obra getByIdmh(int idmh) throws SQLException {
        return jpaRepository.findById(idmh).map(mapper::toDomain).orElse(null);
    }

    public List<Obra> getAll() throws SQLException {
        return jpaRepository.findAllByOrderByTituloAsc().stream()
                .map(mapper::toDomain)
                .toList();
    }

    public List<String> getAllNome() throws SQLException {
        return jpaRepository.findDistinctTitulos();
    }

    public List<String> getByColecaoNosAnos(List<Integer> anos) throws SQLException {
        if (anos == null || anos.isEmpty()) {
            return new ArrayList<>();
        }
        return jpaRepository.findDistinctTitulosByColecaoAnos(anos);
    }
}