package collection.servidor.infrastructure.repositories;

import collection.servidor.infrastructure.orm.ObraOrm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ObraJpaRepository extends JpaRepository<ObraOrm, Integer> {
    List<ObraOrm> findAllByOrderByTituloAsc();

    @Query("SELECT DISTINCT o.titulo FROM ObraOrm o ORDER BY o.titulo ASC")
    List<String> findDistinctTitulos();

    @Query("SELECT DISTINCT o.titulo FROM ObraOrm o JOIN o.colecoes c WHERE c.ano IN :anos ORDER BY o.titulo ASC")
    List<String> findDistinctTitulosByColecaoAnos(@Param("anos") List<Integer> anos);
}