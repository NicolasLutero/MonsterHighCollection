/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Colecao;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
@Repository
public class DaoColecao {
    
    private final Connection connection;
    
    public DaoColecao(Connection connection) {
        this.connection = connection;
    }
    
    public Colecao create(int geracao, String nome, int ano) throws SQLException {
        String sql = """
            INSERT INTO colecao (geracao, nome, ano)
            VALUES (?, ?, ?)
            RETURNING idmh
        """;
        
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, geracao);
        statement.setString(2, nome);
        statement.setInt(3, ano);

        ResultSet result = statement.executeQuery();
        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        return new Colecao(idmh, String.valueOf(geracao), nome, ano);
    }

    public void atualizar(int idmh, int geracao, String nome, int ano) throws SQLException {
        String sql = """
            UPDATE colecao
            SET geracao = ?, nome = ?, ano = ?
            WHERE idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, geracao);
        statement.setString(2, nome);
        statement.setInt(3, ano);
        statement.setInt(4, idmh);
        statement.executeUpdate();
        statement.close();
    }

    public void excluir(int idmh) throws SQLException {
        String sql = "DELETE FROM colecao WHERE idmh = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, idmh);
        statement.executeUpdate();
        statement.close();
    }

    public List<Integer> getAnosColecoes() throws SQLException {

        String sql = """
            SELECT DISTINCT ano
            FROM colecao
            ORDER BY ano DESC
        """;

        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);

        List<Integer> anos = new ArrayList<>();

        while (result.next()) {
            anos.add(result.getInt("ano"));
        }

        result.close();
        statement.close();

        return anos;
    }
    
    public Colecao getByIdmh(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, geracao, nome, ano
            FROM colecao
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

        Colecao colecao = new Colecao(
                result.getInt("idmh"),
                String.valueOf(result.getInt("geracao")),
                result.getString("nome"),
                result.getInt("ano")
        );

        result.close();
        statement.close();

        return colecao;
    }
    
    public List<Colecao> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, geracao, nome, ano
            FROM colecao
            ORDER BY nome
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Colecao> colecoes = new ArrayList<>();
        
        while (result.next()) {
            colecoes.add(new Colecao(
                    result.getInt("idmh"),
                    String.valueOf(result.getInt("geracao")),
                    result.getString("nome"),
                    result.getInt("ano")
            ));
        }
        
        result.close();
        statement.close();
        
        return colecoes;
    }

    public List<String> getAllNome() throws SQLException {

        String sql = """
            SELECT DISTINCT l.nome
            FROM colecao l
            ORDER BY l.nome
        """;

        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);

        List<String> colecoes = new ArrayList<>();

        while (result.next()) {
            colecoes.add(result.getString("nome"));
        }

        result.close();
        statement.close();

        return colecoes;
    }

    public List<String> getByObras(List<String> obras) throws SQLException {

        if (obras == null || obras.isEmpty()) {
            return new ArrayList<>();
        }

        String placeholders = String.join(", ",
                java.util.Collections.nCopies(obras.size(), "?"));

        String sql = """
            SELECT DISTINCT l.nome
            FROM obra o
            JOIN colecao_obra co ON co.obra_idmh = o.idmh
            JOIN colecao l ON l.idmh = co.colecao_idmh
            WHERE o.titulo IN (%s)
            ORDER BY l.nome
        """.formatted(placeholders);

        PreparedStatement statement =
                connection.prepareStatement(sql);

        for (int i = 0; i < obras.size(); i++) {
            statement.setString(i + 1, obras.get(i));
        }

        ResultSet result = statement.executeQuery();

        List<String> colecoes = new ArrayList<>();

        while (result.next()) {
            colecoes.add(result.getString("nome"));
        }

        result.close();
        statement.close();

        return colecoes;
    }
}
