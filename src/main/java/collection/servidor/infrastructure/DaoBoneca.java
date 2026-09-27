/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Boneca;
import collection.servidor.domain.Linha;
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
    private DaoLinha linhaDAO;
    
    public DaoBoneca(Connection connection) {
        this.connection = connection;
        this.linhaDAO = new DaoLinha(connection);
    }
    
    public Boneca create(String nome, int idmhLinha, double valorEstimado) throws SQLException {
        
        String sql = """
            INSERT INTO boneca (nome, idmh_linha, valor_estimado)
            VALUES (?, ?, ?)
            RETURNING idmh
        """;
        
        PreparedStatement statement = 
                connection.prepareStatement(sql);
        
        statement.setString(1, nome);
        statement.setInt(2, idmhLinha);
        statement.setDouble(3, valorEstimado);

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        Linha linha = linhaDAO.getById(idmhLinha);
        
        return new Boneca(idmh, nome, linha, valorEstimado);
    }
    
    public Boneca getById(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, nome, idmh_linha, valor_estimado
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
        
        Linha linha = linhaDAO.getById(result.getInt("idmh_linha"));

        Boneca boneca = new Boneca(
                result.getInt("idmh"),
                result.getString("nome"),
                linha,
                result.getDouble("valor_estimado")
        );

        result.close();
        statement.close();

        return boneca;
    }
    
    public List<Boneca> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, nome, idmh_linha, valor_estimado
            FROM boneca
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Boneca> bonecas = new ArrayList<>();
        
        while (result.next()) {
            Linha linha = linhaDAO.getById(result.getInt("idmh_linha"));
            bonecas.add(new Boneca(
                    result.getInt("idmh"),
                    result.getString("nome"),
                    linha,
                    result.getDouble("valor_estimado")
            ));
        }
        
        result.close();
        statement.close();
        
        return bonecas;
    }

    public List<Map<String, Object>> getByLinhasAndPersonagens(
            List<String> linhas,
            List<String> personagens) throws SQLException {

        String sql = """
            SELECT
                b.idmh,
                b.nome,
                l.nome AS linha,
                ARRAY_AGG(DISTINCT p.nome ORDER BY p.nome) AS personagens,
                b.valor_estimado
            FROM boneca AS b
    
            LEFT JOIN linha AS l
                ON l.idmh = b.linha
    
            LEFT JOIN boneca_personagem AS bp
                ON bp.boneca_id = b.idmh
    
            LEFT JOIN personagem AS p
                ON p.idmh = bp.personagem_id
    
            WHERE (? = '{}' OR l.nome = ANY(?))
              AND (? = '{}' OR p.nome = ANY(?))
    
            GROUP BY
                b.idmh,
                b.nome,
                l.nome,
                b.valor_estimado
    
            ORDER BY b.nome
        """;

        PreparedStatement statement = connection.prepareStatement(sql);

        Array sqlLinhas = connection.createArrayOf(
                "text",
                linhas.toArray()
        );

        Array sqlPersonagens = connection.createArrayOf(
                "text",
                personagens.toArray()
        );

        statement.setArray(1, sqlLinhas);
        statement.setArray(2, sqlLinhas);
        statement.setArray(3, sqlPersonagens);
        statement.setArray(4, sqlPersonagens);

        ResultSet result = statement.executeQuery();

        List<Map<String, Object>> bonecas = new ArrayList<>();

        while (result.next()) {
            Map<String, Object> boneca = new HashMap<>();

            boneca.put("idmh", result.getInt("idmh"));
            boneca.put("nome", result.getString("nome"));
            boneca.put("linha", result.getString("linha"));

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
}
