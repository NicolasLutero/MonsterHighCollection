package collection.servidor.application.crud;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Colecao;
import collection.servidor.domain.Obra;
import collection.servidor.domain.Personagem;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoColecao;
import collection.servidor.infrastructure.BD.DaoObra;
import collection.servidor.infrastructure.BD.DaoPersonagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SimpleCrudServicesTest {

    @Mock private DaoAcessorio daoAcessorio;
    @Mock private DaoBoneca daoBoneca;
    @Mock private DaoColecao daoColecao;
    @Mock private DaoObra daoObra;
    @Mock private DaoPersonagem daoPersonagem;

    private ColecaoCrudService colecaoService;
    private ObraCrudService obraService;
    private PersonagemCrudService personagemService;
    private AcessorioCrudService acessorioService;
    private BonecaCrudService bonecaService;

    @BeforeEach
    void setUp() {
        colecaoService = new ColecaoCrudService(daoColecao);
        obraService = new ObraCrudService(daoObra);
        personagemService = new PersonagemCrudService(daoPersonagem);
        acessorioService = new AcessorioCrudService(daoAcessorio, daoBoneca);
        bonecaService = new BonecaCrudService(daoBoneca, daoColecao, daoPersonagem);
    }

    @Test
    void collectionCrudMapsListsCreatesUpdatesAndDeletes() throws Exception {
        Colecao line = new Colecao(1, "1", "Sweet 1600", 2011);
        when(daoColecao.getAll()).thenReturn(List.of(line));
        when(daoColecao.create(1, "Sweet 1600", 2011)).thenReturn(line);
        when(daoColecao.getByIdmh(1)).thenReturn(line);

        assertEquals(1, colecaoService.listarColecoes().size());
        assertEquals("Sweet 1600", colecaoService.salvar(
                new ColecaoCrudService.ColecaoCrudForm(null, 1, "Sweet 1600", 2011)).get("nome"));
        colecaoService.salvar(new ColecaoCrudService.ColecaoCrudForm(1, 1, "Sweet 1600", 2011));
        colecaoService.excluir(1);
        verify(daoColecao).atualizar(1, 1, "Sweet 1600", 2011);
        verify(daoColecao).excluir(1);
        assertThrows(IllegalArgumentException.class, () -> colecaoService.salvar(
                new ColecaoCrudService.ColecaoCrudForm(null, 1, " ", 2011)));
        assertThrows(IllegalArgumentException.class, () -> colecaoService.salvar(
                new ColecaoCrudService.ColecaoCrudForm(null, null, "line", 2011)));
        assertThrows(IllegalArgumentException.class, () -> colecaoService.salvar(
                new ColecaoCrudService.ColecaoCrudForm(null, -1, "line", 2011)));
        assertThrows(IllegalArgumentException.class, () -> colecaoService.salvar(
                new ColecaoCrudService.ColecaoCrudForm(null, 1, "line", null)));
        assertThrows(IllegalArgumentException.class, () -> colecaoService.salvar(
                new ColecaoCrudService.ColecaoCrudForm(null, 1, "line", -1)));
    }

    @Test
    void workCrudMapsListsCreatesUpdatesAndValidatesInputs() throws Exception {
        Obra work = new Obra(2, "Welcome to Monster High", 2016);
        when(daoObra.getAll()).thenReturn(List.of(work));
        when(daoObra.create("Welcome to Monster High", 2016)).thenReturn(work);
        when(daoObra.getByIdmh(2)).thenReturn(work);

        assertEquals(1, obraService.listarObras().size());
        assertEquals(2, obraService.salvar(
                new ObraCrudService.ObraCrudForm(null, work.getTitulo(), 2016)).get("idmh"));
        obraService.salvar(new ObraCrudService.ObraCrudForm(2, work.getTitulo(), 2016));
        obraService.excluir(2);
        verify(daoObra).atualizar(2, work.getTitulo(), 2016);
        verify(daoObra).excluir(2);
        assertThrows(IllegalArgumentException.class,
                () -> obraService.salvar(new ObraCrudService.ObraCrudForm(null, "", 2016)));
        assertThrows(IllegalArgumentException.class,
                () -> obraService.salvar(new ObraCrudService.ObraCrudForm(null, "work", null)));
        assertThrows(IllegalArgumentException.class,
                () -> obraService.salvar(new ObraCrudService.ObraCrudForm(null, "work", -1)));
    }

    @Test
    void characterCrudMapsListsCreatesUpdatesAndValidatesName() throws Exception {
        Personagem character = new Personagem(3, "Draculaura");
        when(daoPersonagem.getAll()).thenReturn(List.of(character));
        when(daoPersonagem.create("Draculaura")).thenReturn(character);
        when(daoPersonagem.getByIdmh(3)).thenReturn(character);

        assertEquals(1, personagemService.listarPersonagens().size());
        assertEquals("Draculaura", personagemService.salvar(
                new PersonagemCrudService.PersonagemCrudForm(null, "Draculaura")).get("nome"));
        personagemService.salvar(new PersonagemCrudService.PersonagemCrudForm(3, "Draculaura"));
        personagemService.excluir(3);
        verify(daoPersonagem).atualizar(3, "Draculaura");
        verify(daoPersonagem).excluir(3);
        assertThrows(IllegalArgumentException.class,
                () -> personagemService.salvar(new PersonagemCrudService.PersonagemCrudForm(null, " ")));
    }

    @Test
    void accessoryCrudValidatesParentAndMapsCreateUpdateAndLookups() throws Exception {
        Boneca doll = new Boneca(4, "Draculaura", null, 100);
        Acessorio accessory = new Acessorio(5, "Bolsa", doll, 20);
        when(daoAcessorio.getAllDetalhado()).thenReturn(List.of(Map.of("idmh", 5)));
        when(daoBoneca.getAll()).thenReturn(List.of(doll));
        when(daoBoneca.getByIdmh(4)).thenReturn(doll);
        when(daoAcessorio.create("Bolsa", 4)).thenReturn(accessory);
        when(daoAcessorio.getByIdmh(5)).thenReturn(accessory);

        assertEquals(1, acessorioService.listarAcessorios().size());
        assertEquals(4, acessorioService.listarBonecas().getFirst().get("idmh"));
        assertEquals("Draculaura", ((Map<?, ?>) acessorioService.salvar(
                new AcessorioCrudService.AcessorioCrudForm(null, "Bolsa", 4)).get("boneca")).get("nome"));
        acessorioService.salvar(new AcessorioCrudService.AcessorioCrudForm(5, "Bolsa", 4));
        acessorioService.excluir(5);
        verify(daoAcessorio).atualizar(5, "Bolsa", 4);
        verify(daoAcessorio).excluir(5);
        assertThrows(IllegalArgumentException.class,
                () -> acessorioService.salvar(new AcessorioCrudService.AcessorioCrudForm(null, "", 4)));
        assertThrows(IllegalArgumentException.class,
                () -> acessorioService.salvar(new AcessorioCrudService.AcessorioCrudForm(null, "bag", null)));
        assertThrows(IllegalArgumentException.class,
                () -> acessorioService.salvar(new AcessorioCrudService.AcessorioCrudForm(null, "bag", 0)));
        when(daoBoneca.getByIdmh(99)).thenReturn(null);
        assertThrows(IllegalArgumentException.class,
                () -> acessorioService.salvar(new AcessorioCrudService.AcessorioCrudForm(null, "bag", 99)));
        Acessorio withoutDoll = new Acessorio(6, "Item", null, 0);
        when(daoAcessorio.create("Item", 4)).thenReturn(withoutDoll);
        assertEquals(6, acessorioService.salvar(
                new AcessorioCrudService.AcessorioCrudForm(null, "Item", 4)).get("idmh"));
    }

    @Test
    void dollCrudMapsRelatedLookupsCreatesAndUpdatesAndRejectsMissingReferences() throws Exception {
        Colecao line = new Colecao(1, "1", "Sweet 1600", 2011);
        Personagem character = new Personagem(2, "Draculaura");
        Boneca doll = new Boneca(3, "Draculaura", line, 100);
        when(daoBoneca.getAllDetalhado()).thenReturn(List.of(Map.of("idmh", 3)));
        when(daoColecao.getAll()).thenReturn(List.of(line));
        when(daoPersonagem.getAll()).thenReturn(List.of(character));
        when(daoColecao.getByIdmh(1)).thenReturn(line);
        when(daoPersonagem.getByIdmh(2)).thenReturn(character);
        when(daoBoneca.create("Draculaura", 1)).thenReturn(doll);
        when(daoBoneca.getPersonagensDaBoneca(3)).thenReturn(List.of(Map.of("idmh", 2)));
        when(daoBoneca.getByIdmh(3)).thenReturn(doll);

        assertEquals(1, bonecaService.listarBonecas().size());
        assertEquals(1, bonecaService.listarColecoes().size());
        assertEquals(1, bonecaService.listarPersonagens().size());
        BonecaCrudService.BonecaCrudForm create =
                new BonecaCrudService.BonecaCrudForm(null, "Draculaura", 1, 2);
        assertEquals(3, bonecaService.salvar(create).get("idmh"));
        bonecaService.salvar(new BonecaCrudService.BonecaCrudForm(3, "Draculaura", 1, 2));
        bonecaService.excluir(3);
        verify(daoBoneca).removerAssociacoesPersonagens(3);
        verify(daoBoneca, org.mockito.Mockito.times(2)).associarPersonagem(3, 2);
        verify(daoBoneca).excluir(3);
        assertThrows(IllegalArgumentException.class, () -> bonecaService.salvar(
                new BonecaCrudService.BonecaCrudForm(null, "", 1, 2)));
        assertThrows(IllegalArgumentException.class, () -> bonecaService.salvar(
                new BonecaCrudService.BonecaCrudForm(null, "doll", null, 2)));
        assertThrows(IllegalArgumentException.class, () -> bonecaService.salvar(
                new BonecaCrudService.BonecaCrudForm(null, "doll", 1, null)));
        when(daoColecao.getByIdmh(99)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> bonecaService.salvar(
                new BonecaCrudService.BonecaCrudForm(null, "doll", 99, 2)));
        when(daoPersonagem.getByIdmh(99)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> bonecaService.salvar(
                new BonecaCrudService.BonecaCrudForm(null, "doll", 1, 99)));
        assertEquals(1, bonecaService.listarPersonagens().size());
    }
}
