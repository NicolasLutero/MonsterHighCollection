/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Oferta;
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
public class DaoOferta {
    
    private Connection connection;
    
    public DaoOferta(Connection connection) {
        this.connection = connection;
    }
    
    public Oferta create(double valor, LocalDate data) throws SQLException {
        
        String sql = """
            INSERT INTO oferta (valor, data)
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
        
        return new Oferta(idmh, valor, data);
    }
    
    public Oferta getByIdmh(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, valor, data
            FROM oferta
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
        
        LocalDate dataOferta = result.getDate("data").toLocalDate();
        
        Oferta oferta = new Oferta(
                result.getInt("idmh"),
                result.getDouble("valor"),
                dataOferta
        );

        result.close();
        statement.close();

        return oferta;
    }
    
    public List<Oferta> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, valor, data
            FROM oferta
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Oferta> ofertas = new ArrayList<>();
        
        while (result.next()) {
            LocalDate dataOferta = result.getDate("data").toLocalDate();
            ofertas.add(new Oferta(
                    result.getInt("idmh"),
                    result.getDouble("valor"),
                    dataOferta
            ));
        }
        
        result.close();
        statement.close();
        
        return ofertas;
    }
}

