package collection.servidor.infrastructure.repositories;

import collection.servidor.infrastructure.orm.AcessorioOrm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AcessorioJpaRepository extends JpaRepository<AcessorioOrm, Integer> {
    List<AcessorioOrm> findAllByOrderByNomeAsc();
    List<AcessorioOrm> findByBoneca_Nome(String nomeBoneca);
    List<AcessorioOrm> findByBoneca_Idmh(Integer bonecaIdmh);
}