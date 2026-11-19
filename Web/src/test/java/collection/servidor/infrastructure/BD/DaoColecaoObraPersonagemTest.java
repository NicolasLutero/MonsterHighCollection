package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Colecao;
import collection.servidor.domain.Obra;
import collection.servidor.domain.Personagem;
import collection.servidor.infrastructure.mappers.ColecaoMapper;
import collection.servidor.infrastructure.mappers.ObraMapper;
import collection.servidor.infrastructure.mappers.PersonagemMapper;
import collection.servidor.infrastructure.orm.ColecaoOrm;
import collection.servidor.infrastructure.orm.ObraOrm;
import collection.servidor.infrastructure.orm.PersonagemOrm;
import collection.servidor.infrastructure.repositories.ColecaoJpaRepository;
import collection.servidor.infrastructure.repositories.ObraJpaRepository;
import collection.servidor.infrastructure.repositories.PersonagemJpaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DaoColecaoObraPersonagemTest {

    @Test
    void colecaoExecutaCrudConsultasEMapeiaResultados() throws Exception {
        ColecaoJpaRepository repo = mock(ColecaoJpaRepository.class);
        DaoColecao dao = new DaoColecao(repo, new ColecaoMapper());
        when(repo.save(any(ColecaoOrm.class))).thenAnswer(invocation -> {
            ColecaoOrm saved = invocation.getArgument(0);
            saved.setIdmh(9);
            return saved;
        });
        Colecao created = dao.create(3, "Ghouls Rule", 2012);
        assertEquals(9, created.getIdmh());
        assertEquals("3", created.getGeracao());
        verify(repo).save(argThat(c -> c.getNome().equals("Ghouls Rule") && c.getAno() == 2012));

        ColecaoOrm row = new ColecaoOrm(9, 3, "Ghouls Rule", 2012);
        when(repo.findById(9)).thenReturn(Optional.of(row));
        assertEquals("Ghouls Rule", dao.getByIdmh(9).getNome());
        assertNull(dao.getByIdmh(10));
        when(repo.findAllByOrderByNomeAsc()).thenReturn(List.of(row));
        assertEquals(List.of("Ghouls Rule"), dao.getAll().stream().map(Colecao::getNome).toList());

        dao.atualizar(9, 2, "Updated", 2011);
        assertEquals(2, row.getGeracao());
        assertEquals("Updated", row.getNome());
        assertEquals(2011, row.getAno());
        dao.atualizar(10, 2, "Missing", 2011);
        verify(repo, times(1)).save(row);

        when(repo.findDistinctAnosOrderByAnoDesc()).thenReturn(List.of(2012, 2011));
        when(repo.findDistinctNomes()).thenReturn(List.of("Ghouls Rule"));
        when(repo.findDistinctNomesByObrasTitulos(List.of("Film"))).thenReturn(List.of("Ghouls Rule"));
        assertEquals(List.of(2012, 2011), dao.getAnosColecoes());
        assertEquals(List.of("Ghouls Rule"), dao.getAllNome());
        assertEquals(List.of("Ghouls Rule"), dao.getByObras(List.of("Film")));
        assertTrue(dao.getByObras(null).isEmpty());
        assertTrue(dao.getByObras(List.of()).isEmpty());
        verify(repo, times(1)).findDistinctNomesByObrasTitulos(any());
        dao.excluir(9);
        verify(repo).deleteById(9);
    }

    @Test
    void obraExecutaCrudConsultasEMapeiaResultados() throws Exception {
        ObraJpaRepository repo = mock(ObraJpaRepository.class);
        DaoObra dao = new DaoObra(repo, new ObraMapper());
        when(repo.save(any(ObraOrm.class))).thenAnswer(invocation -> {
            ObraOrm saved = invocation.getArgument(0);
            saved.setIdmh(4);
            return saved;
        });
        assertEquals(4, dao.create("Welcome to Monster High", 2016).getIdmh());
        ObraOrm row = new ObraOrm(4, "Welcome to Monster High", 2016);
        when(repo.findById(4)).thenReturn(Optional.of(row));
        assertEquals("Welcome to Monster High", dao.getByIdmh(4).getTitulo());
        assertNull(dao.getByIdmh(8));
        when(repo.findAllByOrderByTituloAsc()).thenReturn(List.of(row));
        assertEquals(2016, dao.getAll().get(0).getAno());
        dao.atualizar(4, "New title", 2017);
        assertEquals("New title", row.getTitulo());
        assertEquals(2017, row.getAno());
        dao.atualizar(8, "Missing", 2020);
        verify(repo, times(1)).save(row);
        when(repo.findDistinctTitulos()).thenReturn(List.of("New title"));
        when(repo.findDistinctTitulosByColecaoAnos(List.of(2017))).thenReturn(List.of("New title"));
        assertEquals(List.of("New title"), dao.getAllNome());
        assertEquals(List.of("New title"), dao.getByColecaoNosAnos(List.of(2017)));
        assertTrue(dao.getByColecaoNosAnos(null).isEmpty());
        assertTrue(dao.getByColecaoNosAnos(List.of()).isEmpty());
        verify(repo, times(1)).findDistinctTitulosByColecaoAnos(any());
        dao.excluir(4);
        verify(repo).deleteById(4);
    }

    @Test
    void personagemExecutaCrudConsultasEMapeiaResultados() throws Exception {
        PersonagemJpaRepository repo = mock(PersonagemJpaRepository.class);
        DaoPersonagem dao = new DaoPersonagem(repo, new PersonagemMapper());
        when(repo.save(any(PersonagemOrm.class))).thenAnswer(invocation -> {
            PersonagemOrm saved = invocation.getArgument(0);
            saved.setIdmh(7);
            return saved;
        });
        assertEquals(7, dao.create("Clawdeen").getIdhm());
        PersonagemOrm row = new PersonagemOrm(7, "Clawdeen");
        when(repo.findById(7)).thenReturn(Optional.of(row));
        assertEquals("Clawdeen", dao.getByIdmh(7).getNome());
        assertNull(dao.getByIdmh(3));
        when(repo.findAllByOrderByNomeAsc()).thenReturn(List.of(row));
        assertEquals(List.of("Clawdeen"), dao.getAll().stream().map(Personagem::getNome).toList());
        dao.atualizar(7, "Clawdeen Wolf");
        assertEquals("Clawdeen Wolf", row.getNome());
        dao.atualizar(3, "Missing");
        verify(repo, times(1)).save(row);
        when(repo.findDistinctNomes()).thenReturn(List.of("Clawdeen Wolf"));
        when(repo.findDistinctNomesByColecoes(List.of("Frightfully Tall"))).thenReturn(List.of("Clawdeen Wolf"));
        assertEquals(List.of("Clawdeen Wolf"), dao.getAllNome());
        assertEquals(List.of("Clawdeen Wolf"), dao.getByColecoes(List.of("Frightfully Tall")));
        assertTrue(dao.getByColecoes(null).isEmpty());
        assertTrue(dao.getByColecoes(List.of()).isEmpty());
        verify(repo, times(1)).findDistinctNomesByColecoes(any());
        dao.excluir(7);
        verify(repo).deleteById(7);
    }
}
