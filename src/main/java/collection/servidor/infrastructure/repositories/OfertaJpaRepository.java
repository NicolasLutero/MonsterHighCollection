package collection.servidor.infrastructure.repositories;

import collection.servidor.infrastructure.orm.OfertaOrm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OfertaJpaRepository extends JpaRepository<OfertaOrm, Integer> {
    List<OfertaOrm> findAllByOrderByDataDescIdmhDesc();
    List<OfertaOrm> findAllByOrderByDataAscIdmhAsc();
    List<OfertaOrm> findByAcessorios_Acessorio_Idmh(Integer acessorioIdmh);
    List<OfertaOrm> findByBonecas_Boneca_Idmh(Integer bonecaIdmh);
}