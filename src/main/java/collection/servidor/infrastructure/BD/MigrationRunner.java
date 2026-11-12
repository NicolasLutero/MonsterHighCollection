package collection.servidor.infrastructure.BD;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;

public final class MigrationRunner {

    private static final long LOCK_ID = 4_812_963_117L;
    private static final List<Migration> MIGRATIONS = List.of(
            new Migration("V2", "V2__oferta_items_conservacao.sql"),
            new Migration("V3", "V3__variacao_valores_previstos.sql")
    );

    private MigrationRunner() {}

    public static void main(String[] args) throws Exception {
        Properties properties = loadProperties();
        String url = setting("SPRING_DATASOURCE_URL", "spring.datasource.url", properties);
        String username = setting("SPRING_DATASOURCE_USERNAME", "spring.datasource.username", properties);
        String password = setting("SPRING_DATASOURCE_PASSWORD", "spring.datasource.password", properties);

        if (url == null || username == null || password == null) {
            throw new IllegalStateException(
                    "Configure spring.datasource.url, spring.datasource.username e spring.datasource.password "
                            + "ou as variáveis SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME "
                            + "e SPRING_DATASOURCE_PASSWORD.");
        }

        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            executeMigrations(connection);
        }
    }

    private static Properties loadProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream stream = MigrationRunner.class.getResourceAsStream("/application.properties")) {
            if (stream != null) {
                properties.load(stream);
            }
        }
        return properties;
    }

    private static String setting(String environmentName, String propertyName, Properties properties) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        String propertyValue = properties.getProperty(propertyName);
        return propertyValue == null || propertyValue.isBlank() ? null : propertyValue;
    }

    private static void executeMigrations(Connection connection) throws Exception {
        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(true);
        try {
            acquireLock(connection);
            ensureMigrationTable(connection);
            requireExistingSchema(connection);

            for (Migration migration : MIGRATIONS) {
                String sql = readMigration(migration.fileName());
                String checksum = sha256(sql);
                String installedChecksum = installedChecksum(connection, migration.version());
                if (installedChecksum != null) {
                    if (!installedChecksum.equals(checksum)) {
                        throw new IllegalStateException("A migração " + migration.version()
                                + " já foi aplicada com outro conteúdo. Não altere migrações executadas.");
                    }
                    System.out.println(migration.version() + " já aplicada; ignorada.");
                    continue;
                }

                connection.setAutoCommit(false);
                try {
                    if (alreadyApplied(connection, migration.version())) {
                        System.out.println(migration.version()
                                + " já refletida no banco; registrando no histórico.");
                    } else {
                        for (String statement : splitStatements(sql)) {
                            try (Statement sqlStatement = connection.createStatement()) {
                                sqlStatement.execute(statement);
                            }
                        }
                        System.out.println(migration.version() + " aplicada.");
                    }
                    recordMigration(connection, migration, checksum);
                    connection.commit();
                } catch (Exception e) {
                    connection.rollback();
                    throw e;
                } finally {
                    connection.setAutoCommit(true);
                }
            }
        } finally {
            releaseLock(connection);
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    private static void acquireLock(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT pg_advisory_lock(?)")) {
            statement.setLong(1, LOCK_ID);
            statement.execute();
        }
    }

    private static void releaseLock(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT pg_advisory_unlock(?)")) {
            statement.setLong(1, LOCK_ID);
            statement.execute();
        }
    }

    private static void ensureMigrationTable(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS public.schema_migration (
                        version varchar(20) PRIMARY KEY,
                        script_name varchar(255) NOT NULL,
                        checksum char(64) NOT NULL,
                        installed_at timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
        }
    }

    private static void requireExistingSchema(Connection connection) throws SQLException {
        if (!hasTable(connection, "acessorio_oferta") || !hasTable(connection, "boneca_oferta")) {
            throw new IllegalStateException(
                    "As migrações V2 e V3 são para um banco MonsterHigh existente; "
                            + "as tabelas de ofertas não foram encontradas.");
        }
    }

    private static boolean alreadyApplied(Connection connection, String version) throws SQLException {
        return switch (version) {
            case "V2" -> hasColumn(connection, "boneca_oferta", "id")
                    && hasColumn(connection, "boneca_oferta", "conservacao")
                    && hasColumn(connection, "acessorio_oferta", "id")
                    && hasColumn(connection, "acessorio_oferta", "conservacao")
                    && hasPrimaryKey(connection, "boneca_oferta", "PRIMARY KEY (id)")
                    && hasPrimaryKey(connection, "acessorio_oferta", "PRIMARY KEY (id)")
                    && hasConstraint(connection, "boneca_oferta", "boneca_oferta_conservacao_check")
                    && hasConstraint(connection, "acessorio_oferta", "acessorio_oferta_conservacao_check");
            case "V3" -> hasColumn(connection, "boneca", "variacao_7_dias")
                    && hasColumn(connection, "acessorio", "variacao_7_dias")
                    && hasColumn(connection, "oferta", "variacao_7_dias");
            default -> false;
        };
    }

    private static boolean hasTable(Connection connection, String table) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT EXISTS (
                    SELECT 1 FROM information_schema.tables
                    WHERE table_schema = 'public' AND table_name = ?
                )
                """)) {
            statement.setString(1, table);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    private static boolean hasColumn(Connection connection, String table, String column) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT EXISTS (
                    SELECT 1 FROM information_schema.columns
                    WHERE table_schema = 'public' AND table_name = ? AND column_name = ?
                )
                """)) {
            statement.setString(1, table);
            statement.setString(2, column);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    private static boolean hasPrimaryKey(Connection connection, String table, String definition)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT EXISTS (
                    SELECT 1 FROM pg_constraint
                    WHERE conrelid = CAST(? AS regclass)
                      AND contype = 'p'
                      AND pg_get_constraintdef(oid) = ?
                )
                """)) {
            statement.setString(1, "public." + table);
            statement.setString(2, definition);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    private static boolean hasConstraint(Connection connection, String table, String constraint)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT EXISTS (
                    SELECT 1 FROM pg_constraint
                    WHERE conrelid = CAST(? AS regclass) AND conname = ?
                )
                """)) {
            statement.setString(1, "public." + table);
            statement.setString(2, constraint);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    private static String installedChecksum(Connection connection, String version) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT checksum FROM public.schema_migration WHERE version = ?")) {
            statement.setString(1, version);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1).trim() : null;
            }
        }
    }

    private static void recordMigration(Connection connection, Migration migration, String checksum)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO public.schema_migration (version, script_name, checksum)
                VALUES (?, ?, ?)
                """)) {
            statement.setString(1, migration.version());
            statement.setString(2, migration.fileName());
            statement.setString(3, checksum);
            statement.executeUpdate();
        }
    }

    private static String readMigration(String fileName) throws IOException {
        String resource = "/db/migration/" + fileName;
        try (InputStream stream = MigrationRunner.class.getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IOException("Arquivo de migração não encontrado: " + resource);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String sha256(String value) throws NoSuchAlgorithmException {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    static List<String> splitStatements(String sql) {
        List<String> statements = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        String dollarTag = null;
        boolean singleQuoted = false;
        boolean doubleQuoted = false;
        boolean lineComment = false;
        boolean blockComment = false;

        for (int i = 0; i < sql.length(); i++) {
            char character = sql.charAt(i);
            char next = i + 1 < sql.length() ? sql.charAt(i + 1) : '\0';

            if (lineComment) {
                current.append(character);
                if (character == '\n') lineComment = false;
                continue;
            }
            if (blockComment) {
                current.append(character);
                if (character == '*' && next == '/') {
                    current.append(next);
                    i++;
                    blockComment = false;
                }
                continue;
            }
            if (dollarTag != null) {
                if (sql.startsWith(dollarTag, i)) {
                    current.append(dollarTag);
                    i += dollarTag.length() - 1;
                    dollarTag = null;
                } else {
                    current.append(character);
                }
                continue;
            }
            if (singleQuoted) {
                current.append(character);
                if (character == '\'' && next == '\'') {
                    current.append(next);
                    i++;
                } else if (character == '\'') {
                    singleQuoted = false;
                }
                continue;
            }
            if (doubleQuoted) {
                current.append(character);
                if (character == '"' && next == '"') {
                    current.append(next);
                    i++;
                } else if (character == '"') {
                    doubleQuoted = false;
                }
                continue;
            }

            if (character == '-' && next == '-') {
                current.append(character).append(next);
                i++;
                lineComment = true;
            } else if (character == '/' && next == '*') {
                current.append(character).append(next);
                i++;
                blockComment = true;
            } else if (character == '\'') {
                current.append(character);
                singleQuoted = true;
            } else if (character == '"') {
                current.append(character);
                doubleQuoted = true;
            } else if (character == '$') {
                int tagEnd = sql.indexOf('$', i + 1);
                if (tagEnd >= 0) {
                    String candidate = sql.substring(i, tagEnd + 1);
                    if (candidate.matches("\\$[A-Za-z_][A-Za-z_0-9]*\\$|\\$\\$")) {
                        current.append(candidate);
                        i = tagEnd;
                        dollarTag = candidate;
                    } else {
                        current.append(character);
                    }
                } else {
                    current.append(character);
                }
            } else if (character == ';') {
                addStatement(statements, current);
            } else {
                current.append(character);
            }
        }

        if (singleQuoted || doubleQuoted || blockComment || dollarTag != null) {
            throw new IllegalArgumentException("Arquivo SQL contém uma string ou comentário não terminado.");
        }
        addStatement(statements, current);
        return statements;
    }

    private static void addStatement(List<String> statements, StringBuilder current) {
        String statement = current.toString().trim();
        if (!statement.isEmpty()) {
            statements.add(statement);
        }
        current.setLength(0);
    }

    private record Migration(String version, String fileName) {}
}
