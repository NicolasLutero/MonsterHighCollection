/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Obra;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
public class DaoObra {
    
    private Connection connection;
    
    public DaoObra(Connection connection) {
        this.connection = connection;
    }
    
    public Obra create(String titulo, int ano) throws SQLException {
        
        String sql = """
            INSERT INTO obra (titulo, ano)
            VALUES (?, ?)
            RETURNING idmh         
        """;
        
        PreparedStatement statement = 
                connection.prepareStatement(sql);
        
        statement.setString(1, titulo);
        statement.setInt(2, ano);

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        return new Obra(idmh, titulo, ano);
    }
    
    public Obra getById(int idmh) throws SQLException {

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
    
    public List<Obra> getALL() throws SQLException {
        
        String sql = """
            SELECT idmh, titulo, ano
            FROM obra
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
}
