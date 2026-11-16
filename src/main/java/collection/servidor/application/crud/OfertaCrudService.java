package collection.servidor.application.crud;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Service
public class OfertaCrudService {

    private final DaoOferta daoOferta;
    private final DaoBoneca daoBoneca;
    private final DaoAcessorio daoAcessorio;

    public OfertaCrudService(DaoOferta daoOferta, DaoBoneca daoBoneca, DaoAcessorio daoAcessorio) {
        this.daoOferta = daoOferta;
        this.daoBoneca = daoBoneca;
        this.daoAcessorio = daoAcessorio;
    }

    public List<Map<String, Object>> listarOfertas() throws SQLException {
        return daoOferta.getAllDetalhado();
    }

    public List<Map<String, Object>> listarBonecas() throws SQLException {
        return daoBoneca.getAll().stream()
                .map(this::converterBonecaParaMapa)
                .toList();
    }

    public List<Map<String, Object>> listarAcessorios() throws SQLException {
        return daoAcessorio.getAll().stream()
                .map(this::converterAcessorioParaMapa)
                .toList();
    }

    @Transactional
    public Map<String, Object> salvar(OfertaCrudForm form) throws SQLException {
        if (form.valor() == null || !Double.isFinite(form.valor()) || form.valor() < 0) {
            throw new IllegalArgumentException("Valor da oferta é obrigatório.");
        }

        if (form.data() == null) {
            throw new IllegalArgumentException("Data da oferta é obrigatória.");
        }

        List<ItemSelecionado> bonecasSelecionadas = validarItens(form.bonecas(), "boneca");
        List<ItemSelecionado> acessoriosSelecionados = validarItens(form.acessorios(), "acessório");
        BigDecimal valorPrevisto = calcularValorPrevisto(bonecasSelecionadas, acessoriosSelecionados);

        Oferta oferta;

        if (form.idmh() != null && form.idmh() > 0) {
            daoOferta.atualizar(form.idmh(), form.valor(), valorPrevisto.doubleValue(), form.data());
            daoOferta.removerAssociacoesBonecas(form.idmh());
            daoOferta.removerAssociacoesAcessorios(form.idmh());
            oferta = daoOferta.getByIdmh(form.idmh());
        } else {
            oferta = daoOferta.create(form.valor(), form.data(), valorPrevisto.doubleValue());
        }

        for (ItemSelecionado boneca : bonecasSelecionadas) {
            daoOferta.relacionarBoneca(
                    oferta.getIdmh(), boneca.idmh(), BigDecimal.valueOf(boneca.conservacao()));
        }

        for (ItemSelecionado acessorio : acessoriosSelecionados) {
            daoOferta.relacionarAcessorio(
                    oferta.getIdmh(), acessorio.idmh(), BigDecimal.valueOf(acessorio.conservacao()));
        }

        return converterParaMapa(oferta);
    }

    public BigDecimal estimar(OfertaEstimativaForm form) throws SQLException {
        List<ItemSelecionado> bonecas = validarItens(form.bonecas(), "boneca");
        List<ItemSelecionado> acessorios = validarItens(form.acessorios(), "acessório");
        if (bonecas.isEmpty() && acessorios.isEmpty()) {
            throw new IllegalArgumentException("Adicione ao menos um item para calcular a estimativa.");
        }
        return calcularValorPrevisto(bonecas, acessorios);
    }

    public void excluir(int idmh) throws SQLException {
        daoOferta.excluir(idmh);
    }

    private Map<String, Object> converterParaMapa(Oferta oferta) throws SQLException {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", oferta.getIdmh());
        mapa.put("valor", oferta.getValor());
        mapa.put("valor_previsto", oferta.getValorPrevisto());
        mapa.put("data", oferta.getData() != null ? oferta.getData().toString() : null);

        mapa.put("bonecas", daoOferta.bonecasComConservacaoNaOferta(oferta.getIdmh()));
        mapa.put("acessorios", daoOferta.acessoriosComConservacaoNaOferta(oferta.getIdmh()));

        return mapa;
    }

    private Map<String, Object> converterBonecaParaMapa(Boneca boneca) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", boneca.getIdmh());
        mapa.put("nome", boneca.getNome());
        mapa.put("valor_estimado", boneca.getValorEstimado());
        mapa.put("variacao_7_dias", boneca.getVariacao7Dias());
        return mapa;
    }

    private Map<String, Object> converterAcessorioParaMapa(Acessorio acessorio) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", acessorio.getIdmh());
        mapa.put("nome", acessorio.getNome());
        mapa.put("valor_estimado", acessorio.getValorEstimado());
        mapa.put("variacao_7_dias", acessorio.getVariacao7Dias());
        return mapa;
    }

    private List<ItemSelecionado> validarItens(List<ItemOfertaForm> itens, String tipo) {
        List<ItemSelecionado> selecionados = new ArrayList<>();
        if (itens == null) {
            return selecionados;
        }

        for (ItemOfertaForm item : itens) {
            if (item == null || item.idmh() == null || item.idmh() <= 0) {
                throw new IllegalArgumentException("Identificador de " + tipo + " inválido.");
            }
            if (item.conservacao() == null || !Double.isFinite(item.conservacao())
                    || item.conservacao() < 0 || item.conservacao() > 1) {
                throw new IllegalArgumentException("A conservação de cada " + tipo + " deve estar entre 0 e 1.");
            }
            selecionados.add(new ItemSelecionado(item.idmh(), item.conservacao()));
        }
        return selecionados;
    }

    private BigDecimal calcularValorPrevisto(
            List<ItemSelecionado> bonecas,
            List<ItemSelecionado> acessorios) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;

        for (ItemSelecionado item : bonecas) {
            Boneca boneca = daoBoneca.getByIdmh(item.idmh());
            if (boneca == null) {
                throw new IllegalArgumentException("Uma das bonecas selecionadas não foi encontrada.");
            }
            total = total.add(BigDecimal.valueOf(boneca.getValorEstimado())
                    .multiply(BigDecimal.valueOf(item.conservacao())));
        }

        for (ItemSelecionado item : acessorios) {
            Acessorio acessorio = daoAcessorio.getByIdmh(item.idmh());
            if (acessorio == null) {
                throw new IllegalArgumentException("Um dos acessórios selecionados não foi encontrado.");
            }
            total = total.add(BigDecimal.valueOf(acessorio.getValorEstimado())
                    .multiply(BigDecimal.valueOf(item.conservacao())));
        }

        return total;
    }

    public record OfertaCrudForm(
            Integer idmh,
            Double valor,
            LocalDate data,
            List<ItemOfertaForm> bonecas,
            List<ItemOfertaForm> acessorios) {}

    public record OfertaEstimativaForm(
            List<ItemOfertaForm> bonecas,
            List<ItemOfertaForm> acessorios) {}

    public record ItemOfertaForm(Integer idmh, Double conservacao) {}

    private record ItemSelecionado(Integer idmh, double conservacao) {}
}
