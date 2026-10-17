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
