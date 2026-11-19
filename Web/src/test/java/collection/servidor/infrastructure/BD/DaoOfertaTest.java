package collection.servidor.infrastructure.BD;

import collection.servidor.infrastructure.mappers.*;
import collection.servidor.infrastructure.orm.*;
import collection.servidor.infrastructure.repositories.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DaoOfertaTest {
    private final ColecaoOrm colecao = new ColecaoOrm(5, 2, "Frightfully Tall", 2013);
    private final BonecaOrm boneca = new BonecaOrm(3, "Clawdeen", colecao, new BigDecimal("20"));
    private final AcessorioOrm acessorio = new AcessorioOrm(6, "Shoes", boneca, new BigDecimal("10"));
    private final OfertaMapper ofertaMapper = new OfertaMapper();
    private final BonecaMapper bonecaMapper = new BonecaMapper(new ColecaoMapper());
    private final AcessorioMapper acessorioMapper = new AcessorioMapper(bonecaMapper);

    private DaoOferta dao(OfertaJpaRepository ofertas, BonecaJpaRepository bonecas,
                          AcessorioJpaRepository acessorios) {
        return new DaoOferta(ofertas, bonecas, acessorios, ofertaMapper, bonecaMapper, acessorioMapper);
    }

    @Test
    void crudRelacoesEListagensMapeiamResultados() throws Exception {
        OfertaJpaRepository repo = mock(OfertaJpaRepository.class);
        BonecaJpaRepository dolls = mock(BonecaJpaRepository.class);
        AcessorioJpaRepository accessories = mock(AcessorioJpaRepository.class);
        DaoOferta dao = dao(repo, dolls, accessories);
        when(repo.save(any(OfertaOrm.class))).thenAnswer(invocation -> {
            OfertaOrm saved = invocation.getArgument(0);
            saved.setIdmh(10);
            return saved;
        });
        assertEquals(10, dao.create(25, LocalDate.of(2026, 1, 2)).getIdmh());
        OfertaOrm first = (OfertaOrm) mockingDetails(repo).getInvocations().stream()
                .findFirst().orElseThrow().getArgument(0);
        assertNull(first.getValorPrevisto());
        assertEquals(LocalDate.of(2026, 1, 2).atStartOfDay(), first.getData());
        assertEquals(10, dao.create(30, LocalDate.of(2026, 2, 3), 28).getIdmh());
        assertEquals(BigDecimal.valueOf(28.0),
                ((OfertaOrm) mockingDetails(repo).getInvocations().stream().skip(1)
                        .findFirst().orElseThrow().getArgument(0)).getValorPrevisto());

        OfertaOrm oferta = new OfertaOrm(10, BigDecimal.TEN, BigDecimal.ONE,
                LocalDate.of(2026, 1, 2).atStartOfDay());
        oferta.getBonecas().add(new BonecaOfertaOrm(oferta, boneca, new BigDecimal("0.8")));
        oferta.getAcessorios().add(new AcessorioOfertaOrm(oferta, acessorio, new BigDecimal("0.5")));
        when(repo.findById(10)).thenReturn(Optional.of(oferta));
        assertEquals(10, dao.getByIdmh(10).getIdmh());
        assertNull(dao.getByIdmh(99));
        when(repo.findAllByOrderByDataDescIdmhDesc()).thenReturn(List.of(oferta));
        assertEquals(1, dao.getAll().size());
        List<Map<String, Object>> details = dao.getAllDetalhado();
        assertEquals("2026-01-02", details.get(0).get("data"));
        assertEquals(3, ((Map<?, ?>) ((List<?>) details.get(0).get("bonecas")).get(0)).get("idmh"));
        assertEquals(6, ((Map<?, ?>) ((List<?>) details.get(0).get("acessorios")).get(0)).get("idmh"));
        Map<Integer, Map<String, Object>> detailedItems = dao.getItensDetalhadosPorOferta();
        Map<String, Object> item = detailedItems.get(10);
        Map<?, ?> detailedAccessory = (Map<?, ?>) ((List<?>) item.get("acessorios")).get(0);
        Map<?, ?> detailedDoll = (Map<?, ?>) detailedAccessory.get("boneca");
        assertEquals("Frightfully Tall", ((Map<?, ?>) detailedDoll.get("linha")).get("nome"));

        when(repo.findByAcessorios_Acessorio_Idmh(6)).thenReturn(List.of(oferta));
        when(repo.findByBonecas_Boneca_Idmh(3)).thenReturn(List.of(oferta));
        assertEquals(1, dao.getByAcessorio(6).size());
        assertEquals(1, dao.getByBoneca(3).size());
        assertEquals(1, dao.bonecasNaOferta(10).size());
        assertEquals(1, dao.acessoriosNaOferta(10).size());
        assertEquals(3, ((Map<?, ?>) dao.bonecasComConservacaoNaOferta(10).get(0)).get("idmh"));
        assertEquals(6, ((Map<?, ?>) dao.acessoriosComConservacaoNaOferta(10).get(0)).get("idmh"));
        assertTrue(dao.bonecasNaOferta(99).isEmpty());
        assertTrue(dao.acessoriosNaOferta(99).isEmpty());
        assertTrue(dao.bonecasComConservacaoNaOferta(99).isEmpty());
        assertTrue(dao.acessoriosComConservacaoNaOferta(99).isEmpty());

        dao.atualizar(10, 40, 35.0, LocalDate.of(2026, 3, 4));
        assertEquals(0, oferta.getValor().compareTo(BigDecimal.valueOf(40)));
        assertEquals(0, oferta.getValorPrevisto().compareTo(BigDecimal.valueOf(35)));
        assertEquals(LocalDate.of(2026, 3, 4).atStartOfDay(), oferta.getData());
        dao.atualizar(10, 42, null, LocalDate.of(2026, 4, 5));
        assertNull(oferta.getValorPrevisto());
        dao.atualizar(99, 1, 1.0, LocalDate.now());

        when(dolls.findById(3)).thenReturn(Optional.of(boneca));
        when(accessories.findById(6)).thenReturn(Optional.of(acessorio));
        dao.relacionarBoneca(10, 3);
        dao.relacionarBoneca(10, 3, new BigDecimal("0.25"));
        dao.relacionarAcessorio(10, 6);
        dao.relacionarAcessorio(10, 6, new BigDecimal("0.4"));
        assertEquals(3, oferta.getBonecas().size());
        assertEquals(3, oferta.getAcessorios().size());
        assertTrue(oferta.getBonecas().stream().filter(r -> r.getId() == null)
                .anyMatch(r -> BigDecimal.ONE.equals(r.getConservacao())));
        dao.relacionarBoneca(10, 99);
        dao.relacionarAcessorio(99, 6);
        dao.removerAssociacoesBonecas(10);
        dao.removerAssociacoesAcessorios(10);
        assertTrue(oferta.getBonecas().isEmpty());
        assertTrue(oferta.getAcessorios().isEmpty());
        dao.removerAssociacoesBonecas(99);
        dao.removerAssociacoesAcessorios(99);
        dao.excluir(10);
        verify(repo).delete(oferta);
        assertTrue(oferta.getBonecas().isEmpty());
        when(repo.findById(99)).thenReturn(Optional.empty());
        dao.excluir(99);
        verify(repo, never()).delete(argThat(o -> o.getIdmh() == 99));
    }

    @Test
    void estimaValorEVariacaoComRelacoesMistasEVariacaoIncompleta() throws Exception {
        OfertaJpaRepository repo = mock(OfertaJpaRepository.class);
        DaoOferta dao = dao(repo, mock(BonecaJpaRepository.class), mock(AcessorioJpaRepository.class));
        BonecaOrm doll = new BonecaOrm(1, "Doll", colecao, new BigDecimal("100"));
        doll.setVariacao7Dias(new BigDecimal("10"));
        AcessorioOrm accessory = new AcessorioOrm(2, "Accessory", doll, new BigDecimal("20"));
        accessory.setVariacao7Dias(new BigDecimal("-2"));
        OfertaOrm complete = new OfertaOrm(1, BigDecimal.ZERO, null, LocalDateTime.now());
        complete.getBonecas().add(new BonecaOfertaOrm(complete, doll, new BigDecimal("0.5")));
        complete.getAcessorios().add(new AcessorioOfertaOrm(complete, accessory, new BigDecimal("0.25")));
        BonecaOrm noEstimate = new BonecaOrm(4, "No estimate", colecao, null);
        noEstimate.setVariacao7Dias(BigDecimal.ONE);
        AcessorioOrm noVariation = new AcessorioOrm(5, "No variation", doll, BigDecimal.TEN);
        OfertaOrm incomplete = new OfertaOrm(2, BigDecimal.ZERO, null, LocalDateTime.now());
        incomplete.getBonecas().add(new BonecaOfertaOrm(incomplete, noEstimate, BigDecimal.ONE));
        incomplete.getAcessorios().add(new AcessorioOfertaOrm(incomplete, noVariation, BigDecimal.ONE));
        incomplete.getAcessorios().add(new AcessorioOfertaOrm(incomplete,
                new AcessorioOrm(6, "Unestimated", doll, null), new BigDecimal("0.5")));
        when(repo.findAll()).thenReturn(List.of(complete, incomplete));
        dao.atualizarValoresPrevistosPelosItens();
        assertEquals(new BigDecimal("55.00"), complete.getValorPrevisto());
        assertEquals(new BigDecimal("4.50"), complete.getVariacao7Dias());
        assertEquals(BigDecimal.TEN, incomplete.getValorPrevisto());
        assertNull(incomplete.getVariacao7Dias());
        verify(repo).save(complete);
        verify(repo).save(incomplete);
    }
}
