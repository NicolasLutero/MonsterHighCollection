/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Boneca;
import collection.servidor.domain.Linha;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
public class DaoBoneca {
    
    private Connection connection; 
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
}
