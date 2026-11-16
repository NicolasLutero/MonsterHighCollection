package collection.servidor.application.crud;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfertaCrudServiceTest {

    @Mock
    private DaoOferta daoOferta;

    @Mock
    private DaoBoneca daoBoneca;

    @Mock
    private DaoAcessorio daoAcessorio;

    private OfertaCrudService service;

    @BeforeEach
    void setUp() {
        service = new OfertaCrudService(daoOferta, daoBoneca, daoAcessorio);
    }

    @Test
    void salvarPermiteUnidadesRepetidasComConservacoesIndependentes() throws Exception {
        LocalDate data = LocalDate.of(2026, 11, 9);
        when(daoBoneca.getByIdmh(7)).thenReturn(new Boneca(7, "Draculaura", null, 100));
        when(daoAcessorio.getByIdmh(4)).thenReturn(new Acessorio(4, "Bolsa", null, 20));
        when(daoOferta.create(150, data, 135)).thenReturn(new Oferta(12, 150, 135, data));
        when(daoOferta.bonecasComConservacaoNaOferta(12)).thenReturn(List.of());
        when(daoOferta.acessoriosComConservacaoNaOferta(12)).thenReturn(List.of());

        OfertaCrudService.OfertaCrudForm form = new OfertaCrudService.OfertaCrudForm(
                null,
                150.0,
                data,
                List.of(new OfertaCrudService.ItemOfertaForm(7, 0.5),
                        new OfertaCrudService.ItemOfertaForm(7, 0.75)),
                List.of(new OfertaCrudService.ItemOfertaForm(4, 0.5)));

        Map<String, Object> resultado = service.salvar(form);

        assertEquals(12, resultado.get("idmh"));
        verify(daoOferta).create(150, data, 135);
        verify(daoOferta).relacionarBoneca(12, 7, BigDecimal.valueOf(0.5));
        verify(daoOferta).relacionarBoneca(12, 7, BigDecimal.valueOf(0.75));
        verify(daoOferta).relacionarAcessorio(12, 4, BigDecimal.valueOf(0.5));
    }

    @Test
    void salvarRejeitaConservacaoForaDoIntervalo() {
        OfertaCrudService.OfertaCrudForm form = new OfertaCrudService.OfertaCrudForm(
                null,
                50.0,
                LocalDate.of(2026, 11, 9),
                List.of(new OfertaCrudService.ItemOfertaForm(7, 1.01)),
                List.of());

        assertThrows(IllegalArgumentException.class, () -> service.salvar(form));
        verifyNoInteractions(daoOferta);
    }

    @Test
    void estimarSomaCadaUnidadePonderadaPelaConservacao() throws Exception {
        when(daoBoneca.getByIdmh(7)).thenReturn(new Boneca(7, "Draculaura", null, 100));
        when(daoAcessorio.getByIdmh(4)).thenReturn(new Acessorio(4, "Bolsa", null, 20));

        BigDecimal resultado = service.estimar(new OfertaCrudService.OfertaEstimativaForm(
                List.of(new OfertaCrudService.ItemOfertaForm(7, 0.8)),
                List.of(new OfertaCrudService.ItemOfertaForm(4, 0.4),
                        new OfertaCrudService.ItemOfertaForm(4, 0.9))));

        assertEquals(new BigDecimal("106.00"), resultado);
        verifyNoInteractions(daoOferta);
    }

    @Test
    void salvarCalculaEstimativaDosItensComOsValoresAtuais() throws Exception {
        LocalDate data = LocalDate.of(2026, 11, 15);
        when(daoBoneca.getByIdmh(7)).thenReturn(new Boneca(7, "Draculaura", null, 100));
        when(daoOferta.create(150, data, 100)).thenReturn(new Oferta(12, 150, 100, data));
        when(daoOferta.bonecasComConservacaoNaOferta(12)).thenReturn(List.of());
        when(daoOferta.acessoriosComConservacaoNaOferta(12)).thenReturn(List.of());
        OfertaCrudService.OfertaCrudForm form = new OfertaCrudService.OfertaCrudForm(
                null,
                150.0,
                data,
                List.of(new OfertaCrudService.ItemOfertaForm(7, 1.0)),
                List.of());

        service.salvar(form);

        verify(daoOferta).create(150, data, 100);
    }
}
