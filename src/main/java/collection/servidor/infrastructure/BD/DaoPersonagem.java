/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Personagem;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author henri
 */
@Repository
public class DaoPersonagem {

    private final Connection connection;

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

    public void atualizar(int idmh, String nome) throws SQLException {
        String sql = """
            UPDATE personagem
            SET nome = ?
            WHERE idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, nome);
        statement.setInt(2, idmh);
        statement.executeUpdate();
        statement.close();
    }

    public void excluir(int idmh) throws SQLException {
        String sql = "DELETE FROM personagem WHERE idmh = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, idmh);
        statement.executeUpdate();
        statement.close();
    }

    public Personagem getByIdmh(int idmh) throws SQLException {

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
            ORDER BY nome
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

    public List<String> getAllNome() throws SQLException {

        String sql = """
            SELECT DISTINCT p.nome
            FROM personagem p
            ORDER BY p.nome
        """;

        Statement statement = connection.createStatement();
        ResultSet result = statement.executeQuery(sql);

        List<String> personagens = new ArrayList<>();

        while (result.next()) {
            personagens.add(result.getString("nome"));
        }

        result.close();
        statement.close();

        return personagens;
    }

    public List<String> getByColecoes(List<String> colecoes) throws SQLException {

        if (colecoes == null || colecoes.isEmpty()) {
            return new ArrayList<>();
        }

        String placeholders = String.join(", ",
                java.util.Collections.nCopies(colecoes.size(), "?"));

        String sql = """
            SELECT DISTINCT p.nome
            FROM colecao AS c
            INNER JOIN boneca AS b ON b.colecao_idmh = c.idmh
            INNER JOIN boneca_personagem AS bp
                ON bp.boneca_idmh = b.idmh
            INNER JOIN personagem AS p
                ON bp.personagem_idmh = p.idmh
            WHERE c.nome IN (%s)
            ORDER BY p.nome
        """.formatted(placeholders);

        PreparedStatement statement =
                connection.prepareStatement(sql);

        for (int i = 0; i < colecoes.size(); i++) {
            statement.setString(i + 1, colecoes.get(i));
        }

        ResultSet result = statement.executeQuery();

        List<String> personagens = new ArrayList<>();

        while (result.next()) {
            personagens.add(result.getString("nome"));
        }

        result.close();
        statement.close();

        return personagens;
    }
}