package collection.servidor.infrastructure.BD;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

@Configuration
public class ConnectionFactory {

    private static final String CONFIG_PATH =
            "src/main/java/collection/servidor/infrastructure/BD/connection_config.json";

    @Bean
    public static Connection getConnection() throws SQLException {
        Map<String, String> config = carregarConfiguracao();

        return DriverManager.getConnection(
                config.get("url"),
                config.get("user"),
                config.get("password")
        );
    }

    private static Map<String, String> carregarConfiguracao() {
        ObjectMapper mapper = new ObjectMapper();

        try {
            return mapper.readValue(
                    new File(CONFIG_PATH),
                    new TypeReference<Map<String, String>>() {}
            );
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar configuração do banco.", e);
        }
    }
}
