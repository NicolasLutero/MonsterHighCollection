package collection.servidor.application.crud;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;
import collection.servidor.infrastructure.EstimadorPrecoClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OfertaImpactoService {

    private static final BigDecimal MINIMUM_CHANGE_PERCENT = new BigDecimal("1");
    private static final String TEMPORARY_OFFER_ID = "__oferta_em_analise__";

    private final DaoOferta daoOferta;
    private final DaoBoneca daoBoneca;
    private final DaoAcessorio daoAcessorio;
    private final EstimadorPrecoClient estimadorPrecoClient;

    public OfertaImpactoService(
            DaoOferta daoOferta,
            DaoBoneca daoBoneca,
            DaoAcessorio daoAcessorio,
            EstimadorPrecoClient estimadorPrecoClient) {
        this.daoOferta = daoOferta;
        this.daoBoneca = daoBoneca;
        this.daoAcessorio = daoAcessorio;
        this.estimadorPrecoClient = estimadorPrecoClient;
    }

    public Map<String, Object> analisar(OfertaCrudService.OfertaCrudForm form) throws SQLException {
        if (form == null || form.data() == null) {
            throw new IllegalArgumentException("A data da oferta é obrigatória.");
        }
        if (form.valor() == null || !Double.isFinite(form.valor()) || form.valor() < 0) {
            throw new IllegalArgumentException("O valor da oferta é obrigatório.");
        }

        List<OfertaCrudService.ItemOfertaForm> bonecas = validarItens(form.bonecas(), "boneca");
        List<OfertaCrudService.ItemOfertaForm> acessorios = validarItens(form.acessorios(), "acessório");
        if (bonecas.isEmpty() && acessorios.isEmpty()) {
            throw new IllegalArgumentException("Adicione ao menos um item para analisar o impacto.");
        }

        Map<Integer, Boneca> bonecasAtuais = new HashMap<>();
        for (Boneca boneca : daoBoneca.getAll()) {
            bonecasAtuais.put(boneca.getIdmh(), boneca);
        }
        Map<Integer, Acessorio> acessoriosAtuais = new HashMap<>();
        for (Acessorio acessorio : daoAcessorio.getAll()) {
            acessoriosAtuais.put(acessorio.getIdmh(), acessorio);
        }
        for (OfertaCrudService.ItemOfertaForm boneca : bonecas) {
            if (!bonecasAtuais.containsKey(boneca.idmh())) {
                throw new IllegalArgumentException("Uma das bonecas selecionadas não foi encontrada.");
            }
        }
        for (OfertaCrudService.ItemOfertaForm acessorio : acessorios) {
            if (!acessoriosAtuais.containsKey(acessorio.idmh())) {
                throw new IllegalArgumentException(
                        "Um dos acessórios selecionados não foi encontrado.");
            }
        }

        Map<String, Object> payload = daoOferta.montarBodyRequisicao();
        if (form.idmh() != null && form.idmh() > 0) {
            payload.remove(String.valueOf(form.idmh()));
        }
        payload.put(TEMPORARY_OFFER_ID, montarOfertaTemporaria(form, bonecas, acessorios));

        Map<String, Object> resposta = estimadorPrecoClient.analisarTemporariamente(payload);
        Map<String, Object> estimativas = extrairEstimativas(resposta);

        List<Map<String, Object>> impactoBonecas = new ArrayList<>();
        for (Boneca boneca : bonecasAtuais.values()) {
            BigDecimal novoValor = estimativas.get("B(" + boneca.getIdmh() + ")") instanceof BigDecimal valor
                    ? valor : null;
            if (novoValor == null) {
                continue;
            }
            adicionarImpacto(impactoBonecas, boneca.getIdmh(), boneca.getNome(),
                    BigDecimal.valueOf(boneca.getValorEstimado()), novoValor);
        }

        List<Map<String, Object>> impactoAcessorios = new ArrayList<>();
        for (Acessorio acessorio : acessoriosAtuais.values()) {
            BigDecimal novoValor = estimativas.get("A(" + acessorio.getIdmh() + ")") instanceof BigDecimal valor
                    ? valor : null;
            if (novoValor == null) {
                continue;
            }
            adicionarImpacto(impactoAcessorios, acessorio.getIdmh(), acessorio.getNome(),
                    BigDecimal.valueOf(acessorio.getValorEstimado()), novoValor);
        }

        List<Map<String, Object>> ofertasAtuais = daoOferta.getAllDetalhado();
        List<Map<String, Object>> impactoOfertas = new ArrayList<>();
        boolean ofertaExistente = false;
        for (Map<String, Object> oferta : ofertasAtuais) {
            int id = ((Number) oferta.get("idmh")).intValue();
            List<OfertaCrudService.ItemOfertaForm> unidadesBonecas;
            List<OfertaCrudService.ItemOfertaForm> unidadesAcessorios;
            if (form.idmh() != null && form.idmh() == id) {
                ofertaExistente = true;
                unidadesBonecas = bonecas;
                unidadesAcessorios = acessorios;
            } else {
                unidadesBonecas = unidades(oferta.get("bonecas"));
                unidadesAcessorios = unidades(oferta.get("acessorios"));
            }

            BigDecimal anterior = valorAnteriorOferta(oferta, unidadesBonecas, unidadesAcessorios,
                    bonecasAtuais, acessoriosAtuais);
            BigDecimal novo = calcularValor(unidadesBonecas, unidadesAcessorios, estimativas);
            if (mudouPeloMenosUmPorcento(anterior, novo)) {
                Map<String, Object> impacto = criarImpacto(id, "Oferta #" + id, anterior, novo);
                LocalDate data = form.idmh() != null && form.idmh() == id
                        ? form.data()
                        : LocalDate.parse((String) oferta.get("data"));
                enriquecerImpactoOferta(impacto, data, unidadesBonecas, unidadesAcessorios,
                        bonecasAtuais, acessoriosAtuais, estimativas);
                impactoOfertas.add(impacto);
            }
        }

        if (form.idmh() == null || form.idmh() <= 0) {
            BigDecimal anterior = calcularValor(bonecas, acessorios,
                    estimativasAtuais(bonecasAtuais, acessoriosAtuais));
            BigDecimal novo = calcularValor(bonecas, acessorios, estimativas);
            if (mudouPeloMenosUmPorcento(anterior, novo)) {
                Map<String, Object> impactoNovo =
                        criarImpacto(null, "Nova oferta (não salva)", anterior, novo);
                impactoNovo.put("nova", true);
                enriquecerImpactoOferta(impactoNovo, form.data(), bonecas, acessorios,
                        bonecasAtuais, acessoriosAtuais, estimativas);
                impactoOfertas.add(impactoNovo);
            }
        } else if (!ofertaExistente) {
            throw new IllegalArgumentException("A oferta selecionada para edição não foi encontrada.");
        }

        ordenarImpactos(impactoBonecas);
        ordenarImpactos(impactoAcessorios);
        ordenarImpactos(impactoOfertas);

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("bonecas", impactoBonecas);
        resultado.put("acessorios", impactoAcessorios);
        resultado.put("ofertas", impactoOfertas);
        resultado.put("persistido", false);
        return resultado;
    }

    private List<OfertaCrudService.ItemOfertaForm> validarItens(
            List<OfertaCrudService.ItemOfertaForm> itens, String tipo) {
        List<OfertaCrudService.ItemOfertaForm> resultado = new ArrayList<>();
        if (itens == null) {
            return resultado;
        }
        for (OfertaCrudService.ItemOfertaForm item : itens) {
            if (item == null || item.idmh() == null || item.idmh() <= 0) {
                throw new IllegalArgumentException("Identificador de " + tipo + " inválido.");
            }
            if (item.conservacao() == null || !Double.isFinite(item.conservacao())
                    || item.conservacao() < 0 || item.conservacao() > 1) {
                throw new IllegalArgumentException(
                        "A conservação de cada " + tipo + " deve estar entre 0 e 1.");
            }
            resultado.add(item);
        }
        return resultado;
    }

    private Map<String, Object> montarOfertaTemporaria(
            OfertaCrudService.OfertaCrudForm form,
            List<OfertaCrudService.ItemOfertaForm> bonecas,
            List<OfertaCrudService.ItemOfertaForm> acessorios) {
        Map<String, Object> oferta = new LinkedHashMap<>();
        oferta.put("data", form.data().toString());
        oferta.put("valor", form.valor());

        List<String> itens = new ArrayList<>();
        List<Double> conservacoes = new ArrayList<>();
        for (OfertaCrudService.ItemOfertaForm boneca : bonecas) {
            itens.add("B(" + boneca.idmh() + ")");
            conservacoes.add(boneca.conservacao());
        }
        for (OfertaCrudService.ItemOfertaForm acessorio : acessorios) {
            itens.add("A(" + acessorio.idmh() + ")");
            conservacoes.add(acessorio.conservacao());
        }
        oferta.put("itens", itens);
        oferta.put("conservacoes", conservacoes);
        return oferta;
    }

    private Map<String, Object> extrairEstimativas(Map<String, Object> resposta) {
        Object seriesObject = resposta.get("series_temporais");
        if (!(seriesObject instanceof Map<?, ?> series)) {
            throw new IllegalStateException("A resposta do estimador não contém series_temporais.");
        }

        Map<String, Object> estimativas = new HashMap<>();
        for (Map.Entry<?, ?> entry : series.entrySet()) {
            if (!(entry.getKey() instanceof String itemId)
                    || !(entry.getValue() instanceof List<?> historico)
                    || historico.isEmpty()) {
                continue;
            }
            Map<?, ?> atual = historico.stream()
                    .filter(Map.class::isInstance)
                    .map(Map.class::cast)
                    .max(Comparator.comparing(registro ->
                            LocalDate.parse((String) registro.get("data"))))
                    .orElseThrow(() -> new IllegalStateException(
                            "Série temporal inválida para o item " + itemId + "."));
            Object valoresObject = atual.get("valores");
            if (!(valoresObject instanceof List<?> valores) || valores.size() < 2
                    || !(valores.get(1) instanceof Number valor)) {
                throw new IllegalStateException(
                        "A série temporal do item " + itemId + " não contém valor central válido.");
            }
            estimativas.put(itemId, BigDecimal.valueOf(valor.doubleValue()));
        }
        return estimativas;
    }

    private BigDecimal estimativa(Map<String, Object> estimativas, String itemId) {
        Object valor = estimativas.get(itemId);
        if (!(valor instanceof BigDecimal estimativa)) {
            throw new IllegalStateException(
                    "O estimador não retornou uma estimativa para " + itemId + ".");
        }
        return estimativa;
    }

    private BigDecimal valorAnteriorOferta(
            Map<String, Object> oferta,
            List<OfertaCrudService.ItemOfertaForm> bonecas,
            List<OfertaCrudService.ItemOfertaForm> acessorios,
            Map<Integer, Boneca> bonecasAtuais,
            Map<Integer, Acessorio> acessoriosAtuais) {
        Object valorPrevisto = oferta.get("valor_previsto");
        if (valorPrevisto instanceof Number valor) {
            return BigDecimal.valueOf(valor.doubleValue());
        }
        return calcularValor(bonecas, acessorios,
                estimativasAtuais(bonecasAtuais, acessoriosAtuais));
    }

    private List<OfertaCrudService.ItemOfertaForm> unidades(Object objeto) {
        if (!(objeto instanceof List<?> itens)) {
            return List.of();
        }
        List<OfertaCrudService.ItemOfertaForm> resultado = new ArrayList<>();
        for (Object item : itens) {
            if (!(item instanceof Map<?, ?> mapa)
                    || !(mapa.get("idmh") instanceof Number idmh)
                    || !(mapa.get("conservacao") instanceof Number conservacao)) {
                throw new IllegalStateException("Associação de item inválida nos dados da oferta.");
            }
            resultado.add(new OfertaCrudService.ItemOfertaForm(
                    idmh.intValue(), conservacao.doubleValue()));
        }
        return resultado;
    }

    private Map<String, Object> estimativasAtuais(
            Map<Integer, Boneca> bonecas, Map<Integer, Acessorio> acessorios) {
        Map<String, Object> resultado = new HashMap<>();
        bonecas.forEach((id, boneca) ->
                resultado.put("B(" + id + ")", BigDecimal.valueOf(boneca.getValorEstimado())));
        acessorios.forEach((id, acessorio) ->
                resultado.put("A(" + id + ")", BigDecimal.valueOf(acessorio.getValorEstimado())));
        return resultado;
    }

    private BigDecimal calcularValor(
            List<OfertaCrudService.ItemOfertaForm> bonecas,
            List<OfertaCrudService.ItemOfertaForm> acessorios,
            Map<String, Object> estimativas) {
        BigDecimal total = BigDecimal.ZERO;
        for (OfertaCrudService.ItemOfertaForm boneca : bonecas) {
            total = total.add(estimativa(estimativas, "B(" + boneca.idmh() + ")")
                    .multiply(BigDecimal.valueOf(boneca.conservacao())));
        }
        for (OfertaCrudService.ItemOfertaForm acessorio : acessorios) {
            total = total.add(estimativa(estimativas, "A(" + acessorio.idmh() + ")")
                    .multiply(BigDecimal.valueOf(acessorio.conservacao())));
        }
        return total;
    }

    private void enriquecerImpactoOferta(
            Map<String, Object> impacto,
            LocalDate data,
            List<OfertaCrudService.ItemOfertaForm> bonecas,
            List<OfertaCrudService.ItemOfertaForm> acessorios,
            Map<Integer, Boneca> bonecasAtuais,
            Map<Integer, Acessorio> acessoriosAtuais,
            Map<String, Object> estimativas) {
        impacto.put("data", data.toString());
        Map<String, Object> itemMaisCaro = null;
        BigDecimal maiorContribuicao = null;

        for (OfertaCrudService.ItemOfertaForm unidade : bonecas) {
            Boneca boneca = bonecasAtuais.get(unidade.idmh());
            BigDecimal contribuicao = estimativa(estimativas, "B(" + unidade.idmh() + ")")
                    .multiply(BigDecimal.valueOf(unidade.conservacao()));
            if (maiorContribuicao == null || contribuicao.compareTo(maiorContribuicao) > 0) {
                itemMaisCaro = Map.of(
                        "nome", boneca.getNome(),
                        "valor_estimado", contribuicao);
                maiorContribuicao = contribuicao;
            }
        }

        for (OfertaCrudService.ItemOfertaForm unidade : acessorios) {
            Acessorio acessorio = acessoriosAtuais.get(unidade.idmh());
            BigDecimal contribuicao = estimativa(estimativas, "A(" + unidade.idmh() + ")")
                    .multiply(BigDecimal.valueOf(unidade.conservacao()));
            if (maiorContribuicao == null || contribuicao.compareTo(maiorContribuicao) > 0) {
                itemMaisCaro = Map.of(
                        "nome", acessorio.getNome(),
                        "valor_estimado", contribuicao);
                maiorContribuicao = contribuicao;
            }
        }
        impacto.put("item_mais_caro", itemMaisCaro);
    }

    private void adicionarImpacto(
            List<Map<String, Object>> impactos, int id, String nome,
            BigDecimal anterior, BigDecimal novo) {
        if (mudouPeloMenosUmPorcento(anterior, novo)) {
            impactos.add(criarImpacto(id, nome, anterior, novo));
        }
    }

    private boolean mudouPeloMenosUmPorcento(BigDecimal anterior, BigDecimal novo) {
        BigDecimal absoluta = novo.subtract(anterior);
        if (anterior.signum() == 0) {
            return absoluta.signum() != 0;
        }
        return absoluta.abs().multiply(BigDecimal.valueOf(100))
                .compareTo(anterior.abs().multiply(MINIMUM_CHANGE_PERCENT)) >= 0;
    }

    private Map<String, Object> criarImpacto(
            Integer id, String nome, BigDecimal anterior, BigDecimal novo) {
        BigDecimal absoluta = novo.subtract(anterior);
        BigDecimal percentual = anterior.signum() == 0
                ? null
                : absoluta.multiply(BigDecimal.valueOf(100))
                        .divide(anterior.abs(), 4, java.math.RoundingMode.HALF_UP);
        Map<String, Object> impacto = new LinkedHashMap<>();
        impacto.put("idmh", id);
        impacto.put("nome", nome);
        impacto.put("valor_anterior", anterior);
        impacto.put("valor_novo", novo);
        impacto.put("variacao_absoluta", absoluta);
        impacto.put("variacao_percentual", percentual);
        impacto.put("direcao", absoluta.signum() > 0 ? "subiu"
                : absoluta.signum() < 0 ? "desceu" : "inalterado");
        return impacto;
    }

    private void ordenarImpactos(List<Map<String, Object>> impactos) {
        impactos.sort((a, b) -> {
            BigDecimal av = (BigDecimal) a.get("variacao_percentual");
            BigDecimal bv = (BigDecimal) b.get("variacao_percentual");
            if (av == null) return bv == null ? 0 : -1;
            if (bv == null) return 1;
            return bv.abs().compareTo(av.abs());
        });
    }
}
