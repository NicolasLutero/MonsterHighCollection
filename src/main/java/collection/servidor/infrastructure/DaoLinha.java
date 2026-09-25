/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Linha;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
public class DaoLinha {
    
    private Connection connection;
    
    public DaoLinha(Connection connection) {
        this.connection = connection;
    }
    
    public Linha create(String geracao, String nome, int ano) throws SQLException {
        
        String sql = """
            INSERT INTO linha (geracao, nome, ano)
            VALUES (?, ?, ?)
            RETURNING idmh         
        """;
        
        PreparedStatement statement = 
                connection.prepareStatement(sql);
        
        statement.setString(1, geracao);
        statement.setString(2, nome);
        statement.setInt(3, ano);

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        return new Linha(idmh, geracao, nome, ano);
    }
    
    public Linha getById(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, geracao, nome, ano
            FROM linha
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

        Linha linha = new Linha(
                result.getInt("idmh"),
                result.getString("geracao"),
                result.getString("nome"),
                result.getInt("ano")
        );

        result.close();
        statement.close();

        return linha;
    }
    
    public List<Linha> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, geracao, nome, ano
            FROM linha
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Linha> linhas = new ArrayList<>();
        
        while (result.next()) {
            linhas.add(new Linha(
                    result.getInt("idmh"),
                    result.getString("geracao"),
                    result.getString("nome"),
                    result.getInt("ano")
            ));
        }
        
        result.close();
        statement.close();
        
        return linhas;
    }
}
