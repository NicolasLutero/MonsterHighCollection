package collection.servidor.infrastructure.BD;

import collection.servidor.infrastructure.mappers.AcessorioMapper;
import collection.servidor.infrastructure.mappers.BonecaMapper;
import collection.servidor.infrastructure.mappers.OfertaMapper;
import collection.servidor.infrastructure.orm.AcessorioOfertaOrm;
import collection.servidor.infrastructure.orm.AcessorioOrm;
import collection.servidor.infrastructure.orm.BonecaOfertaOrm;
import collection.servidor.infrastructure.orm.BonecaOrm;
import collection.servidor.infrastructure.orm.ColecaoOrm;
import collection.servidor.infrastructure.orm.OfertaOrm;
import collection.servidor.infrastructure.repositories.AcessorioJpaRepository;
import collection.servidor.infrastructure.repositories.BonecaJpaRepository;
import collection.servidor.infrastructure.repositories.OfertaJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DaoOfertaPayloadTest {

    @Test
    void enviaUnidadesDuplicadasComConservacoesAlinhadas() throws Exception {
        OfertaJpaRepository ofertaRepo = mock(OfertaJpaRepository.class);
        DaoOferta dao = new DaoOferta(
                ofertaRepo,
                mock(BonecaJpaRepository.class),
                mock(AcessorioJpaRepository.class),
                mock(OfertaMapper.class),
                mock(BonecaMapper.class),
                mock(AcessorioMapper.class));

        ColecaoOrm colecao = new ColecaoOrm(12, 1, "Sweet 1600", 2011);
        BonecaOrm boneca = new BonecaOrm(3, "Draculaura", colecao, BigDecimal.valueOf(100));
        AcessorioOrm acessorio = new AcessorioOrm(6, "Bolsa", boneca, BigDecimal.valueOf(20));
        OfertaOrm oferta = new OfertaOrm(
                40, BigDecimal.valueOf(200), BigDecimal.ZERO,
                LocalDateTime.of(2026, 11, 12, 0, 0));

        BonecaOfertaOrm relacaoBoneca =
                new BonecaOfertaOrm(oferta, boneca, new BigDecimal("0.75"));
        ReflectionTestUtils.setField(relacaoBoneca, "id", 1);
        oferta.getBonecas().add(relacaoBoneca);

        AcessorioOfertaOrm primeiraUnidade =
                new AcessorioOfertaOrm(oferta, acessorio, new BigDecimal("0.25"));
        ReflectionTestUtils.setField(primeiraUnidade, "id", 2);
        oferta.getAcessorios().add(primeiraUnidade);
        AcessorioOfertaOrm segundaUnidade =
                new AcessorioOfertaOrm(oferta, acessorio, new BigDecimal("0.90"));
        ReflectionTestUtils.setField(segundaUnidade, "id", 3);
        oferta.getAcessorios().add(segundaUnidade);

        when(ofertaRepo.findAllByOrderByDataAscIdmhAsc()).thenReturn(List.of(oferta));

        Map<String, Object> payload = dao.montarBodyRequisicao();
        Map<String, Object> dadosOferta = (Map<String, Object>) payload.get("40");

        assertEquals(List.of("B(3)", "A(6)", "A(6)"), dadosOferta.get("itens"));
        assertEquals(List.of(0.75, 0.25, 0.9), dadosOferta.get("conservacoes"));
    }
}
