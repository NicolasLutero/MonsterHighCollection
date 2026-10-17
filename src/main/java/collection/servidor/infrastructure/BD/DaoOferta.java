/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Oferta;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import java.util.LinkedHashMap;
import java.util.Map;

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
        
        return new Oferta(idmh, valor, 0.0, data);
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
                0.0,
                dataOferta
        );

        result.close();
        statement.close();

        return oferta;
    }
    
    public List<Oferta> getAll() throws SQLException {
        
        String sql = """
            SELECT idmh, valor, valor_previsto, data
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
                    result.getDouble("valor_previsto"),
                    dataOferta
            ));
        }
        
        result.close();
        statement.close();
        
        return ofertas;
    }

    public Map<String, Object> montarBodyRequisicao() throws SQLException {

        Map<String, Object> body = new LinkedHashMap<>();

        String sqlOfertas = """
            SELECT idmh, valor, valor_previsto, data
            FROM oferta
            ORDER BY data, idmh
        """;

        String sqlBonecas = """
            SELECT boneca_idmh
            FROM boneca_oferta
            WHERE oferta_idmh = ?
        """;

        String sqlAcessorios = """
            SELECT acessorio_idmh
            FROM acessorio_oferta
            WHERE oferta_idmh = ?
        """;

        try (
                PreparedStatement ofertasStatement =
                        connection.prepareStatement(sqlOfertas);
                ResultSet ofertasResult =
                        ofertasStatement.executeQuery()
        ) {

            while (ofertasResult.next()) {

                int idOferta = ofertasResult.getInt("idmh");

                Map<String, Object> oferta = new LinkedHashMap<>();

                oferta.put(
                        "data",
                        ofertasResult.getDate("data").toLocalDate().toString()
                );

                oferta.put("valor", ofertasResult.getDouble("valor"));

                oferta.put("valor_previsto", ofertasResult.getDouble("valor_previsto"));

                List<String> itens = new ArrayList<>();

                try (
                        PreparedStatement bonecasStatement =
                                connection.prepareStatement(sqlBonecas)
                ) {

                    bonecasStatement.setInt(1, idOferta);

                    try (ResultSet bonecasResult =
                                 bonecasStatement.executeQuery()) {

                        while (bonecasResult.next()) {
                            itens.add(
                                    "B(" +
                                            bonecasResult.getInt("boneca_idmh") +
                                            ")"
                            );
                        }
                    }
                }

                try (
                        PreparedStatement acessoriosStatement =
                                connection.prepareStatement(sqlAcessorios)
                ) {

                    acessoriosStatement.setInt(1, idOferta);

                    try (ResultSet acessoriosResult =
                                 acessoriosStatement.executeQuery()) {

                        while (acessoriosResult.next()) {
                            itens.add(
                                    "A(" +
                                            acessoriosResult.getInt("acessorio_idmh") +
                                            ")"
                            );
                        }
                    }
                }

                oferta.put("itens", itens);

                body.put(String.valueOf(idOferta), oferta);
            }
        }

        return body;
    }
}

