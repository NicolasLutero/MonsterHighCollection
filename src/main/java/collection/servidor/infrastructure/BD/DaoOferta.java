/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Colecao;
import collection.servidor.domain.Oferta;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author henri
 */
@Repository
public class DaoOferta {
    
    private final Connection connection;
    private final DaoColecao colecaoDAO;
    private final DaoBoneca bonecaDAO;
    
    public DaoOferta(Connection connection) {
        this.connection = connection;
        this.colecaoDAO = new DaoColecao(connection);
        this.bonecaDAO = new DaoBoneca(connection);
    }
    
    public Oferta create(double valor, LocalDate data) throws SQLException {
        String sql = """
            INSERT INTO oferta (valor, data)
            VALUES (?, ?)
            RETURNING idmh
        """;
        
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setDouble(1, valor);
        statement.setDate(2, Date.valueOf(data));

        ResultSet result = statement.executeQuery();
        result.next();
        int idmh = result.getInt("idmh");

        result.close();
        statement.close();
        
        return new Oferta(idmh, valor, 0.0, data);
    }

    public Oferta create(double valor, LocalDate data, double valorPrevisto) throws SQLException {
        String sql = """
            INSERT INTO oferta (valor, valor_previsto, data)
            VALUES (?, ?, ?)
            RETURNING idmh
        """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, valor);
            statement.setDouble(2, valorPrevisto);
            statement.setDate(3, Date.valueOf(data));

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return new Oferta(result.getInt("idmh"), valor, valorPrevisto, data);
            }
        }
    }

    public void atualizar(int idmh, double valor, Double valorPrevisto, LocalDate data) throws SQLException {
        String sql = """
            UPDATE oferta
            SET valor = ?, valor_previsto = ?, data = ?
            WHERE idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setDouble(1, valor);
        if (valorPrevisto == null) {
            statement.setNull(2, Types.DOUBLE);
        } else {
            statement.setDouble(2, valorPrevisto);
        }
        statement.setDate(3, Date.valueOf(data));
        statement.setInt(4, idmh);
        statement.executeUpdate();
        statement.close();
    }

    public void excluir(int idmh) throws SQLException {
        removerAssociacoesAcessorios(idmh);
        removerAssociacoesBonecas(idmh);

        String sql = "DELETE FROM oferta WHERE idmh = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, idmh);
        statement.executeUpdate();
        statement.close();
    }
    
    public Oferta getByIdmh(int idmh) throws SQLException {

        String sql = """
            SELECT idmh, valor, valor_previsto, data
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
                result.getDouble("valor_previsto"),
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
            ORDER BY data DESC, idmh DESC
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

    public List<Map<String, Object>> getAllDetalhado() throws SQLException {
        String sql = """
            SELECT o.idmh,
                   o.valor,
                   o.valor_previsto,
                   o.data,
                   array_agg(DISTINCT b.idmh ORDER BY b.idmh)
                       FILTER (WHERE b.idmh IS NOT NULL) AS bonecas,
                   array_agg(DISTINCT a.idmh ORDER BY a.idmh)
                       FILTER (WHERE a.idmh IS NOT NULL) AS acessorios
            FROM oferta o
            LEFT JOIN boneca_oferta bo ON bo.oferta_idmh = o.idmh
            LEFT JOIN boneca b ON b.idmh = bo.boneca_idmh
            LEFT JOIN acessorio_oferta ao ON ao.oferta_idmh = o.idmh
            LEFT JOIN acessorio a ON a.idmh = ao.acessorio_idmh
            GROUP BY o.idmh, o.valor, o.valor_previsto, o.data
            ORDER BY o.data DESC, o.idmh DESC
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery();

        List<Map<String, Object>> ofertas = new ArrayList<>();
        while (result.next()) {
            Map<String, Object> oferta = new LinkedHashMap<>();
            oferta.put("idmh", result.getInt("idmh"));
            oferta.put("valor", result.getDouble("valor"));
            oferta.put("valor_previsto", result.getObject("valor_previsto"));
            oferta.put("data", result.getDate("data").toLocalDate().toString());

            List<Integer> bonecas = new ArrayList<>();
            Array bonecasArray = result.getArray("bonecas");
            if (bonecasArray != null) {
                Object[] ids = (Object[]) bonecasArray.getArray();
                for (Object id : ids) {
                    bonecas.add((Integer) id);
                }
            }
            oferta.put("bonecas", bonecas);

            List<Integer> acessorios = new ArrayList<>();
            Array acessoriosArray = result.getArray("acessorios");
            if (acessoriosArray != null) {
                Object[] ids = (Object[]) acessoriosArray.getArray();
                for (Object id : ids) {
                    acessorios.add((Integer) id);
                }
            }
            oferta.put("acessorios", acessorios);

            ofertas.add(oferta);
        }

        result.close();
        statement.close();
        return ofertas;
    }

    public List<Oferta> getByAcessorio(int acessorioIdmh) throws SQLException {

        String sql = """
            SELECT
                o.idmh,
                o.valor,
                o.valor_previsto,
                o.data
            FROM oferta AS o
                INNER JOIN acessorio_oferta AS ao ON ao.oferta_idmh = o.idmh
            WHERE ao.acessorio_idmh = ?
        """;

        PreparedStatement statement =
                connection.prepareStatement(sql);

        statement.setInt(1, acessorioIdmh);
        ResultSet result = statement.executeQuery();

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

    public List<Oferta> getByBoneca(int bonecaIdmh) throws SQLException {

        String sql = """
            SELECT
                o.idmh,
                o.valor,
                o.valor_previsto,
                o.data
            FROM oferta AS o
                INNER JOIN boneca_oferta AS bo ON bo.oferta_idmh = o.idmh
            WHERE bo.boneca_idmh = ?
        """;

        PreparedStatement statement =
                connection.prepareStatement(sql);

        statement.setInt(1, bonecaIdmh);
        ResultSet result = statement.executeQuery();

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
                            itens.add("B(" + bonecasResult.getInt("boneca_idmh") + ")");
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
                            itens.add("A(" + acessoriosResult.getInt("acessorio_idmh") + ")");
                        }
                    }
                }

                oferta.put("itens", itens);

                body.put(String.valueOf(idOferta), oferta);
            }
        }

        return body;
    }

    public void relacionarAcessorio(int ofertaIdmh, int acessorioIdmh) throws SQLException {
        String sql = """
            INSERT INTO acessorio_oferta (acessorio_idmh, oferta_idmh)
            VALUES (?, ?)
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, acessorioIdmh);
        statement.setInt(2, ofertaIdmh);
        statement.executeUpdate();
        statement.close();
    }

    public void relacionarBoneca(int ofertaIdmh, int bonecaIdmh) throws SQLException {
        String sql = """
            INSERT INTO boneca_oferta (boneca_idmh, oferta_idmh)
            VALUES (?, ?)
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, bonecaIdmh);
        statement.setInt(2, ofertaIdmh);
        statement.executeUpdate();
        statement.close();
    }

    public void removerAssociacoesBonecas(int ofertaIdmh) throws SQLException {
        String sql = "DELETE FROM boneca_oferta WHERE oferta_idmh = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ofertaIdmh);
        statement.executeUpdate();
        statement.close();
    }

    public void removerAssociacoesAcessorios(int ofertaIdmh) throws SQLException {
        String sql = "DELETE FROM acessorio_oferta WHERE oferta_idmh = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ofertaIdmh);
        statement.executeUpdate();
        statement.close();
    }

    public void atualizarValoresPrevistosPelosItens() throws SQLException {
        String sql = """
            UPDATE oferta AS o
            SET valor_previsto =
                COALESCE((
                    SELECT SUM(b.valor_estimado)
                    FROM boneca_oferta AS bo
                    INNER JOIN boneca AS b ON b.idmh = bo.boneca_idmh
                    WHERE bo.oferta_idmh = o.idmh
                ), 0)
                +
                COALESCE((
                    SELECT SUM(a.valor_estimado)
                    FROM acessorio_oferta AS ao
                    INNER JOIN acessorio AS a ON a.idmh = ao.acessorio_idmh
                    WHERE ao.oferta_idmh = o.idmh
                ), 0)
        """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }

    public List<Boneca> bonecasNaOferta(int ofertaIdmh) throws SQLException {
        String sql = """
            SELECT
                b.idmh,
                b.nome,
                b.colecao_idmh,
                b.valor_estimado
            FROM boneca AS b
                INNER JOIN boneca_oferta AS bo ON bo.boneca_idmh = b.idmh
            WHERE bo.oferta_idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ofertaIdmh);
        ResultSet result = statement.executeQuery();

        List<Boneca> bonecas = new ArrayList<>();
        while (result.next()) {
            Colecao colecao = colecaoDAO.getByIdmh(result.getInt("colecao_idmh"));
            bonecas.add(new Boneca(
                    result.getInt("idmh"),
                    result.getString("nome"),
                    colecao,
                    result.getDouble("valor_estimado")
            ));
        }

        result.close();
        statement.close();

        return bonecas;
    }

    public List<Acessorio> acessoriosNaOferta(int ofertaIdmh) throws SQLException {
        String sql = """
            SELECT
                a.idmh,
                a.nome,
                a.boneca_idmh,
                a.valor_estimado
            FROM acessorio AS a
                INNER JOIN acessorio_oferta AS ao ON ao.acessorio_idmh = a.idmh
            WHERE ao.oferta_idmh = ?
        """;

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ofertaIdmh);
        ResultSet result = statement.executeQuery();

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
}
