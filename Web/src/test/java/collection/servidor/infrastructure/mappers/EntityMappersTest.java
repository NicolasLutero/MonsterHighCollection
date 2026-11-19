package collection.servidor.infrastructure.mappers;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Colecao;
import collection.servidor.domain.Obra;
import collection.servidor.domain.Oferta;
import collection.servidor.domain.Personagem;
import collection.servidor.infrastructure.orm.AcessorioOrm;
import collection.servidor.infrastructure.orm.BonecaOrm;
import collection.servidor.infrastructure.orm.ColecaoOrm;
import collection.servidor.infrastructure.orm.ObraOrm;
import collection.servidor.infrastructure.orm.OfertaOrm;
import collection.servidor.infrastructure.orm.PersonagemOrm;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EntityMappersTest {

    private final ColecaoMapper colecaoMapper = new ColecaoMapper();
    private final BonecaMapper bonecaMapper = new BonecaMapper(colecaoMapper);
    private final AcessorioMapper acessorioMapper = new AcessorioMapper(bonecaMapper);
    private final ObraMapper obraMapper = new ObraMapper();
    private final OfertaMapper ofertaMapper = new OfertaMapper();
    private final PersonagemMapper personagemMapper = new PersonagemMapper();

    @Test
    void mapsColecaoBetweenOrmAndDomainIncludingNulls() {
        assertNull(colecaoMapper.toDomain(null));
        assertNull(colecaoMapper.toOrm(null));

        Colecao domain = colecaoMapper.toDomain(new ColecaoOrm(4, 2, "Ghouls Rule", 2012));
        assertEquals(4, domain.getIdmh());
        assertEquals("2", domain.getGeracao());
        assertEquals("Ghouls Rule", domain.getNome());
        assertEquals(2012, domain.getAno());

        ColecaoOrm orm = colecaoMapper.toOrm(new Colecao(0, "3", "Frights, Camera, Action!", 2014));
        assertNull(orm.getIdmh());
        assertEquals(3, orm.getGeracao());
        assertEquals("Frights, Camera, Action!", orm.getNome());
        assertEquals(2014, orm.getAno());

        ColecaoOrm identified = colecaoMapper.toOrm(new Colecao(9, "1", "Sweet 1600", 2011));
        assertEquals(9, identified.getIdmh());
        assertEquals("null", colecaoMapper.toDomain(
                new ColecaoOrm(1, null, null, 2011)).getGeracao());
    }

    @Test
    void mapsObraBetweenOrmAndDomainIncludingNulls() {
        assertNull(obraMapper.toDomain(null));
        assertNull(obraMapper.toOrm(null));

        Obra domain = obraMapper.toDomain(new ObraOrm(2, "Fright On!", 2011));
        assertEquals(2, domain.getIdmh());
        assertEquals("Fright On!", domain.getTitulo());
        assertEquals(2011, domain.getAno());

        ObraOrm orm = obraMapper.toOrm(new Obra(0, "Ghouls Rule", 2012));
        assertNull(orm.getIdmh());
        assertEquals("Ghouls Rule", orm.getTitulo());
        assertEquals(2012, orm.getAno());
        assertEquals(6, obraMapper.toOrm(new Obra(6, "Boo York", 2015)).getIdmh());
    }

    @Test
    void mapsPersonagemBetweenOrmAndDomainIncludingNulls() {
        assertNull(personagemMapper.toDomain(null));
        assertNull(personagemMapper.toOrm(null));

        Personagem domain = personagemMapper.toDomain(new PersonagemOrm(3, "Clawdeen"));
        assertEquals(3, domain.getIdhm());
        assertEquals("Clawdeen", domain.getNome());

        PersonagemOrm orm = personagemMapper.toOrm(new Personagem(0, "Lagoona"));
        assertNull(orm.getIdmh());
        assertEquals("Lagoona", orm.getNome());
        assertEquals(7, personagemMapper.toOrm(new Personagem(7, "Draculaura")).getIdmh());
    }

    @Test
    void mapsBonecaAndNestedColecaoBetweenOrmAndDomainIncludingNulls() {
        assertNull(bonecaMapper.toDomain(null));
        assertNull(bonecaMapper.toOrm(null));

        ColecaoOrm colecao = new ColecaoOrm(5, 1, "Sweet 1600", 2011);
        BonecaOrm orm = new BonecaOrm(2, "Draculaura", colecao, new BigDecimal("125.50"));
        orm.setVariacao7Dias(new BigDecimal("10.25"));
        Boneca domain = bonecaMapper.toDomain(orm);
        assertEquals(2, domain.getIdmh());
        assertEquals("Draculaura", domain.getNome());
        assertEquals(5, domain.getColecao().getIdmh());
        assertEquals("1", domain.getColecao().getGeracao());
        assertEquals(125.5, domain.getValorEstimado());
        assertEquals(10.25, domain.getVariacao7Dias());

        Boneca defaults = bonecaMapper.toDomain(new BonecaOrm(0, "Unknown", null, null));
        assertNull(defaults.getColecao());
        assertEquals(0.0, defaults.getValorEstimado());
        assertNull(defaults.getVariacao7Dias());

        BonecaOrm mapped = bonecaMapper.toOrm(
                new Boneca(0, "Frankie", new Colecao(8, "2", "Ghouls Rule", 2012), 80.0));
        assertNull(mapped.getIdmh());
        assertEquals("Frankie", mapped.getNome());
        assertEquals(8, mapped.getColecao().getIdmh());
        assertEquals(2, mapped.getColecao().getGeracao());
        assertEquals(new BigDecimal("80.0"), mapped.getValorEstimado());
        assertEquals(9, bonecaMapper.toOrm(new Boneca(
                9, "Clawdeen", new Colecao(1, "1", "First Wave", 2010), 90.0)).getIdmh());
    }

    @Test
    void mapsAcessorioAndNestedBonecaBetweenOrmAndDomainIncludingNulls() {
        assertNull(acessorioMapper.toDomain(null));
        assertNull(acessorioMapper.toOrm(null));

        BonecaOrm bonecaOrm = new BonecaOrm(
                4, "Draculaura", new ColecaoOrm(6, 1, "Sweet 1600", 2011), new BigDecimal("100.00"));
        AcessorioOrm orm = new AcessorioOrm(
                3, "Bolsa", bonecaOrm, new BigDecimal("20.75"));
        orm.setVariacao7Dias(new BigDecimal("-1.25"));
        Acessorio domain = acessorioMapper.toDomain(orm);
        assertEquals(3, domain.getIdmh());
        assertEquals("Bolsa", domain.getNome());
        assertEquals(4, domain.getBoneca().getIdmh());
        assertEquals(20.75, domain.getValorEstimado());
        assertEquals(-1.25, domain.getVariacao7Dias());

        Acessorio defaults = acessorioMapper.toDomain(new AcessorioOrm(0, "Unknown", null, null));
        assertNull(defaults.getBoneca());
        assertEquals(0.0, defaults.getValorEstimado());
        assertNull(defaults.getVariacao7Dias());

        AcessorioOrm mapped = acessorioMapper.toOrm(new Acessorio(
                0, "Shoes", new Boneca(7, "Frankie", new Colecao(8, "2", "Ghouls Rule", 2012), 85.0),
                15.0));
        assertNull(mapped.getIdmh());
        assertEquals("Shoes", mapped.getNome());
        assertEquals(7, mapped.getBoneca().getIdmh());
        assertEquals(new BigDecimal("15.0"), mapped.getValorEstimado());
        assertEquals(11, acessorioMapper.toOrm(new Acessorio(
                11, "Bag", new Boneca(3, "Lagoona", new Colecao(2, "1", "First Wave", 2010), 60.0),
                12.0)).getIdmh());
    }

    @Test
    void mapsOfertaBetweenOrmAndDomainIncludingNullableValues() {
        assertNull(ofertaMapper.toDomain(null));
        assertNull(ofertaMapper.toOrm(null));

        LocalDateTime dateTime = LocalDateTime.of(2026, 11, 16, 14, 30);
        OfertaOrm orm = new OfertaOrm(12, new BigDecimal("45.50"),
                new BigDecimal("50.00"), dateTime);
        orm.setVariacao7Dias(new BigDecimal("4.25"));
        Oferta domain = ofertaMapper.toDomain(orm);
        assertEquals(12, domain.getIdmh());
        assertEquals(45.5, domain.getValor());
        assertEquals(50.0, domain.getValorPrevisto());
        assertEquals(LocalDate.of(2026, 11, 16), domain.getData());
        assertEquals(4.25, domain.getVariacao7Dias());

        Oferta defaults = ofertaMapper.toDomain(new OfertaOrm(0, null, null, dateTime));
        assertEquals(0.0, defaults.getValor());
        assertEquals(0.0, defaults.getValorPrevisto());
        assertNull(defaults.getVariacao7Dias());

        OfertaOrm mapped = ofertaMapper.toOrm(
                new Oferta(0, 20.25, 30.75, LocalDate.of(2026, 11, 15)));
        assertNull(mapped.getIdmh());
        assertEquals(new BigDecimal("20.25"), mapped.getValor());
        assertEquals(new BigDecimal("30.75"), mapped.getValorPrevisto());
        assertEquals(LocalDate.of(2026, 11, 15).atStartOfDay(), mapped.getData());
        assertEquals(13, ofertaMapper.toOrm(
                new Oferta(13, 1.0, 2.0, LocalDate.of(2026, 11, 14))).getIdmh());
    }
}
