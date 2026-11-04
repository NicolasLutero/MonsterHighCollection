package collection.servidor.application.crud;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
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

    public Map<String, Object> salvar(OfertaCrudForm form) throws SQLException {
        if (form.valor() == null || form.valor() < 0) {
            throw new IllegalArgumentException("Valor da oferta é obrigatório.");
        }

        if (form.data() == null) {
            throw new IllegalArgumentException("Data da oferta é obrigatória.");
        }

        LinkedHashSet<Integer> bonecasSelecionadas = validarIds(form.bonecas(), "boneca");
        LinkedHashSet<Integer> acessoriosSelecionados = validarIds(form.acessorios(), "acessório");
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

        for (Integer bonecaId : bonecasSelecionadas) {
            daoOferta.relacionarBoneca(oferta.getIdmh(), bonecaId);
        }

        for (Integer acessorioId : acessoriosSelecionados) {
            daoOferta.relacionarAcessorio(oferta.getIdmh(), acessorioId);
        }

        return converterParaMapa(oferta);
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

        List<Integer> bonecas = new ArrayList<>();
        for (Boneca boneca : daoOferta.bonecasNaOferta(oferta.getIdmh())) {
            bonecas.add(boneca.getIdmh());
        }
        mapa.put("bonecas", bonecas);

        List<Integer> acessorios = new ArrayList<>();
        for (Acessorio acessorio : daoOferta.acessoriosNaOferta(oferta.getIdmh())) {
            acessorios.add(acessorio.getIdmh());
        }
        mapa.put("acessorios", acessorios);

        return mapa;
    }

    private Map<String, Object> converterBonecaParaMapa(Boneca boneca) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", boneca.getIdmh());
        mapa.put("nome", boneca.getNome());
        mapa.put("valor_estimado", boneca.getValorEstimado());
        return mapa;
    }

    private Map<String, Object> converterAcessorioParaMapa(Acessorio acessorio) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("idmh", acessorio.getIdmh());
        mapa.put("nome", acessorio.getNome());
        mapa.put("valor_estimado", acessorio.getValorEstimado());
        return mapa;
    }

    private LinkedHashSet<Integer> validarIds(List<Integer> ids, String tipo) {
        LinkedHashSet<Integer> unicos = new LinkedHashSet<>();
        if (ids == null) {
            return unicos;
        }

        for (Integer id : ids) {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Identificador de " + tipo + " inválido.");
            }
            unicos.add(id);
        }
        return unicos;
    }

    private BigDecimal calcularValorPrevisto(
            LinkedHashSet<Integer> bonecaIds,
            LinkedHashSet<Integer> acessorioIds) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;

        for (Integer id : bonecaIds) {
            Boneca boneca = daoBoneca.getByIdmh(id);
            if (boneca == null) {
                throw new IllegalArgumentException("Uma das bonecas selecionadas não foi encontrada.");
            }
            total = total.add(BigDecimal.valueOf(boneca.getValorEstimado()));
        }

        for (Integer id : acessorioIds) {
            Acessorio acessorio = daoAcessorio.getByIdmh(id);
            if (acessorio == null) {
                throw new IllegalArgumentException("Um dos acessórios selecionados não foi encontrado.");
            }
            total = total.add(BigDecimal.valueOf(acessorio.getValorEstimado()));
        }

        return total;
    }

    public record OfertaCrudForm(Integer idmh, Double valor, Double valorPrevisto, LocalDate data, List<Integer> bonecas, List<Integer> acessorios) {}
}
