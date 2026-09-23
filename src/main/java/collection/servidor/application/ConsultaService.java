package collection.servidor.application;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsultaService {

    public List<Integer> listarAnos() {
        return List.of(
                2010,
                2011,
                2014,
                2015,
                2016
        );
    }

    public List<String> listarObrasLinhaAno(List<Integer> anos) {

        if (anos == null || anos.isEmpty()) {
            return List.of(
                    "New Ghoul at School",
                    "School's Out",
                    "Frights, Camera, Action!",
                    "Haunted",
                    "Boo York, Boo York",
                    "Welcome to Monster High"
            );
        }

        return List.of(
                "New Ghoul at School",
                "School's Out"
        );
    }

    public List<String> listarLinhasObras(List<String> obras) {

        if (obras == null || obras.isEmpty()) {
            return List.of(
                    "Signature",
                    "School's Out",
                    "Haunted",
                    "Boo York",
                    "Welcome to Monster High"
            );
        }

        return List.of(
                "Signature",
                "Haunted"
        );
    }

    public List<String> listarPersonagensLinhas(List<String> linhas) {

        if (linhas == null || linhas.isEmpty()) {
            return List.of(
                    "Frankie Stein",
                    "Draculaura",
                    "Clawdeen Wolf",
                    "Lagoona Blue",
                    "Cleo de Nile"
            );
        }

        return List.of(
                "Frankie Stein",
                "Draculaura"
        );
    }

    public List<String> listarBonecasLinhasPersonagens(
            List<String> linhas,
            List<String> personagens) {

        return List.of(
                "Frankie Stein - Signature",
                "Draculaura - Signature",
                "Clawdeen Wolf - Signature"
        );
    }
}
