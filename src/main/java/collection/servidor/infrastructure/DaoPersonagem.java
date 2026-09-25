/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure;

import collection.servidor.domain.Personagem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
public class DaoPersonagem {

    private Connection connection;

    public DaoPersonagem(Connection connection) {
        this.connection = connection;
    }

    public Personagem create(String nome) throws SQLException {

        String sql = """
            INSERT INTO personagem (nome)
            VALUES (?)
            RETURNING idmh
        """;

        PreparedStatement statement =
                connection.prepareStatement(sql);

        statement.setString(1, nome);

        ResultSet result = statement.executeQuery();

        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();

        return new Personagem(idmh, nome);
    }

    public Personagem getById(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, nome
            FROM personagem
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

        Personagem personagem = new Personagem(
                result.getInt("idmh"),
                result.getString("nome")
        );

        result.close();
        statement.close();

        return personagem;
    }

    public List<Personagem> getAll() throws SQLException {

        String sql = """
            SELECT idmh, nome
            FROM personagem
        """;

        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);

        List<Personagem> personagens = new ArrayList<>();

        while (result.next()) {
            personagens.add(new Personagem(
                    result.getInt("idmh"),
                    result.getString("nome")
            ));
        }

        result.close();
        statement.close();

        return personagens;
    }
}