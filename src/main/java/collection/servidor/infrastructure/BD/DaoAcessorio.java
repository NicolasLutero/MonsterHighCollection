/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        
        return new Acessorio(idmh, nome, boneca, 0.0);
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
                boneca,
                result.getDouble("valor_estimado")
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
                    boneca,
                    result.getDouble("valor_estimado")
            ));
        }
        
        result.close();
        statement.close();
        
        return acessorios;
    }

    public List<Map<String, Object>> getByBonecaNome(String nomeBoneca) throws SQLException {

        String sql = """
            SELECT a.*
            FROM acessorio AS a
            	INNER JOIN boneca AS b ON b.idmh = a.boneca_idmh
            WHERE b.nome = ?;
        """;
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, nomeBoneca);

        ResultSet result = statement.executeQuery();
        List<Map<String, Object>> acessorios = new ArrayList<>();
        while (result.next()) {
            Map<String, Object> acessorio = new HashMap<>();
            acessorio.put("idmh", result.getInt("idmh"));
            acessorio.put("nome", result.getString("nome"));
            acessorio.put("boneca_idmh", result.getInt("boneca_idmh"));
            acessorio.put("valor_estimado", result.getDouble("valor_estimado"));
            acessorios.add(acessorio);
        }

        result.close();
        statement.close();

        return acessorios;
    }

    public void atualizarValoresEstimados(
            Map<Integer, Float> valores) throws SQLException {

        String sql = """
            UPDATE acessorio
            SET valor_estimado = ?
            WHERE idmh = ?
        """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (Map.Entry<Integer, Float> entrada : valores.entrySet()) {
                statement.setFloat(1, entrada.getValue());
                statement.setInt(2, entrada.getKey());
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }
}
