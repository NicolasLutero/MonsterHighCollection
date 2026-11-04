/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Obra;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
@Repository
public class DaoObra {
    
    private final Connection connection;
    
    public DaoObra(Connection connection) {
        this.connection = connection;
    }
    
    public Obra create(String titulo, int ano) throws SQLException {
        String sql = """
            INSERT INTO obra (titulo, ano)
            VALUES (?, ?)
            RETURNING idmh
        """;
        
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, titulo);
        statement.setInt(2, ano);

        ResultSet result = statement.executeQuery();
        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        return new Obra(idmh, titulo, ano);
    }

    public void atualizar(int idmh, String titulo, int ano) throws SQLException {
        String sql = """
            UPDATE obra
            SET titulo = ?, ano = ?
            WHERE idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, titulo);
        statement.setInt(2, ano);
        statement.setInt(3, idmh);
        statement.executeUpdate();
        statement.close();
    }

    public void excluir(int idmh) throws SQLException {
        String sql = "DELETE FROM obra WHERE idmh = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, idmh);
        statement.executeUpdate();
        statement.close();
    }
    
    public Obra getByIdmh(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, titulo, ano
            FROM obra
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

        Obra obra = new Obra(
                result.getInt("idmh"),
                result.getString("titulo"),
                result.getInt("ano")
        );

        result.close();
        statement.close();

        return obra;
    }
    
    public List<Obra> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, titulo, ano
            FROM obra
            ORDER BY titulo
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Obra> obras = new ArrayList<>();
        
        while (result.next()) {
            obras.add(new Obra(
                    result.getInt("idmh"),
                    result.getString("titulo"),
                    result.getInt("ano")
            ));
        }
        
        result.close();
        statement.close();
        
        return obras;
    }

    public List<String> getAllNome() throws SQLException {

        String sql = """
            SELECT DISTINCT o.titulo
            FROM obra o
            ORDER BY o.titulo
        """;

        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);

        List<String> obras = new ArrayList<>();

        while (result.next()) {
            obras.add(result.getString("titulo"));
        }

        result.close();
        statement.close();

        return obras;
    }

    public List<String> getByColecaoNosAnos(List<Integer> anos) throws SQLException {

        if (anos == null || anos.isEmpty()) {
            return new ArrayList<>();
        }

        String placeholders = String.join(", ",
                java.util.Collections.nCopies(anos.size(), "?"));

        String sql = """
            SELECT DISTINCT o.titulo
            FROM obra o
            JOIN colecao_obra co ON co.obra_idmh = o.idmh
            JOIN colecao c ON c.idmh = co.colecao_idmh
            WHERE c.ano IN (%s)
            ORDER BY o.titulo
        """.formatted(placeholders);

        PreparedStatement statement =
                connection.prepareStatement(sql);

        for (int i = 0; i < anos.size(); i++) {
            statement.setInt(i + 1, anos.get(i));
        }

        ResultSet result = statement.executeQuery();

        List<String> obras = new ArrayList<>();

        while (result.next()) {
            obras.add(result.getString("titulo"));
        }

        result.close();
        statement.close();

        return obras;
    }
}
