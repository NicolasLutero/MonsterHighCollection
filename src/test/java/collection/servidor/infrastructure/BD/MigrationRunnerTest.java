package collection.servidor.infrastructure.BD;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MigrationRunnerTest {

    @Test
    void separaMigracoesSemDividirBlocoPlpgsql() throws IOException {
        String sql = lerMigracao("V2__oferta_items_conservacao.sql");

        var statements = MigrationRunner.splitStatements(sql);

        assertEquals(5, statements.size());
        assertTrue(statements.get(4).startsWith("DO $migration$"));
        assertTrue(statements.get(4).contains("ALTER TABLE public.boneca_oferta"));
    }

    @Test
    void separaMigracaoDeVariacaoEmTresComandos() throws IOException {
        String sql = lerMigracao("V3__variacao_valores_previstos.sql");

        assertEquals(3, MigrationRunner.splitStatements(sql).size());
    }

    private String lerMigracao(String arquivo) throws IOException {
        try (InputStream stream = getClass().getResourceAsStream("/db/migration/" + arquivo)) {
            if (stream == null) {
                throw new IOException("Migração não encontrada: " + arquivo);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
