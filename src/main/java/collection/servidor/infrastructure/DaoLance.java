/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Lance;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
@Repository
public class DaoLance {
    
    private Connection connection;
    
    public DaoLance(Connection connection) {
        this.connection = connection;
    }
    
    public Lance create(double valor, LocalDate data) throws SQLException {
        
        String sql = """
            INSERT INTO lance (valor, data_lance)
            VALUES (?, ?)
            RETURNING idmh         
        """;
        
        PreparedStatement statement = 
                connection.prepareStatement(sql);
        
        statement.setDouble(1, valor);
        statement.setDate(2, Date.valueOf(data));

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        return new Lance(idmh, valor, data);
    }
    
    public Lance getById(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, valor, data_lance
            FROM lance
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
        
        LocalDate dataLance = result.getDate("data_lance").toLocalDate();
        
        Lance lance = new Lance(
                result.getInt("idmh"),
                result.getDouble("valor"),
                dataLance
        );

        result.close();
        statement.close();

        return lance;
    }
    
    public List<Lance> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, valor, data_lance
            FROM lance
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Lance> lances = new ArrayList<>();
        
        while (result.next()) {
            LocalDate dataLance = result.getDate("data_lance").toLocalDate();
            lances.add(new Lance(
                    result.getInt("idmh"),
                    result.getDouble("valor"),
                    dataLance
            ));
        }
        
        result.close();
        statement.close();
        
        return lances;
    }
}

