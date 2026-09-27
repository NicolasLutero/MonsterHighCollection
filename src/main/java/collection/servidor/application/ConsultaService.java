package collection.servidor.application;

import collection.servidor.infrastructure.DaoAcessorio;
import collection.servidor.infrastructure.DaoBoneca;
import collection.servidor.infrastructure.DaoLance;
import collection.servidor.infrastructure.DaoLinha;
import collection.servidor.infrastructure.DaoObra;
import collection.servidor.infrastructure.DaoPersonagem;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Service
public class ConsultaService {

    private final DaoAcessorio daoAcessorio;
    private final DaoBoneca daoBoneca;
    private final DaoLance daoLance;
    private final DaoLinha daoLinha;
    private final DaoObra daoObra;
    private final DaoPersonagem daoPersonagem;

    public ConsultaService(
            DaoAcessorio daoAcessorio,
            DaoBoneca daoBoneca,
            DaoLance daoLance,
            DaoLinha daoLinha,
            DaoObra daoObra,
            DaoPersonagem daoPersonagem) {
        this.daoAcessorio = daoAcessorio;
        this.daoBoneca = daoBoneca;
        this.daoLance = daoLance;
        this.daoLinha = daoLinha;
        this.daoObra = daoObra;
        this.daoPersonagem = daoPersonagem;
    }

    public List<Integer> listarAnos() {
        try {
            return daoLinha.getAnosLinhas();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar anos das linhas.", e);
        }
    }

    public List<String> listarObrasLinhaAno(List<Integer> anos) {
        try{
            if (anos == null || anos.isEmpty()) {

                return daoObra.getAllNome();
            }

            return daoObra.getByLinhaNosAnos(anos);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar anos das linhas.", e);
        }
    }

    public List<String> listarLinhasObras(List<String> obras) {
        try{
            if (obras == null || obras.isEmpty()) {
                return daoLinha.getAllNome();
            }

            return daoLinha.getByObras(obras);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar anos das linhas.", e);
        }
    }

    public List<String> listarPersonagensLinhas(List<String> linhas) {
        try{
            if (linhas == null || linhas.isEmpty()) {
                return daoPersonagem.getAllNome();
            }

            return daoPersonagem.getByLinhas(linhas);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar anos das linhas.", e);
        }
    }

    public List<Map<String, Object>> listarBonecasLinhasPersonagens(
            List<String> linhas,
            List<String> personagens) {
        try{
            return daoBoneca.getByLinhasAndPersonagens(
                    linhas,
                    personagens
            );
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar anos das linhas.", e);
        }
    }
}
