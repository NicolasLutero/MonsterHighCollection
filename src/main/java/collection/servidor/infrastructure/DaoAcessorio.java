/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
@Repository
public class DaoAcessorio {
    
    private Connection connection;
    private DaoBoneca bonecaDAO;
    
    public DaoAcessorio(Connection connection) {
        this.connection = connection;
        this.bonecaDAO = new DaoBoneca(connection);
    }
    
    public Acessorio create(String nome, int idmhBoneca) throws SQLException {
        
        String sql = """
            INSERT INTO acessorio (nome, idmh_boneca)
            VALUES (?, ?)
            RETURNING idmh         
        """;
        
        PreparedStatement statement = 
                connection.prepareStatement(sql);
        
        statement.setString(1, nome);
        statement.setInt(2, idmhBoneca);

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        Boneca boneca = bonecaDAO.getById(idmhBoneca);
        
        return new Acessorio(idmh, nome, boneca);
    }
    
    public Acessorio getById(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, nome, idmh_boneca
            FROM acessorio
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
        
        Boneca boneca = bonecaDAO.getById(result.getInt("idmh_boneca"));

        Acessorio acessorio = new Acessorio(
                result.getInt("idmh"),
                result.getString("nome"),
                boneca
        );

        result.close();
        statement.close();

        return acessorio;
    }
    
    public List<Acessorio> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, nome, idmh_boneca
            FROM acessorio
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Acessorio> acessorios = new ArrayList<>();
        
        while (result.next()) {
            Boneca boneca = bonecaDAO.getById(result.getInt("idmh_boneca"));
            acessorios.add(new Acessorio(
                    result.getInt("idmh"),
                    result.getString("nome"),
                    boneca
            ));
        }
        
        result.close();
        statement.close();
        
        return acessorios;
    }
}
