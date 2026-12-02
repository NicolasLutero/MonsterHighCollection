package collection.servidor.application;

import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoColecao;
import collection.servidor.infrastructure.BD.DaoObra;
import collection.servidor.infrastructure.BD.DaoOferta;
import collection.servidor.infrastructure.BD.DaoPersonagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {

    @Mock private DaoAcessorio daoAcessorio;
    @Mock private DaoBoneca daoBoneca;
    @Mock private DaoOferta daoOferta;
    @Mock private DaoColecao daoColecao;
    @Mock private DaoObra daoObra;
    @Mock private DaoPersonagem daoPersonagem;

    private ConsultaService service;

    @BeforeEach
    void setUp() {
        service = new ConsultaService(
                daoAcessorio, daoBoneca, daoOferta, daoColecao, daoObra, daoPersonagem);
    }

    @Test
    void delegatesAllLookupOptionsToTheirDaos() throws Exception {
        when(daoColecao.getAnosColecoes()).thenReturn(List.of(2020));
        when(daoObra.getAllNome()).thenReturn(List.of("Filme"));
        when(daoObra.getByColecaoNosAnos(List.of(2020))).thenReturn(List.of("Série"));
        when(daoColecao.getAllNome()).thenReturn(List.of("Ghouls"));
        when(daoColecao.getByObras(List.of("Filme"))).thenReturn(List.of("Sweet 1600"));
        when(daoPersonagem.getAllNome()).thenReturn(List.of("Draculaura"));
        when(daoPersonagem.getByColecoes(List.of("Sweet 1600"))).thenReturn(List.of("Frankie"));
        when(daoBoneca.getByColecoesAndPersonagens(List.of("Sweet 1600"), List.of("Frankie")))
                .thenReturn(List.of(Map.of("idmh", 1)));
        when(daoAcessorio.getByBonecaNome("Draculaura")).thenReturn(List.of(Map.of("idmh", 2)));
        when(daoAcessorio.getByBonecaId(1)).thenReturn(List.of(Map.of("idmh", 3)));

        assertEquals(List.of(2020), service.listarAnos());
        assertEquals(List.of("Filme"), service.listarObrasColecaoAno(null));
        assertEquals(List.of("Série"), service.listarObrasColecaoAno(List.of(2020)));
        assertEquals(List.of("Ghouls"), service.listarColecoesObras(List.of()));
        assertEquals(List.of("Sweet 1600"), service.listarColecoesObras(List.of("Filme")));
        assertEquals(List.of("Draculaura"), service.listarPersonagensColecoes(null));
        assertEquals(List.of("Frankie"), service.listarPersonagensColecoes(List.of("Sweet 1600")));
        assertEquals(List.of(Map.of("idmh", 1)),
                service.listarBonecasColecoesPersonagens(List.of("Sweet 1600"), List.of("Frankie")));
        assertEquals(List.of(Map.of("idmh", 2)), service.listarAcessoriosBoneca("Draculaura"));
        assertEquals(List.of(Map.of("idmh", 3)), service.listarAcessoriosBoneca(1));
        verify(daoAcessorio).getByBonecaId(1);
    }

    @Test
    void wrapsDaoErrorsWithContextAndPreservesCause() throws Exception {
        SQLException failure = new SQLException("database unavailable");
        when(daoColecao.getAnosColecoes()).thenThrow(failure);

        RuntimeException thrown = assertThrows(RuntimeException.class, service::listarAnos);

        assertEquals("Erro ao buscar anos das coleções.", thrown.getMessage());
        assertSame(failure, thrown.getCause());
    }

    @Test
    void wrapsAccessoryLookupErrorsWithCause() throws Exception {
        SQLException failure = new SQLException("database unavailable");
        when(daoAcessorio.getByBonecaNome("Draculaura")).thenThrow(failure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> service.listarAcessoriosBoneca("Draculaura"));

        assertSame(failure, thrown.getCause());
    }

    @Test
    void wrapsAccessoryLookupByDollIdErrorsWithCause() throws Exception {
        SQLException failure = new SQLException("database unavailable");
        when(daoAcessorio.getByBonecaId(1)).thenThrow(failure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> service.listarAcessoriosBoneca(1));

        assertEquals("Erro ao buscar acessórios da boneca.", thrown.getMessage());
        assertSame(failure, thrown.getCause());
    }
}
