package collection.servidor.application;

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

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfertaServiceTest {

    @Mock private DaoAcessorio daoAcessorio;
    @Mock private DaoBoneca daoBoneca;
    @Mock private DaoOferta daoOferta;

    private OfertaService service;

    @BeforeEach
    void setUp() {
        service = new OfertaService(daoAcessorio, daoBoneca, daoOferta);
    }

    @Test
    void registersOfferAndAssociatesItsItems() throws Exception {
        LocalDate date = LocalDate.of(2026, 11, 16);
        when(daoOferta.create(150, date)).thenReturn(new Oferta(12, 150, 100, date));

        service.registrarOferta(150, date, List.of(3, 4), List.of(8));

        verify(daoOferta).relacionarAcessorio(12, 3);
        verify(daoOferta).relacionarAcessorio(12, 4);
        verify(daoOferta).relacionarBoneca(12, 8);
    }

    @Test
    void wrapsRegistrationDatabaseErrors() throws Exception {
        SQLException failure = new SQLException("insert failed");
        when(daoOferta.create(100, LocalDate.MIN)).thenThrow(failure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> service.registrarOferta(100, LocalDate.MIN, List.of(), List.of()));

        assertEquals("Erro ao criar ofertas.", thrown.getMessage());
        assertSame(failure, thrown.getCause());
    }

    @Test
    void mapsOffersForAnAccessoryWithAllAssociatedItemIds() throws Exception {
        LocalDate date = LocalDate.of(2026, 10, 1);
        when(daoOferta.getByAcessorio(4)).thenReturn(List.of(new Oferta(2, 50, 42, date)));
        when(daoOferta.bonecasNaOferta(2)).thenReturn(List.of(new Boneca(7, "Draculaura", null, 30)));
        when(daoOferta.acessoriosNaOferta(2)).thenReturn(List.of(new Acessorio(4, "Bolsa", null, 12)));

        Map<String, Object> result = service.consultarOfertaPorAcessorio(4).getFirst();

        assertEquals(2, result.get("idmh"));
        assertEquals(50.0, result.get("valor real"));
        assertEquals(42.0, result.get("valor previsto"));
        assertEquals(List.of(7), result.get("bonecas"));
        assertEquals(List.of(4), result.get("acessorios"));
    }

    @Test
    void mapsOffersForADollAndWrapsLookupErrors() throws Exception {
        LocalDate date = LocalDate.of(2026, 10, 2);
        when(daoOferta.getByBoneca(7)).thenReturn(List.of(new Oferta(3, 60, 55, date)));
        when(daoOferta.bonecasNaOferta(3)).thenReturn(List.of());
        when(daoOferta.acessoriosNaOferta(3)).thenReturn(List.of());
        assertEquals(List.of(), service.consultarOfertaPorBoneca(7).getFirst().get("bonecas"));

        SQLException failure = new SQLException("query failed");
        when(daoOferta.getByAcessorio(9)).thenThrow(failure);
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> service.consultarOfertaPorAcessorio(9));
        assertSame(failure, thrown.getCause());
    }
}
