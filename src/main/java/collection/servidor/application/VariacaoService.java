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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
public class VariacaoService {

    private final DaoBoneca daoBoneca;
    private final DaoAcessorio daoAcessorio;
    private final DaoOferta daoOferta;

    public VariacaoService(DaoBoneca daoBoneca, DaoAcessorio daoAcessorio, DaoOferta daoOferta) {
        this.daoBoneca = daoBoneca;
        this.daoAcessorio = daoAcessorio;
        this.daoOferta = daoOferta;
    }

    public Map<String, Object> maioresVariacoes(int quantidadeBonecas, int quantidadeAcessorios,
                                                int quantidadeOfertas) {
        if (quantidadeBonecas < 0 || quantidadeAcessorios < 0 || quantidadeOfertas < 0) {
            throw new IllegalArgumentException("As quantidades devem ser maiores ou iguais a zero.");
        }

        try {
            List<Boneca> bonecas = daoBoneca.getAll();
            List<Acessorio> acessorios = daoAcessorio.getAll();
            List<Oferta> ofertas = daoOferta.getAll();
            Map<Integer, Map<String, Object>> itensPorOferta = daoOferta.getItensDetalhadosPorOferta();
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("bonecasPositivas", selecionar(
                    bonecas, Boneca::getVariacao7Dias, quantidadeBonecas,
                    Comparator.comparingDouble(Boneca::getVariacao7Dias).reversed(),
                    this::mapaBoneca));
            resultado.put("bonecasNegativas", selecionar(
                    bonecas, Boneca::getVariacao7Dias, quantidadeBonecas,
                    Comparator.comparingDouble(Boneca::getVariacao7Dias),
                    this::mapaBoneca));
            resultado.put("acessoriosPositivos", selecionar(
                    acessorios, Acessorio::getVariacao7Dias, quantidadeAcessorios,
                    Comparator.comparingDouble(Acessorio::getVariacao7Dias).reversed(),
                    this::mapaAcessorio));
            resultado.put("acessoriosNegativos", selecionar(
                    acessorios, Acessorio::getVariacao7Dias, quantidadeAcessorios,
                    Comparator.comparingDouble(Acessorio::getVariacao7Dias),
                    this::mapaAcessorio));
            resultado.put("ofertasPositivas", selecionar(
                    ofertas, Oferta::getVariacao7Dias, quantidadeOfertas,
                    Comparator.comparingDouble(Oferta::getVariacao7Dias).reversed(),
                    oferta -> mapaOferta(oferta, itensPorOferta)));
            resultado.put("ofertasNegativas", selecionar(
                    ofertas, Oferta::getVariacao7Dias, quantidadeOfertas,
                    Comparator.comparingDouble(Oferta::getVariacao7Dias),
                    oferta -> mapaOferta(oferta, itensPorOferta)));
            return resultado;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao consultar as variações de preços.", e);
        }
    }

    private <T> List<Map<String, Object>> selecionar(
            List<T> itens,
            Function<T, Double> obterVariacao,
            int quantidade,
            Comparator<T> comparador,
            Function<T, Map<String, Object>> mapear) {
        return itens.stream()
                .filter(item -> obterVariacao.apply(item) != null && obterVariacao.apply(item) != 0)
                .sorted(comparador)
                .limit(quantidade)
                .map(mapear)
                .toList();
    }

    private Map<String, Object> mapaBoneca(Boneca boneca) {
        Map<String, Object> item = new HashMap<>();
        item.put("idmh", boneca.getIdmh());
        item.put("nome", boneca.getNome());
        item.put("valor_estimado", boneca.getValorEstimado());
        item.put("variacao_7_dias", boneca.getVariacao7Dias());
        item.put("linha", mapaLinha(boneca.getColecao()));
        return item;
    }

    private Map<String, Object> mapaAcessorio(Acessorio acessorio) {
        Map<String, Object> item = new HashMap<>();
        item.put("idmh", acessorio.getIdmh());
        item.put("nome", acessorio.getNome());
        item.put("valor_estimado", acessorio.getValorEstimado());
        item.put("variacao_7_dias", acessorio.getVariacao7Dias());
        item.put("boneca", mapaBoneca(acessorio.getBoneca()));
        return item;
    }

    private Map<String, Object> mapaLinha(Colecao colecao) {
        if (colecao == null) {
            return null;
        }
        Map<String, Object> linha = new HashMap<>();
        linha.put("idmh", colecao.getIdmh());
        linha.put("nome", colecao.getNome());
        linha.put("geracao", colecao.getGeracao());
        linha.put("ano", colecao.getAno());
        return linha;
    }

    private Map<String, Object> mapaOferta(Oferta oferta, Map<Integer, Map<String, Object>> itensPorOferta) {
        Map<String, Object> item = new HashMap<>();
        item.put("idmh", oferta.getIdmh());
        item.put("data", oferta.getData());
        item.put("valor", oferta.getValor());
        item.put("valor_previsto", oferta.getValorPrevisto());
        item.put("variacao_7_dias", oferta.getVariacao7Dias());
        item.putAll(itensPorOferta.getOrDefault(oferta.getIdmh(), Map.of()));
        return item;
    }
}
