package collection.servidor.infrastructure.BD;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    @Test
    void preservaPontoEVirgulaEmStringsComentariosEIdentificadores() {
        String sql = "SELECT 'a;b', 'it''s'; -- ; ignored\n"
                + "/* ; ignored */ SELECT \"semi;\"\"colon\"; "
                + "DO $tag$ BEGIN PERFORM ';'; END $tag$; SELECT 4";

        var statements = MigrationRunner.splitStatements(sql);

        assertEquals(4, statements.size());
        assertTrue(statements.get(0).contains("'a;b'"));
        assertTrue(statements.get(1).contains("SELECT \"semi;\"\"colon\""));
        assertTrue(statements.get(2).contains("PERFORM ';'"));
        assertEquals("SELECT 4", statements.get(3));
    }

    @Test
    void ignoraEspaciosVaciosYRechazaDelimitadoresNoTerminados() {
        assertEquals(1, MigrationRunner.splitStatements(" ; -- only comment\n /* comment */ ").size());
        assertThrows(IllegalArgumentException.class, () -> MigrationRunner.splitStatements("SELECT 'open"));
        assertThrows(IllegalArgumentException.class, () -> MigrationRunner.splitStatements("SELECT \"open"));
        assertThrows(IllegalArgumentException.class, () -> MigrationRunner.splitStatements("SELECT /* open"));
        assertThrows(IllegalArgumentException.class, () -> MigrationRunner.splitStatements("DO $tag$ open"));
    }

    @Test
    void registraMigracoesJaRefletidasNoBanco() throws Exception {
        Connection connection = connectionWithSchemaState(true);

        MigrationRunner.executeMigrations(connection);

        verify(connection, times(2)).commit();
        verify(connection, never()).rollback();
        verify(connection, times(4)).setAutoCommit(true);
    }

    @Test
    void executaERegistraMigracoesQuandoAindaNaoEstaoAplicadas() throws Exception {
        Connection connection = connectionWithSchemaState(false);

        MigrationRunner.executeMigrations(connection);

        verify(connection, times(2)).commit();
        verify(connection, never()).rollback();
    }

    @Test
    void desfazMigracaoQuandoExecucaoDoSqlFalha() throws Exception {
        Connection connection = connectionWithSchemaState(false);
        Statement statement = mock(Statement.class);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.execute(anyString())).thenAnswer(invocation -> {
            String sql = invocation.getArgument(0);
            if (!sql.startsWith("CREATE TABLE IF NOT EXISTS")) {
                throw new SQLException("falha simulada");
            }
            return true;
        });

        assertThrows(SQLException.class, () -> MigrationRunner.executeMigrations(connection));

        verify(connection).rollback();
    }

    private String lerMigracao(String arquivo) throws IOException {
        try (InputStream stream = getClass().getResourceAsStream("/db/migration/" + arquivo)) {
            if (stream == null) {
                throw new IOException("Migração não encontrada: " + arquivo);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Connection connectionWithSchemaState(boolean alreadyApplied) throws SQLException {
        Connection connection = mock(Connection.class);
        when(connection.getAutoCommit()).thenReturn(true);
        when(connection.prepareStatement(anyString())).thenAnswer(invocation -> {
            String sql = invocation.getArgument(0);
            PreparedStatement preparedStatement = mock(PreparedStatement.class);
            ResultSet resultSet = mock(ResultSet.class);
            when(preparedStatement.executeQuery()).thenReturn(resultSet);
            if (sql.contains("information_schema.tables")) {
                when(resultSet.next()).thenReturn(true);
                when(resultSet.getBoolean(1)).thenReturn(true);
            } else if (sql.contains("information_schema.columns")
                    || sql.contains("pg_constraint")) {
                when(resultSet.next()).thenReturn(true);
                when(resultSet.getBoolean(1)).thenReturn(alreadyApplied);
            } else {
                when(resultSet.next()).thenReturn(false);
            }
            return preparedStatement;
        });
        Statement statement = mock(Statement.class);
        when(connection.createStatement()).thenReturn(statement);
        return connection;
    }
}
