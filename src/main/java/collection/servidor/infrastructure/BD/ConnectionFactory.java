package collection.servidor.infrastructure.BD;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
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
    @Primary
    public DataSource dataSource() {
        Map<String, String> config = carregarConfiguracao();
        return DataSourceBuilder.create()
                .url(config.get("url"))
                .username(config.get("user"))
                .password(config.get("password"))
                .driverClassName("org.postgresql.Driver")
                .build();
    }

    @Bean
    public static Connection getConnection() throws SQLException {
        Map<String, String> config = carregarConfiguracao();
        return DriverManager.getConnection(
                config.get("url"),
                config.get("user"),
                config.get("password")
        );
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> carregarConfiguracao() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(new File(CONFIG_PATH), Map.class);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar configuração do banco.", e);
        }
    }
}