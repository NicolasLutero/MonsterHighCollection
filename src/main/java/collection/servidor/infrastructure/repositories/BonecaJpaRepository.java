package collection.servidor.infrastructure.repositories;

import collection.servidor.infrastructure.orm.BonecaOrm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BonecaJpaRepository extends JpaRepository<BonecaOrm, Integer> {
    List<BonecaOrm> findAllByOrderByNomeAsc();
}