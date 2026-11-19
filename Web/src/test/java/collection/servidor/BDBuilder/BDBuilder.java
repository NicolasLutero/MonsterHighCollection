package collection.servidor.BDBuilder;

import collection.servidor.infrastructure.BD.ConnectionFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class BDBuilder {

    private static final String base_path = "src/test/java/collection/servidor/BDBuilder/";
    private static final String[] ARQUIVOS_SQL = {
            base_path+"BDMonsterHighCollection_CLEAR.sql",
            base_path+"BDMonsterHighCollection_CREATE.sql",
            base_path+"BDMonsterHighCollection_INSERT.sql",
            base_path+"BDMonsterHighCollection_RESTRICT.sql"
    };

    public static void main(String[] args) {

        try {
            for (String arquivo : ARQUIVOS_SQL) {
                System.out.println("Executando: " + arquivo);

                executarScript(arquivo);

                System.out.println(
                        "Concluído: " + arquivo
                );
            }

            System.out.println(
                    "\nBanco de dados criado com sucesso!"
            );

        } catch (Exception e) {

            System.err.println(
                    "\nErro ao construir o banco de dados:"
            );

            e.printStackTrace();
        }
    }

    private static void executarScript(String nomeArquivo)
            throws IOException, SQLException {

        Path caminho = Paths.get(nomeArquivo);

        String script = Files.readString(caminho);

        try (
                Connection connection = ConnectionFactory.getConnection();
                Statement statement = connection.createStatement()
        ) {

            String[] comandos = script.split(";");

            for (String comando : comandos) {

                comando = comando.trim();

                if (comando.isEmpty()) {
                    continue;
                }

                statement.execute(comando);
            }
        }
    }
}
