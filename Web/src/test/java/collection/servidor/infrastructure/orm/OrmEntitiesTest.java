package collection.servidor.infrastructure.orm;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class OrmEntitiesTest {

    @Test
    void acessorioOrmSupportsConstructorsAndProperties() {
        BonecaOrm boneca = new BonecaOrm();
        BigDecimal valor = new BigDecimal("25.50");
        AcessorioOrm acessorio = new AcessorioOrm(1, "Bolsa", boneca, valor);
        assertEquals(1, acessorio.getIdmh());
        assertEquals("Bolsa", acessorio.getNome());
        assertSame(boneca, acessorio.getBoneca());
        assertEquals(valor, acessorio.getValorEstimado());
        assertEquals(null, acessorio.getVariacao7Dias());

        acessorio.setIdmh(2);
        acessorio.setNome("Sapato");
        acessorio.setBoneca(null);
        acessorio.setValorEstimado(BigDecimal.TEN);
        acessorio.setVariacao7Dias(BigDecimal.ONE);
        assertEquals(2, acessorio.getIdmh());
        assertEquals("Sapato", acessorio.getNome());
        assertEquals(null, acessorio.getBoneca());
        assertEquals(BigDecimal.TEN, acessorio.getValorEstimado());
        assertEquals(BigDecimal.ONE, acessorio.getVariacao7Dias());
    }

    @Test
    void acessorioOfertaOrmSupportsConstructorsAndProperties() {
        OfertaOrm oferta = new OfertaOrm();
        AcessorioOrm acessorio = new AcessorioOrm();
        BigDecimal conservacao = new BigDecimal("0.95000");
        AcessorioOfertaOrm item = new AcessorioOfertaOrm(oferta, acessorio, conservacao);
        assertEquals(null, item.getId());
        assertSame(oferta, item.getOferta());
        assertSame(acessorio, item.getAcessorio());
        assertEquals(conservacao, item.getConservacao());

        item.setOferta(null);
        item.setAcessorio(null);
        item.setConservacao(BigDecimal.ONE);
        assertEquals(null, item.getOferta());
        assertEquals(null, item.getAcessorio());
        assertEquals(BigDecimal.ONE, item.getConservacao());
        assertNotNull(new AcessorioOfertaOrm());
    }

    @Test
    void bonecaOrmSupportsConstructorsPropertiesAndInitializedCollection() {
        ColecaoOrm colecao = new ColecaoOrm();
        BigDecimal valor = new BigDecimal("80.00");
        BonecaOrm boneca = new BonecaOrm(3, "Draculaura", colecao, valor);
        assertEquals(3, boneca.getIdmh());
        assertEquals("Draculaura", boneca.getNome());
        assertSame(colecao, boneca.getColecao());
        assertEquals(valor, boneca.getValorEstimado());
        assertEquals(null, boneca.getVariacao7Dias());
        assertNotNull(boneca.getPersonagens());

        boneca.setIdmh(4);
        boneca.setNome("Frankie");
        boneca.setColecao(null);
        boneca.setValorEstimado(BigDecimal.TEN);
        boneca.setVariacao7Dias(BigDecimal.ONE);
        Set<PersonagemOrm> personagens = new HashSet<>();
        boneca.setPersonagens(personagens);
        assertEquals(4, boneca.getIdmh());
        assertEquals("Frankie", boneca.getNome());
        assertEquals(null, boneca.getColecao());
        assertEquals(BigDecimal.TEN, boneca.getValorEstimado());
        assertEquals(BigDecimal.ONE, boneca.getVariacao7Dias());
        assertSame(personagens, boneca.getPersonagens());
        assertNotNull(new BonecaOrm());
    }

    @Test
    void bonecaOfertaOrmSupportsConstructorsAndProperties() {
        OfertaOrm oferta = new OfertaOrm();
        BonecaOrm boneca = new BonecaOrm();
        BigDecimal conservacao = new BigDecimal("0.87500");
        BonecaOfertaOrm item = new BonecaOfertaOrm(oferta, boneca, conservacao);
        assertEquals(null, item.getId());
        assertSame(oferta, item.getOferta());
        assertSame(boneca, item.getBoneca());
        assertEquals(conservacao, item.getConservacao());

        item.setOferta(null);
        item.setBoneca(null);
        item.setConservacao(BigDecimal.ZERO);
        assertEquals(null, item.getOferta());
        assertEquals(null, item.getBoneca());
        assertEquals(BigDecimal.ZERO, item.getConservacao());
        assertNotNull(new BonecaOfertaOrm());
    }

    @Test
    void colecaoOrmSupportsConstructorsPropertiesAndInitializedCollection() {
        ColecaoOrm colecao = new ColecaoOrm(5, 1, "Sweet 1600", 2011);
        assertEquals(5, colecao.getIdmh());
        assertEquals(1, colecao.getGeracao());
        assertEquals("Sweet 1600", colecao.getNome());
        assertEquals(2011, colecao.getAno());
        assertNotNull(colecao.getObras());

        colecao.setIdmh(6);
        colecao.setGeracao(2);
        colecao.setNome("Ghouls Rule");
        colecao.setAno(2012);
        Set<ObraOrm> obras = new HashSet<>();
        colecao.setObras(obras);
        assertEquals(6, colecao.getIdmh());
        assertEquals(2, colecao.getGeracao());
        assertEquals("Ghouls Rule", colecao.getNome());
        assertEquals(2012, colecao.getAno());
        assertSame(obras, colecao.getObras());
        assertNotNull(new ColecaoOrm());
    }

    @Test
    void obraOrmSupportsConstructorsPropertiesAndInitializedCollection() {
        ObraOrm obra = new ObraOrm(7, "Fright On!", 2011);
        assertEquals(7, obra.getIdmh());
        assertEquals("Fright On!", obra.getTitulo());
        assertEquals(2011, obra.getAno());
        assertNotNull(obra.getColecoes());

        obra.setIdmh(8);
        obra.setTitulo("Ghouls Rule");
        obra.setAno(2012);
        Set<ColecaoOrm> colecoes = new HashSet<>();
        obra.setColecoes(colecoes);
        assertEquals(8, obra.getIdmh());
        assertEquals("Ghouls Rule", obra.getTitulo());
        assertEquals(2012, obra.getAno());
        assertSame(colecoes, obra.getColecoes());
        assertNotNull(new ObraOrm());
    }

    @Test
    void ofertaOrmSupportsConstructorsPropertiesAndInitializedCollections() {
        BigDecimal valor = new BigDecimal("120.00");
        BigDecimal previsto = new BigDecimal("130.00");
        LocalDateTime data = LocalDateTime.of(2026, 11, 16, 10, 30);
        OfertaOrm oferta = new OfertaOrm(9, valor, previsto, data);
        assertEquals(9, oferta.getIdmh());
        assertEquals(valor, oferta.getValor());
        assertEquals(previsto, oferta.getValorPrevisto());
        assertEquals(data, oferta.getData());
        assertEquals(null, oferta.getVariacao7Dias());
        assertNotNull(oferta.getBonecas());
        assertNotNull(oferta.getAcessorios());

        oferta.setIdmh(10);
        oferta.setValor(BigDecimal.TEN);
        oferta.setValorPrevisto(BigDecimal.ONE);
        oferta.setVariacao7Dias(BigDecimal.ZERO);
        oferta.setData(data.plusDays(1));
        Set<BonecaOfertaOrm> bonecas = new HashSet<>();
        Set<AcessorioOfertaOrm> acessorios = new HashSet<>();
        oferta.setBonecas(bonecas);
        oferta.setAcessorios(acessorios);
        assertEquals(10, oferta.getIdmh());
        assertEquals(BigDecimal.TEN, oferta.getValor());
        assertEquals(BigDecimal.ONE, oferta.getValorPrevisto());
        assertEquals(BigDecimal.ZERO, oferta.getVariacao7Dias());
        assertEquals(data.plusDays(1), oferta.getData());
        assertSame(bonecas, oferta.getBonecas());
        assertSame(acessorios, oferta.getAcessorios());
        assertNotNull(new OfertaOrm());
    }

    @Test
    void personagemOrmSupportsConstructorsPropertiesAndInitializedCollection() {
        PersonagemOrm personagem = new PersonagemOrm(11, "Clawdeen");
        assertEquals(11, personagem.getIdmh());
        assertEquals("Clawdeen", personagem.getNome());
        assertNotNull(personagem.getBonecas());

        personagem.setIdmh(12);
        personagem.setNome("Lagoona");
        Set<BonecaOrm> bonecas = new HashSet<>();
        personagem.setBonecas(bonecas);
        assertEquals(12, personagem.getIdmh());
        assertEquals("Lagoona", personagem.getNome());
        assertSame(bonecas, personagem.getBonecas());
        assertNotNull(new PersonagemOrm());
    }
}
