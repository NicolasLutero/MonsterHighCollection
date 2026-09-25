package collection.servidor.application;

import collection.servidor.infrastructure.DaoAcessorio;
import collection.servidor.infrastructure.DaoBoneca;
import collection.servidor.infrastructure.DaoLance;
import collection.servidor.infrastructure.DaoLinha;
import collection.servidor.infrastructure.DaoObra;
import collection.servidor.infrastructure.DaoPersonagem;
import org.springframework.stereotype.Service;

import java.util.List;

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
        return daoLinha.getAnosLinhas();
    }

    public List<String> listarObrasLinhaAno(List<Integer> anos) {

        if (anos == null || anos.isEmpty()) {
            return daoObra.getAllNome();
        }

        return daoObra.getByLinhaNosAnos(anos);
    }

    public List<String> listarLinhasObras(List<String> obras) {

        if (obras == null || obras.isEmpty()) {
            return daoLinha.getAllNome();
        }

        return daoLinha.getByObras(obras);
    }

    public List<String> listarPersonagensLinhas(List<String> linhas) {

        if (linhas == null || linhas.isEmpty()) {
            return daoPersonagem.getAllNome();
        }

        return daoPersonagem.getByLinhas(linhas);
    }

    public List<String> listarBonecasLinhasPersonagens(
            List<String> linhas,
            List<String> personagens) {

        return daoBoneca.getByLinhasAndPersonagens(
                linhas,
                personagens
        );
    }
}
