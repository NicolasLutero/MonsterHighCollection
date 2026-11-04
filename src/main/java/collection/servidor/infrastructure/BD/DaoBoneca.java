/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Boneca;
import collection.servidor.domain.Colecao;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author henri
 */
@Repository
public class DaoBoneca {
    
    private final Connection connection;
    private DaoColecao colecaoDAO;
    
    public DaoBoneca(Connection connection) {
        this.connection = connection;
        this.colecaoDAO = new DaoColecao(connection);
    }
    
    public Boneca create(String nome, int colecaoIdmh, double valorEstimado) throws SQLException {
        
        String sql = """
            INSERT INTO boneca (nome, colecao_idmh, valor_estimado)
            VALUES (?, ?, ?)
            RETURNING idmh
        """;
        
        PreparedStatement statement = 
                connection.prepareStatement(sql);
        
        statement.setString(1, nome);
        statement.setInt(2, colecaoIdmh);
        statement.setDouble(3, valorEstimado);

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        Colecao colecao = colecaoDAO.getByIdmh(colecaoIdmh);
        
        return new Boneca(idmh, nome, colecao, valorEstimado);
    }

    public Boneca create(String nome, int colecaoIdmh) throws SQLException {
        String sql = """
            INSERT INTO boneca (nome, colecao_idmh)
            VALUES (?, ?)
            RETURNING idmh
        """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nome);
            statement.setInt(2, colecaoIdmh);

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return new Boneca(
                        result.getInt("idmh"),
                        nome,
                        colecaoDAO.getByIdmh(colecaoIdmh),
                        0.0
                );
            }
        }
    }
    
    public Boneca getByIdmh(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, nome, colecao_idmh, valor_estimado
            FROM boneca
            WHERE idmh = ?
        """;

        PreparedStatement statement =
                connection.prepareStatement(sql);

        statement.setInt(1, idmh);

        ResultSet result = statement.executeQuery();

        if (!result.next()) {
            result.close();
            statement.close();
            return null;
        }
        
        Colecao colecao = colecaoDAO.getByIdmh(result.getInt("colecao_idmh"));

        Boneca boneca = new Boneca(
                result.getInt("idmh"),
                result.getString("nome"),
                colecao,
                result.getDouble("valor_estimado")
        );

        result.close();
        statement.close();

        return boneca;
    }
    
    public List<Boneca> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, nome, colecao_idmh, valor_estimado
            FROM boneca
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Boneca> bonecas = new ArrayList<>();
        
        while (result.next()) {
            Colecao colecao = colecaoDAO.getByIdmh(result.getInt("colecao_idmh"));
            bonecas.add(new Boneca(
                    result.getInt("idmh"),
                    result.getString("nome"),
                    colecao,
                    result.getDouble("valor_estimado")
            ));
        }
        
        result.close();
        statement.close();
        
        return bonecas;
    }

    public List<Map<String, Object>> getByColecoesAndPersonagens(
            List<String> colecoes,
            List<String> personagens) throws SQLException {

        String sql = """
            SELECT
                b.idmh,
                b.nome,
                c.nome AS colecao,
                ARRAY_AGG(DISTINCT p.nome ORDER BY p.nome) AS personagens,
                b.valor_estimado
            FROM boneca AS b
    
            LEFT JOIN colecao AS c
                ON c.idmh = b.colecao_idmh
    
            LEFT JOIN boneca_personagem AS bp
                ON bp.boneca_idmh = b.idmh
    
            LEFT JOIN personagem AS p
                ON p.idmh = bp.personagem_idmh
    
            WHERE (? = '{}' OR c.nome = ANY(?))
              AND (? = '{}' OR p.nome = ANY(?))
    
            GROUP BY
                b.idmh,
                b.nome,
                c.nome,
                b.valor_estimado
    
            ORDER BY b.nome
        """;

        PreparedStatement statement = connection.prepareStatement(sql);

        Array sqlColecoes = connection.createArrayOf(
                "text",
                colecoes.toArray()
        );

        Array sqlPersonagens = connection.createArrayOf(
                "text",
                personagens.toArray()
        );

        statement.setArray(1, sqlColecoes);
        statement.setArray(2, sqlColecoes);
        statement.setArray(3, sqlPersonagens);
        statement.setArray(4, sqlPersonagens);

        ResultSet result = statement.executeQuery();

        List<Map<String, Object>> bonecas = new ArrayList<>();

        while (result.next()) {
            Map<String, Object> boneca = new HashMap<>();

            boneca.put("idmh", result.getInt("idmh"));
            boneca.put("nome", result.getString("nome"));
            boneca.put("colecao", result.getString("colecao"));

            Array arrayPersonagens = result.getArray("personagens");

            if (arrayPersonagens != null) {
                boneca.put(
                        "personagens",
                        Arrays.asList((String[]) arrayPersonagens.getArray())
                );
            } else {
                boneca.put("personagens", List.of("Sem Personagem Associado"));
            }

            boneca.put(
                    "valor_estimado",
                    result.getObject("valor_estimado")
            );

            bonecas.add(boneca);
        }

        result.close();
        statement.close();

        return bonecas;
    }

    public List<Map<String, Object>> getAllDetalhado() throws SQLException {
        String sql = """
            SELECT
                b.idmh,
                b.nome,
                c.idmh AS colecao_idmh,
                c.nome AS colecao_nome,
                c.ano AS colecao_ano,
                c.geracao AS colecao_geracao,
                personagens.ids AS personagens_ids,
                personagens.nomes AS personagens_nomes
            FROM boneca AS b
            LEFT JOIN colecao AS c ON c.idmh = b.colecao_idmh
            LEFT JOIN LATERAL (
                SELECT
                    ARRAY_AGG(p.idmh ORDER BY p.idmh) AS ids,
                    ARRAY_AGG(p.nome ORDER BY p.idmh) AS nomes
                FROM (
                    SELECT DISTINCT personagem.idmh, personagem.nome
                    FROM boneca_personagem
                    INNER JOIN personagem ON personagem.idmh = boneca_personagem.personagem_idmh
                    WHERE boneca_personagem.boneca_idmh = b.idmh
                ) AS p
            ) AS personagens ON TRUE
            ORDER BY b.nome
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery();

        List<Map<String, Object>> bonecas = new ArrayList<>();

        while (result.next()) {
            Map<String, Object> boneca = new HashMap<>();
            boneca.put("idmh", result.getInt("idmh"));
            boneca.put("nome", result.getString("nome"));

            Map<String, Object> colecao = new HashMap<>();
            colecao.put("idmh", result.getInt("colecao_idmh"));
            colecao.put("nome", result.getString("colecao_nome"));
            colecao.put("ano", result.getInt("colecao_ano"));
            colecao.put("geracao", result.getInt("colecao_geracao"));
            boneca.put("colecao", colecao);

            Array idsArray = result.getArray("personagens_ids");
            Array nomesArray = result.getArray("personagens_nomes");
            if (idsArray != null && nomesArray != null) {
                List<Map<String, Object>> personagens = new ArrayList<>();
                Object[] ids = (Object[]) idsArray.getArray();
                String[] nomes = (String[]) nomesArray.getArray();
                for (int i = 0; i < ids.length; i++) {
                    Map<String, Object> personagem = new HashMap<>();
                    personagem.put("idmh", ((Number) ids[i]).intValue());
                    personagem.put("nome", nomes[i]);
                    personagens.add(personagem);
                }
                boneca.put("personagens", personagens);
            } else {
                boneca.put("personagens", List.of());
            }

            bonecas.add(boneca);
        }

        result.close();
        statement.close();

        return bonecas;
    }

    public List<Map<String, Object>> getPersonagensDaBoneca(int bonecaIdmh) throws SQLException {
        String sql = """
            SELECT p.idmh, p.nome
            FROM boneca_personagem bp
            INNER JOIN personagem p ON p.idmh = bp.personagem_idmh
            WHERE bp.boneca_idmh = ?
            ORDER BY p.nome
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, bonecaIdmh);
        ResultSet result = statement.executeQuery();

        List<Map<String, Object>> personagens = new ArrayList<>();

        while (result.next()) {
            Map<String, Object> personagem = new HashMap<>();
            personagem.put("idmh", result.getInt("idmh"));
            personagem.put("nome", result.getString("nome"));
            personagens.add(personagem);
        }

        result.close();
        statement.close();

        return personagens;
    }

    public void atualizar(int idmh, String nome, int colecaoIdmh) throws SQLException {
        String sql = """
            UPDATE boneca
            SET nome = ?, colecao_idmh = ?
            WHERE idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, nome);
        statement.setInt(2, colecaoIdmh);
        statement.setInt(3, idmh);
        statement.executeUpdate();
        statement.close();
    }

    public void associarPersonagem(int bonecaIdmh, int personagemIdmh) throws SQLException {
        String sql = """
            INSERT INTO boneca_personagem (boneca_idmh, personagem_idmh)
            VALUES (?, ?)
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, bonecaIdmh);
        statement.setInt(2, personagemIdmh);
        statement.executeUpdate();
        statement.close();
    }

    public void removerAssociacoesPersonagens(int bonecaIdmh) throws SQLException {
        String sql = """
            DELETE FROM boneca_personagem
            WHERE boneca_idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, bonecaIdmh);
        statement.executeUpdate();
        statement.close();
    }

    public void excluir(int idmh) throws SQLException {
        connection.setAutoCommit(false);
        try {
            removerAssociacoesPersonagens(idmh);

            String sqlAcessorioOferta = """
                DELETE FROM acessorio_oferta
                WHERE acessorio_idmh IN (
                    SELECT a.idmh FROM acessorio a WHERE a.boneca_idmh = ?
                )
            """;
            PreparedStatement acessorioOfertaStatement = connection.prepareStatement(sqlAcessorioOferta);
            acessorioOfertaStatement.setInt(1, idmh);
            acessorioOfertaStatement.executeUpdate();
            acessorioOfertaStatement.close();

            String sqlAcessorios = """
                DELETE FROM acessorio
                WHERE boneca_idmh = ?
            """;
            PreparedStatement acessoriosStatement = connection.prepareStatement(sqlAcessorios);
            acessoriosStatement.setInt(1, idmh);
            acessoriosStatement.executeUpdate();
            acessoriosStatement.close();

            String sqlBonecaOferta = """
                DELETE FROM boneca_oferta
                WHERE boneca_idmh = ?
            """;
            PreparedStatement bonecaOfertaStatement = connection.prepareStatement(sqlBonecaOferta);
            bonecaOfertaStatement.setInt(1, idmh);
            bonecaOfertaStatement.executeUpdate();
            bonecaOfertaStatement.close();

            String sqlBoneca = """
                DELETE FROM boneca
                WHERE idmh = ?
            """;
            PreparedStatement bonecaStatement = connection.prepareStatement(sqlBoneca);
            bonecaStatement.setInt(1, idmh);
            bonecaStatement.executeUpdate();
            bonecaStatement.close();

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void atualizarValoresEstimados(
            Map<Integer, Float> valores) throws SQLException {

        String sql = """
            UPDATE boneca
            SET valor_estimado = ?
            WHERE idmh = ?
        """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (Map.Entry<Integer, Float> entrada : valores.entrySet()) {
                statement.setFloat(1, entrada.getValue());
                statement.setInt(2, entrada.getKey());
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }
}
