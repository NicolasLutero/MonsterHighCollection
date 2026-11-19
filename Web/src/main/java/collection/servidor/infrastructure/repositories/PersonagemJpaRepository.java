package collection.servidor.infrastructure.repositories;

import collection.servidor.infrastructure.orm.PersonagemOrm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PersonagemJpaRepository extends JpaRepository<PersonagemOrm, Integer> {
    List<PersonagemOrm> findAllByOrderByNomeAsc();

    @Query("SELECT DISTINCT p.nome FROM PersonagemOrm p ORDER BY p.nome ASC")
    List<String> findDistinctNomes();

    @Query("SELECT DISTINCT p.nome FROM BonecaOrm b JOIN b.colecao c JOIN b.personagens p WHERE c.nome IN :colecoes ORDER BY p.nome ASC")
    List<String> findDistinctNomesByColecoes(@Param("colecoes") List<String> colecoes);
}