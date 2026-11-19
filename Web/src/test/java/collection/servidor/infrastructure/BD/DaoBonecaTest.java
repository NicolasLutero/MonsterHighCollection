package collection.servidor.infrastructure.BD;

import collection.servidor.infrastructure.mappers.BonecaMapper;
import collection.servidor.infrastructure.mappers.ColecaoMapper;
import collection.servidor.infrastructure.orm.*;
import collection.servidor.infrastructure.repositories.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DaoBonecaTest {
    private final ColecaoOrm colecao = new ColecaoOrm(5, 1, "Sweet 1600", 2011);
    private final BonecaMapper mapper = new BonecaMapper(new ColecaoMapper());

    private DaoBoneca dao(BonecaJpaRepository bonecas, ColecaoJpaRepository colecoes,
                          PersonagemJpaRepository personagens, AcessorioJpaRepository acessorios,
                          OfertaJpaRepository ofertas) {
        return new DaoBoneca(bonecas, colecoes, personagens, acessorios, ofertas, mapper);
    }

    @Test
    void criaBuscaEAtualizaBonecasComRelacoesDeColecao() throws Exception {
        BonecaJpaRepository repo = mock(BonecaJpaRepository.class);
        ColecaoJpaRepository colecoes = mock(ColecaoJpaRepository.class);
        DaoBoneca dao = dao(repo, colecoes, mock(PersonagemJpaRepository.class),
                mock(AcessorioJpaRepository.class), mock(OfertaJpaRepository.class));
        when(colecoes.findById(5)).thenReturn(Optional.of(colecao));
        when(repo.save(any(BonecaOrm.class))).thenAnswer(invocation -> {
            BonecaOrm boneca = invocation.getArgument(0);
            boneca.setIdmh(11);
            return boneca;
        });
        assertEquals(11, dao.create("Draculaura", 5, 120.5).getIdmh());
        BonecaOrm createWithValue = (BonecaOrm) mockingDetails(repo).getInvocations().stream()
                .findFirst().orElseThrow().getArgument(0);
        assertEquals(BigDecimal.valueOf(120.5), createWithValue.getValorEstimado());
        assertSame(colecao, createWithValue.getColecao());
        dao.create("Draculaura básica", 5);
        assertNull(((BonecaOrm) mockingDetails(repo).getInvocations().stream().skip(1)
                .findFirst().orElseThrow().getArgument(0)).getValorEstimado());

        BonecaOrm row = new BonecaOrm(11, "Draculaura", colecao, BigDecimal.TEN);
        when(repo.findById(11)).thenReturn(Optional.of(row));
        assertEquals("Draculaura", dao.getByIdmh(11).getNome());
        assertNull(dao.getByIdmh(99));
        when(repo.findAll()).thenReturn(List.of(row));
        assertEquals(1, dao.getAll().size());

        dao.atualizar(11, "Draculaura обновлено", 5);
        assertEquals("Draculaura обновлено", row.getNome());
        assertSame(colecao, row.getColecao());
        when(colecoes.findById(99)).thenReturn(Optional.empty());
        dao.atualizar(11, "Ignored", 99);
        verify(repo, times(3)).save(any(BonecaOrm.class));
    }

    @Test
    void detalhaFiltraEListaPersonagensDaBoneca() throws Exception {
        BonecaJpaRepository repo = mock(BonecaJpaRepository.class);
        DaoBoneca dao = dao(repo, mock(ColecaoJpaRepository.class), mock(PersonagemJpaRepository.class),
                mock(AcessorioJpaRepository.class), mock(OfertaJpaRepository.class));
        BonecaOrm rich = new BonecaOrm(1, "Draculaura", colecao, BigDecimal.TEN);
        rich.setVariacao7Dias(new BigDecimal("2.50"));
        PersonagemOrm cleo = new PersonagemOrm(4, "Cleo");
        PersonagemOrm drac = new PersonagemOrm(2, "Draculaura");
        rich.getPersonagens().addAll(List.of(cleo, drac));
        BonecaOrm orphan = new BonecaOrm(2, "Unknown", null, null);
        when(repo.findAllByOrderByNomeAsc()).thenReturn(List.of(rich, orphan));

        List<Map<String, Object>> detailed = dao.getAllDetalhado();
        assertEquals(List.of(2, 4), ((List<Map<String, Object>>) detailed.get(0).get("personagens"))
                .stream().map(p -> p.get("idmh")).toList());
        assertEquals(5, ((Map<?, ?>) detailed.get(0).get("colecao")).get("idmh"));
        assertEquals(Map.of(), detailed.get(1).get("colecao"));
        assertTrue(((List<?>) detailed.get(1).get("personagens")).isEmpty());

        assertEquals(1, dao.getByColecoesAndPersonagens(null, List.of("Cleo")).size());
        assertEquals(1, dao.getByColecoesAndPersonagens(List.of("Sweet 1600"), List.of("Cleo")).size());
        assertTrue(dao.getByColecoesAndPersonagens(List.of("Other"), null).isEmpty());
        List<Map<String, Object>> filtered = dao.getByColecoesAndPersonagens(List.of("Sweet 1600"), null);
        assertEquals(List.of("Cleo", "Draculaura"), filtered.get(0).get("personagens"));
        assertEquals(List.of("Sem Personagem Associado"),
                dao.getByColecoesAndPersonagens(null, List.of()).get(1).get("personagens"));
        when(repo.findById(1)).thenReturn(Optional.of(rich));
        assertEquals(List.of("Cleo", "Draculaura"),
                dao.getPersonagensDaBoneca(1).stream().map(p -> p.get("nome")).toList());
        assertTrue(dao.getPersonagensDaBoneca(99).isEmpty());
    }

    @Test
    void gerenciaAssociacoesExclusaoComRelacoesMistasEEstimativas() throws Exception {
        BonecaJpaRepository repo = mock(BonecaJpaRepository.class);
        PersonagemJpaRepository personagens = mock(PersonagemJpaRepository.class);
        AcessorioJpaRepository acessorios = mock(AcessorioJpaRepository.class);
        OfertaJpaRepository ofertas = mock(OfertaJpaRepository.class);
        DaoBoneca dao = dao(repo, mock(ColecaoJpaRepository.class), personagens, acessorios, ofertas);

        BonecaOrm b = new BonecaOrm(1, "Draculaura", colecao, BigDecimal.ONE);
        PersonagemOrm p = new PersonagemOrm(3, "Draculaura");
        when(repo.findById(1)).thenReturn(Optional.of(b));
        when(personagens.findById(3)).thenReturn(Optional.of(p));
        dao.associarPersonagem(1, 3);
        assertTrue(b.getPersonagens().contains(p));
        dao.associarPersonagem(1, 99);
        verify(repo, times(1)).save(b);
        dao.removerAssociacoesPersonagens(1);
        assertTrue(b.getPersonagens().isEmpty());
        dao.removerAssociacoesPersonagens(99);

        AcessorioOrm a = new AcessorioOrm(7, "Bag", b, BigDecimal.ONE);
        OfertaOrm oferta = new OfertaOrm(12, BigDecimal.TEN, null, java.time.LocalDateTime.now());
        oferta.getBonecas().add(new BonecaOfertaOrm(oferta, b, BigDecimal.ONE));
        oferta.getBonecas().add(new BonecaOfertaOrm(oferta, new BonecaOrm(2, "Other", colecao, null), BigDecimal.ONE));
        oferta.getAcessorios().add(new AcessorioOfertaOrm(oferta, a, BigDecimal.ONE));
        when(acessorios.findByBoneca_Idmh(1)).thenReturn(List.of(a));
        when(ofertas.findByAcessorios_Acessorio_Idmh(7)).thenReturn(List.of(oferta));
        when(ofertas.findByBonecas_Boneca_Idmh(1)).thenReturn(List.of(oferta));
        dao.excluir(1);
        assertEquals(1, oferta.getBonecas().size());
        assertTrue(oferta.getAcessorios().isEmpty());
        verify(ofertas, times(2)).save(oferta);
        verify(acessorios).delete(a);
        verify(repo).delete(b);
        when(repo.findById(100)).thenReturn(Optional.empty());
        dao.excluir(100);
        verify(repo, never()).delete(argThat(value -> value.getIdmh() == 100));

        when(repo.findById(1)).thenReturn(Optional.of(b));
        dao.atualizarValoresEstimados(Map.of(1, 5f, 100, 8f), Map.of(1, new BigDecimal("0.4")));
        assertEquals(5.0, b.getValorEstimado().doubleValue());
        assertEquals(new BigDecimal("0.4"), b.getVariacao7Dias());
        dao.atualizarValoresEstimados(Map.of(1, 6f));
        assertEquals(6.0, b.getValorEstimado().doubleValue());
        assertEquals(new BigDecimal("0.4"), b.getVariacao7Dias());
        verify(repo, atLeastOnce()).save(b);
    }
}
