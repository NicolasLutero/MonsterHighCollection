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
    
    public Acessorio create(String nome, int bonecaIdmh) throws SQLException {
        
        String sql = """
            INSERT INTO acessorio (nome, boneca_idmg)
            VALUES (?, ?)
            RETURNING idmh
        """;
        
        PreparedStatement statement = 
                connection.prepareStatement(sql);
        
        statement.setString(1, nome);
        statement.setInt(2, bonecaIdmh);

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        Boneca boneca = bonecaDAO.getByIdmh(bonecaIdmh);
        
        return new Acessorio(idmh, nome, boneca);
    }
    
    public Acessorio getByIdmh(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, nome, boneca_idmh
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
        
        Boneca boneca = bonecaDAO.getByIdmh(result.getInt("boneca_idmh"));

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
            SELECT idmh, nome, boneca_idmh
            FROM acessorio
        """;
        
        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);
        
        List<Acessorio> acessorios = new ArrayList<>();
        
        while (result.next()) {
            Boneca boneca = bonecaDAO.getByIdmh(result.getInt("boneca_idmh"));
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
