package collection.servidor.application;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Colecao;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RankingService {

    private final DaoBoneca daoBoneca;
    private final DaoAcessorio daoAcessorio;
    private final DaoOferta daoOferta;

    public RankingService(
            DaoBoneca daoBoneca,
            DaoAcessorio daoAcessorio,
            DaoOferta daoOferta) {
        this.daoBoneca = daoBoneca;
        this.daoAcessorio = daoAcessorio;
        this.daoOferta = daoOferta;
    }

    public Map<String, Object> obterRankings() {
        try {
            List<Map<String, Object>> bonecas = new ArrayList<>(daoBoneca.getAll().stream()
                    .map(this::mapearBoneca)
                    .toList());
            List<Map<String, Object>> acessorios = new ArrayList<>(daoAcessorio.getAll().stream()
                    .map(this::mapearAcessorio)
                    .toList());
            Map<Integer, Map<String, Object>> itensPorOferta =
                    daoOferta.getItensDetalhadosPorOferta();
            List<Map<String, Object>> ofertas = new ArrayList<>(daoOferta.getAll().stream()
                    .map(oferta -> mapearOferta(oferta, itensPorOferta))
                    .toList());

            ordenar(bonecas);
            ordenar(acessorios);
            ordenar(ofertas);

            Map<String, Object> resultado = new HashMap<>();
            resultado.put("ofertas", ofertas);
            resultado.put("bonecas", bonecas);
            resultado.put("acessorios", acessorios);
            return resultado;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao consultar os rankings de valores.", e);
        }
    }

    private Map<String, Object> mapearBoneca(Boneca boneca) {
        Map<String, Object> item = new HashMap<>();
        item.put("idmh", boneca.getIdmh());
        item.put("nome", boneca.getNome());
        item.put("linha", boneca.getColecao() == null ? null : boneca.getColecao().getNome());
        adicionarValoresTemporais(item, boneca.getValorEstimado(), boneca.getVariacao7Dias());
        return item;
    }

    private Map<String, Object> mapearAcessorio(Acessorio acessorio) {
        Boneca boneca = acessorio.getBoneca();
        Colecao colecao = boneca == null ? null : boneca.getColecao();
        Map<String, Object> item = new HashMap<>();
        item.put("idmh", acessorio.getIdmh());
        item.put("nome", acessorio.getNome());
        item.put("boneca", boneca == null ? null : boneca.getNome());
        item.put("linha", colecao == null ? null : colecao.getNome());
        adicionarValoresTemporais(item, acessorio.getValorEstimado(), acessorio.getVariacao7Dias());
        return item;
    }

    private Map<String, Object> mapearOferta(
            Oferta oferta, Map<Integer, Map<String, Object>> itensPorOferta) {
        Map<String, Object> item = new HashMap<>();
        item.put("idmh", oferta.getIdmh());
        item.put("data", oferta.getData());
        item.put("valor_real", oferta.getValor());
        item.put("itens", descreverItens(itensPorOferta.get(oferta.getIdmh())));
        adicionarValoresTemporais(item, oferta.getValorPrevisto(), oferta.getVariacao7Dias());
        return item;
    }

    private List<String> descreverItens(Map<String, Object> itens) {
        if (itens == null) {
            return List.of();
        }
        List<String> descricoes = new ArrayList<>();
        adicionarDescricoes(descricoes, itens.get("bonecas"), false);
        adicionarDescricoes(descricoes, itens.get("acessorios"), true);
        return descricoes;
    }

    private void adicionarDescricoes(
            List<String> descricoes, Object itens, boolean acessorio) {
        if (!(itens instanceof List<?> lista)) {
            return;
        }
        for (Object item : lista) {
            if (!(item instanceof Map<?, ?> mapa)) {
                continue;
            }
            Object nome = mapa.get("nome");
            if (!(nome instanceof String nomeItem)) {
                continue;
            }
            if (acessorio && mapa.get("boneca") instanceof Map<?, ?> boneca
                    && boneca.get("nome") instanceof String nomeBoneca) {
                descricoes.add(nomeItem + " (" + nomeBoneca + ")");
            } else {
                descricoes.add(nomeItem);
            }
        }
    }

    private void adicionarValoresTemporais(
            Map<String, Object> item, double atual, Double variacao) {
        item.put("valor_previsto_atual", atual);
        item.put("variacao_7_dias", variacao);
        item.put("valor_previsto_7_dias",
                variacao == null ? null : atual - variacao);
    }

    private void ordenar(List<Map<String, Object>> itens) {
        itens.sort(Comparator
                .comparing((Map<String, Object> item) -> (Double) item.get("variacao_7_dias"),
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(item -> String.valueOf(item.get("nome")))
                .thenComparingInt(item -> (Integer) item.get("idmh")));
    }
}
