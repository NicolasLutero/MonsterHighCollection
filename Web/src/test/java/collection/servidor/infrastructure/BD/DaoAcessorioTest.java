package collection.servidor.infrastructure.BD;

import collection.servidor.infrastructure.mappers.AcessorioMapper;
import collection.servidor.infrastructure.mappers.BonecaMapper;
import collection.servidor.infrastructure.mappers.ColecaoMapper;
import collection.servidor.infrastructure.orm.*;
import collection.servidor.infrastructure.repositories.AcessorioJpaRepository;
import collection.servidor.infrastructure.repositories.BonecaJpaRepository;
import collection.servidor.infrastructure.repositories.OfertaJpaRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DaoAcessorioTest {
    private final BonecaOrm boneca = new BonecaOrm(2, "Draculaura",
            new ColecaoOrm(5, 1, "Sweet 1600", 2011), BigDecimal.TEN);

    @Test
    void criaBuscaListaDetalhaEAtualizaAcessorios() throws Exception {
        AcessorioJpaRepository repo = mock(AcessorioJpaRepository.class);
        BonecaJpaRepository bonecaRepo = mock(BonecaJpaRepository.class);
        DaoAcessorio dao = new DaoAcessorio(repo, bonecaRepo, mock(OfertaJpaRepository.class),
                new AcessorioMapper(new BonecaMapper(new ColecaoMapper())));
        when(bonecaRepo.findById(2)).thenReturn(Optional.of(boneca));
        when(repo.save(any(AcessorioOrm.class))).thenAnswer(invocation -> {
            AcessorioOrm saved = invocation.getArgument(0);
            saved.setIdmh(8);
            return saved;
        });
        assertEquals(8, dao.create("Bolsa", 2, 4.5).getIdmh());
        assertEquals(BigDecimal.valueOf(4.5), ((AcessorioOrm) org.mockito.Mockito.mockingDetails(repo)
                .getInvocations().stream().filter(i -> i.getMethod().getName().equals("save"))
                .findFirst().get().getArgument(0)).getValorEstimado());
        assertEquals(8, dao.create("Sapatos", 2).getIdmh());
        assertNull(((AcessorioOrm) org.mockito.Mockito.mockingDetails(repo).getInvocations().stream().skip(1)
                .findFirst().orElseThrow().getArgument(0))
                .getValorEstimado());

        AcessorioOrm existing = new AcessorioOrm(8, "Bolsa", boneca, BigDecimal.ONE);
        existing.setVariacao7Dias(BigDecimal.ONE);
        when(repo.findById(8)).thenReturn(Optional.of(existing));
        assertEquals("Bolsa", dao.getByIdmh(8).getNome());
        assertNull(dao.getByIdmh(99));
        when(repo.findAllByOrderByNomeAsc()).thenReturn(List.of(existing,
                new AcessorioOrm(9, "Pente", null, null)));
        assertEquals(2, dao.getAll().size());
        List<Map<String, Object>> detalhados = dao.getAllDetalhado();
        assertEquals(2, detalhados.size());
        assertEquals(1.0, ((Number) detalhados.get(0).get("valor_estimado")).doubleValue());
        assertEquals(2, ((Map<?, ?>) detalhados.get(0).get("boneca")).get("idmh"));
        assertEquals(Map.of(), detalhados.get(1).get("boneca"));
        AcessorioOrm unestimated = new AcessorioOrm(10, "Ribbon", boneca, null);
        when(repo.findByBoneca_Nome("Draculaura")).thenReturn(List.of(existing, unestimated));
        List<Map<String, Object>> porBoneca = dao.getByBonecaNome("Draculaura");
        assertEquals(2, porBoneca.get(0).get("boneca_idmh"));
        assertEquals(0.0, porBoneca.get(1).get("valor_estimado"));
        assertNull(porBoneca.get(1).get("variacao_7_dias"));
        when(repo.findByBoneca_Idmh(2)).thenReturn(List.of(
                new AcessorioOrm(11, "Zíper", boneca, null), existing));
        List<Map<String, Object>> porBonecaId = dao.getByBonecaId(2);
        assertEquals(List.of("Bolsa", "Zíper"),
                porBonecaId.stream().map(accessory -> accessory.get("nome")).toList());
        assertEquals(2, porBonecaId.get(0).get("boneca_idmh"));
        assertEquals(1.0, porBonecaId.get(0).get("valor_estimado"));
        assertEquals(1.0, porBonecaId.get(0).get("variacao_7_dias"));
        assertEquals(0.0, porBonecaId.get(1).get("valor_estimado"));

        dao.atualizar(8, "Bolsa nova", 2, 5.25);
        assertEquals("Bolsa nova", existing.getNome());
        assertEquals(BigDecimal.valueOf(5.25), existing.getValorEstimado());
        dao.atualizar(8, "Bolsa renovada", 2);
        assertEquals("Bolsa renovada", existing.getNome());
        assertEquals(BigDecimal.valueOf(5.25), existing.getValorEstimado());
        dao.atualizar(99, "Missing", 2, 1);
        when(bonecaRepo.findById(99)).thenReturn(Optional.empty());
        dao.atualizar(8, "Missing boneca", 99, 2);
        verify(repo, times(2)).save(existing);
        verify(bonecaRepo, atLeastOnce()).findById(2);
    }

    @Test
    void removeRelacoesAtualizaEstimativasEIgnoraIdsAusentes() throws Exception {
        AcessorioJpaRepository repo = mock(AcessorioJpaRepository.class);
        OfertaJpaRepository ofertasRepo = mock(OfertaJpaRepository.class);
        DaoAcessorio dao = new DaoAcessorio(repo, mock(BonecaJpaRepository.class), ofertasRepo,
                new AcessorioMapper(new BonecaMapper(new ColecaoMapper())));
        AcessorioOrm acessorio = new AcessorioOrm(8, "Bolsa", boneca, BigDecimal.ONE);
        OfertaOrm oferta = new OfertaOrm(12, BigDecimal.TEN, null, java.time.LocalDateTime.now());
        AcessorioOfertaOrm relacao = new AcessorioOfertaOrm(oferta, acessorio, BigDecimal.ONE);
        oferta.getAcessorios().add(relacao);
        when(ofertasRepo.findByAcessorios_Acessorio_Idmh(8)).thenReturn(List.of(oferta));
        dao.excluir(8);
        assertTrue(oferta.getAcessorios().isEmpty());
        verify(ofertasRepo).save(oferta);
        verify(repo).deleteById(8);

        when(repo.findById(8)).thenReturn(Optional.of(acessorio));
        when(repo.findById(9)).thenReturn(Optional.empty());
        dao.atualizarValoresEstimados(Map.of(8, 3.5f, 9, 7f));
        assertEquals(BigDecimal.valueOf(3.5), acessorio.getValorEstimado());
        dao.atualizarValoresEstimados(Map.of(8, 4f), Map.of(8, new BigDecimal("0.75")));
        assertEquals(new BigDecimal("0.75"), acessorio.getVariacao7Dias());
        verify(repo, times(2)).save(acessorio);
    }
}
