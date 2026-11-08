package collection.servidor.infrastructure.repositories;

import collection.servidor.infrastructure.orm.ColecaoOrm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ColecaoJpaRepository extends JpaRepository<ColecaoOrm, Integer> {
    List<ColecaoOrm> findAllByOrderByNomeAsc();

    @Query("SELECT DISTINCT c.ano FROM ColecaoOrm c ORDER BY c.ano DESC")
    List<Integer> findDistinctAnosOrderByAnoDesc();

    @Query("SELECT DISTINCT c.nome FROM ColecaoOrm c ORDER BY c.nome ASC")
    List<String> findDistinctNomes();

    @Query("SELECT DISTINCT c.nome FROM ColecaoOrm c JOIN c.obras o WHERE o.titulo IN :obras ORDER BY c.nome ASC")
    List<String> findDistinctNomesByObrasTitulos(@Param("obras") List<String> obras);
}