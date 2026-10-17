package collection.servidor.application;

import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import collection.servidor.infrastructure.BD.DaoColecao;
import collection.servidor.infrastructure.BD.DaoObra;
import collection.servidor.infrastructure.BD.DaoPersonagem;
import collection.servidor.infrastructure.AtualizarPrevisoes;

import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Service
public class ConsultaService {

    private final DaoAcessorio daoAcessorio;
    private final DaoBoneca daoBoneca;
    private final DaoOferta daoOferta;
    private final DaoColecao daoColecao;
    private final DaoObra daoObra;
    private final DaoPersonagem daoPersonagem;

    public ConsultaService(
            DaoAcessorio daoAcessorio,
            DaoBoneca daoBoneca,
            DaoOferta daoOferta,
            DaoColecao daoColecao,
            DaoObra daoObra,
            DaoPersonagem daoPersonagem) {
        this.daoAcessorio = daoAcessorio;
        this.daoBoneca = daoBoneca;
        this.daoOferta = daoOferta;
        this.daoColecao = daoColecao;
        this.daoObra = daoObra;
        this.daoPersonagem = daoPersonagem;

        try {
            AtualizarPrevisoes.ajustaValoresPrevistos(
                    this.daoOferta, this.daoBoneca, this.daoAcessorio);
        } catch (RuntimeException e){
            System.out.println(e.getMessage());
        }
    }

    public List<Integer> listarAnos() {
        try {
            return daoColecao.getAnosColecoes();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar anos das coleções.", e);
        }
    }

    public List<String> listarObrasColecaoAno(List<Integer> anos) {
        try{
            if (anos == null || anos.isEmpty()) {

                return daoObra.getAllNome();
            }

            return daoObra.getByColecaoNosAnos(anos);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar coleções dos anos.", e);
        }
    }

    public List<String> listarColecoesObras(List<String> obras) {
        try{
            if (obras == null || obras.isEmpty()) {
                return daoColecao.getAllNome();
            }

            return daoColecao.getByObras(obras);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar coleções das obras.", e);
        }
    }

    public List<String> listarPersonagensColecoes(List<String> colecoes) {
        try{
            if (colecoes == null || colecoes.isEmpty()) {
                return daoPersonagem.getAllNome();
            }

            return daoPersonagem.getByColecoes(colecoes);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar personagens das coleções.", e);
        }
    }

    public List<Map<String, Object>> listarBonecasColecoesPersonagens(
            List<String> colecoes,
            List<String> personagens) {
        try{
            return daoBoneca.getByColecoesAndPersonagens(
                    colecoes,
                    personagens
            );
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar bonecas por coleções e personagens.", e);
        }
    }

    public List<Map<String, Object>> listarAcessoriosBoneca(String bonecaNome){
        try{
            return daoAcessorio.getByBonecaNome(bonecaNome);
        } catch (SQLException e){
            throw new RuntimeException("Erro ao buscar acessorios da boneca.");
        }
    }
}
