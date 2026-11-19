package collection.servidor.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class DomainModelsTest {

    @Test
    void acessorioKeepsConstructorValuesAndDefaultsVariation() {
        Boneca boneca = new Boneca(1, "Draculaura", null, 120.0);
        Acessorio standard = new Acessorio(2, "Bolsa", boneca, 30.5);
        Acessorio varied = new Acessorio(3, "Sapato", boneca, 15.0, 2.5);

        assertEquals(2, standard.getIdmh());
        assertEquals("Bolsa", standard.getNome());
        assertSame(boneca, standard.getBoneca());
        assertEquals(30.5, standard.getValorEstimado());
        assertNull(standard.getVariacao7Dias());
        assertEquals(3, varied.getIdmh());
        assertEquals("Sapato", varied.getNome());
        assertSame(boneca, varied.getBoneca());
        assertEquals(15.0, varied.getValorEstimado());
        assertEquals(2.5, varied.getVariacao7Dias());
    }

    @Test
    void bonecaKeepsConstructorValuesAndDefaultsVariation() {
        Colecao colecao = new Colecao(4, "1", "Sweet 1600", 2011);
        Boneca standard = new Boneca(1, "Draculaura", colecao, 120.0);
        Boneca varied = new Boneca(2, "Frankie", colecao, 90.0, -4.0);

        assertEquals(1, standard.getIdmh());
        assertEquals("Draculaura", standard.getNome());
        assertSame(colecao, standard.getColecao());
        assertEquals(120.0, standard.getValorEstimado());
        assertNull(standard.getVariacao7Dias());
        assertEquals(2, varied.getIdmh());
        assertEquals("Frankie", varied.getNome());
        assertSame(colecao, varied.getColecao());
        assertEquals(90.0, varied.getValorEstimado());
        assertEquals(-4.0, varied.getVariacao7Dias());
    }

    @Test
    void colecaoKeepsConstructorValues() {
        Colecao colecao = new Colecao(7, "2", "Ghouls Rule", 2012);

        assertEquals(7, colecao.getIdmh());
        assertEquals("2", colecao.getGeracao());
        assertEquals("Ghouls Rule", colecao.getNome());
        assertEquals(2012, colecao.getAno());
    }

    @Test
    void obraKeepsConstructorValues() {
        Obra obra = new Obra(5, "Fright On!", 2011);

        assertEquals(5, obra.getIdmh());
        assertEquals("Fright On!", obra.getTitulo());
        assertEquals(2011, obra.getAno());
    }

    @Test
    void ofertaKeepsConstructorValuesAndDefaultsVariation() {
        LocalDate data = LocalDate.of(2026, 11, 16);
        Oferta standard = new Oferta(8, 100.0, 110.0, data);
        Oferta varied = new Oferta(9, 80.0, 75.0, data, -3.0);

        assertEquals(8, standard.getIdmh());
        assertEquals(100.0, standard.getValor());
        assertEquals(110.0, standard.getValorPrevisto());
        assertEquals(data, standard.getData());
        assertNull(standard.getVariacao7Dias());
        assertEquals(9, varied.getIdmh());
        assertEquals(80.0, varied.getValor());
        assertEquals(75.0, varied.getValorPrevisto());
        assertEquals(data, varied.getData());
        assertEquals(-3.0, varied.getVariacao7Dias());
    }

    @Test
    void personagemKeepsConstructorValues() {
        Personagem personagem = new Personagem(6, "Clawdeen Wolf");

        assertEquals(6, personagem.getIdhm());
        assertEquals("Clawdeen Wolf", personagem.getNome());
    }
}
