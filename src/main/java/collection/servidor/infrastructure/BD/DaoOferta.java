package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.mappers.AcessorioMapper;
import collection.servidor.infrastructure.mappers.BonecaMapper;
import collection.servidor.infrastructure.mappers.OfertaMapper;
import collection.servidor.infrastructure.orm.AcessorioOrm;
import collection.servidor.infrastructure.orm.AcessorioOfertaOrm;
import collection.servidor.infrastructure.orm.BonecaOrm;
import collection.servidor.infrastructure.orm.BonecaOfertaOrm;
import collection.servidor.infrastructure.orm.ColecaoOrm;
import collection.servidor.infrastructure.orm.OfertaOrm;
import collection.servidor.infrastructure.repositories.AcessorioJpaRepository;
import collection.servidor.infrastructure.repositories.BonecaJpaRepository;
import collection.servidor.infrastructure.repositories.OfertaJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

@Repository
public class DaoOferta {

    private final OfertaJpaRepository ofertaRepo;
    private final BonecaJpaRepository bonecaRepo;
    private final AcessorioJpaRepository acessorioRepo;
    private final OfertaMapper ofertaMapper;
    private final BonecaMapper bonecaMapper;
    private final AcessorioMapper acessorioMapper;

    public DaoOferta(
            OfertaJpaRepository ofertaRepo,
            BonecaJpaRepository bonecaRepo,
            AcessorioJpaRepository acessorioRepo,
            OfertaMapper ofertaMapper,
            BonecaMapper bonecaMapper,
            AcessorioMapper acessorioMapper) {
        this.ofertaRepo = ofertaRepo;
        this.bonecaRepo = bonecaRepo;
        this.acessorioRepo = acessorioRepo;
        this.ofertaMapper = ofertaMapper;
        this.bonecaMapper = bonecaMapper;
        this.acessorioMapper = acessorioMapper;
    }

    @Transactional
    public Oferta create(double valor, LocalDate data) throws SQLException {
        OfertaOrm orm = new OfertaOrm(null, BigDecimal.valueOf(valor), null, data.atStartOfDay());
        return ofertaMapper.toDomain(ofertaRepo.save(orm));
    }

    @Transactional
    public Oferta create(double valor, LocalDate data, double valorPrevisto) throws SQLException {
        OfertaOrm orm = new OfertaOrm(
                null,
                BigDecimal.valueOf(valor),
                BigDecimal.valueOf(valorPrevisto),
                data.atStartOfDay()
        );
        return ofertaMapper.toDomain(ofertaRepo.save(orm));
    }

    @Transactional
    public void atualizar(int idmh, double valor, Double valorPrevisto, LocalDate data) throws SQLException {
        OfertaOrm orm = ofertaRepo.findById(idmh).orElse(null);
        if (orm != null) {
            orm.setValor(BigDecimal.valueOf(valor));
            orm.setValorPrevisto(valorPrevisto != null ? BigDecimal.valueOf(valorPrevisto) : null);
            orm.setData(data.atStartOfDay());
            ofertaRepo.save(orm);
        }
    }

    @Transactional
    public void excluir(int idmh) throws SQLException {
        OfertaOrm orm = ofertaRepo.findById(idmh).orElse(null);
        if (orm != null) {
            orm.getAcessorios().clear();
            orm.getBonecas().clear();
            ofertaRepo.delete(orm);
        }
    }

    public Oferta getByIdmh(int idmh) throws SQLException {
        return ofertaRepo.findById(idmh).map(ofertaMapper::toDomain).orElse(null);
    }

    public List<Oferta> getAll() throws SQLException {
        return ofertaRepo.findAllByOrderByDataDescIdmhDesc().stream()
                .map(ofertaMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<Integer, Map<String, Object>> getItensDetalhadosPorOferta() {
        Map<Integer, Map<String, Object>> resultado = new HashMap<>();
        for (OfertaOrm oferta : ofertaRepo.findAllByOrderByDataDescIdmhDesc()) {
            List<Map<String, Object>> bonecas = oferta.getBonecas().stream()
                    .sorted(Comparator.comparing(BonecaOfertaOrm::getId))
                    .map(relacao -> {
                        BonecaOrm boneca = relacao.getBoneca();
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("idmh", boneca.getIdmh());
                        item.put("nome", boneca.getNome());
                        item.put("conservacao", relacao.getConservacao());
                        item.put("linha", mapaLinha(boneca.getColecao()));
                        return item;
                    })
                    .toList();
            List<Map<String, Object>> acessorios = oferta.getAcessorios().stream()
                    .sorted(Comparator.comparing(AcessorioOfertaOrm::getId))
                    .map(relacao -> {
                        AcessorioOrm acessorio = relacao.getAcessorio();
                        BonecaOrm boneca = acessorio.getBoneca();
                        Map<String, Object> bonecaDetalhada = new LinkedHashMap<>();
                        bonecaDetalhada.put("idmh", boneca.getIdmh());
                        bonecaDetalhada.put("nome", boneca.getNome());
                        bonecaDetalhada.put("linha", mapaLinha(boneca.getColecao()));

                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("idmh", acessorio.getIdmh());
                        item.put("nome", acessorio.getNome());
                        item.put("conservacao", relacao.getConservacao());
                        item.put("boneca", bonecaDetalhada);
                        return item;
                    })
                    .toList();
            Map<String, Object> itens = new LinkedHashMap<>();
            itens.put("bonecas", bonecas);
            itens.put("acessorios", acessorios);
            resultado.put(oferta.getIdmh(), itens);
        }
        return resultado;
    }

    private Map<String, Object> mapaLinha(ColecaoOrm colecao) {
        Map<String, Object> linha = new LinkedHashMap<>();
        linha.put("idmh", colecao.getIdmh());
        linha.put("nome", colecao.getNome());
        linha.put("geracao", colecao.getGeracao());
        linha.put("ano", colecao.getAno());
        return linha;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllDetalhado() throws SQLException {
        List<OfertaOrm> todas = ofertaRepo.findAllByOrderByDataDescIdmhDesc();
        List<Map<String, Object>> ofertas = new ArrayList<>();

        for (OfertaOrm o : todas) {
            Map<String, Object> oferta = new LinkedHashMap<>();
            oferta.put("idmh", o.getIdmh());
            oferta.put("valor", o.getValor().doubleValue());
            oferta.put("valor_previsto", o.getValorPrevisto());
            oferta.put("variacao_7_dias", o.getVariacao7Dias() != null ? o.getVariacao7Dias().doubleValue() : null);
            oferta.put("data", o.getData().toLocalDate().toString());

            List<Map<String, Object>> bonecas = o.getBonecas().stream()
                    .sorted(Comparator.comparing(BonecaOfertaOrm::getId))
                    .map(relacao -> Map.<String, Object>of(
                            "idmh", relacao.getBoneca().getIdmh(),
                            "conservacao", relacao.getConservacao().doubleValue()))
                    .toList();
            oferta.put("bonecas", bonecas);

            List<Map<String, Object>> acessorios = o.getAcessorios().stream()
                    .sorted(Comparator.comparing(AcessorioOfertaOrm::getId))
                    .map(relacao -> Map.<String, Object>of(
                            "idmh", relacao.getAcessorio().getIdmh(),
                            "conservacao", relacao.getConservacao().doubleValue()))
                    .toList();
            oferta.put("acessorios", acessorios);

            ofertas.add(oferta);
        }
        return ofertas;
    }

    @Transactional(readOnly = true)
    public List<Oferta> getByAcessorio(int acessorioIdmh) throws SQLException {
        return ofertaRepo.findByAcessorios_Acessorio_Idmh(acessorioIdmh).stream()
                .map(ofertaMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Oferta> getByBoneca(int bonecaIdmh) throws SQLException {
        return ofertaRepo.findByBonecas_Boneca_Idmh(bonecaIdmh).stream()
                .map(ofertaMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> montarBodyRequisicao() throws SQLException {
        Map<String, Object> body = new LinkedHashMap<>();
        List<OfertaOrm> todas = ofertaRepo.findAllByOrderByDataAscIdmhAsc();

        for (OfertaOrm o : todas) {
            Map<String, Object> oferta = new LinkedHashMap<>();
            oferta.put("data", o.getData().toLocalDate().toString());
            oferta.put("valor", o.getValor().doubleValue());
            oferta.put("valor_previsto", o.getValorPrevisto() != null ? o.getValorPrevisto().doubleValue() : 0.0);

            List<String> itens = new ArrayList<>();
            List<Double> conservacoes = new ArrayList<>();
            o.getBonecas().stream()
                    .sorted(Comparator.comparing(BonecaOfertaOrm::getId))
                    .forEach(relacao -> {
                        itens.add("B(" + relacao.getBoneca().getIdmh() + ")");
                        conservacoes.add(relacao.getConservacao().doubleValue());
                    });

            o.getAcessorios().stream()
                    .sorted(Comparator.comparing(AcessorioOfertaOrm::getId))
                    .forEach(relacao -> {
                        itens.add("A(" + relacao.getAcessorio().getIdmh() + ")");
                        conservacoes.add(relacao.getConservacao().doubleValue());
                    });

            oferta.put("itens", itens);
            if (itens.size() != conservacoes.size()) {
                throw new IllegalStateException(
                        "A oferta " + o.getIdmh() + " tem itens sem conservação alinhada.");
            }
            oferta.put("conservacoes", conservacoes);
            body.put(String.valueOf(o.getIdmh()), oferta);
        }
        return body;
    }

    @Transactional
    public void relacionarAcessorio(int ofertaIdmh, int acessorioIdmh) throws SQLException {
        relacionarAcessorio(ofertaIdmh, acessorioIdmh, BigDecimal.ONE);
    }

    @Transactional
    public void relacionarAcessorio(int ofertaIdmh, int acessorioIdmh, BigDecimal conservacao) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        AcessorioOrm a = acessorioRepo.findById(acessorioIdmh).orElse(null);
        if (o != null && a != null) {
            o.getAcessorios().add(new AcessorioOfertaOrm(o, a, conservacao));
            ofertaRepo.save(o);
        }
    }

    @Transactional
    public void relacionarBoneca(int ofertaIdmh, int bonecaIdmh) throws SQLException {
        relacionarBoneca(ofertaIdmh, bonecaIdmh, BigDecimal.ONE);
    }

    @Transactional
    public void relacionarBoneca(int ofertaIdmh, int bonecaIdmh, BigDecimal conservacao) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        BonecaOrm b = bonecaRepo.findById(bonecaIdmh).orElse(null);
        if (o != null && b != null) {
            o.getBonecas().add(new BonecaOfertaOrm(o, b, conservacao));
            ofertaRepo.save(o);
        }
    }

    @Transactional
    public void removerAssociacoesBonecas(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o != null) {
            o.getBonecas().clear();
            ofertaRepo.save(o);
        }
    }

    @Transactional
    public void removerAssociacoesAcessorios(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o != null) {
            o.getAcessorios().clear();
            ofertaRepo.save(o);
        }
    }

    @Transactional
    public void atualizarValoresPrevistosPelosItens() throws SQLException {
        List<OfertaOrm> todas = ofertaRepo.findAll();
        for (OfertaOrm o : todas) {
            BigDecimal somaBonecas = o.getBonecas().stream()
                    .map(relacao -> relacao.getBoneca().getValorEstimado() == null
                            ? BigDecimal.ZERO
                            : relacao.getBoneca().getValorEstimado().multiply(relacao.getConservacao()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal somaAcessorios = o.getAcessorios().stream()
                    .map(relacao -> relacao.getAcessorio().getValorEstimado() == null
                            ? BigDecimal.ZERO
                            : relacao.getAcessorio().getValorEstimado().multiply(relacao.getConservacao()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            o.setValorPrevisto(somaBonecas.add(somaAcessorios));

            boolean variacaoCompleta = o.getBonecas().stream()
                    .allMatch(relacao -> relacao.getBoneca().getVariacao7Dias() != null)
                    && o.getAcessorios().stream()
                    .allMatch(relacao -> relacao.getAcessorio().getVariacao7Dias() != null);
            if (variacaoCompleta) {
                BigDecimal variacaoBonecas = o.getBonecas().stream()
                        .map(relacao -> relacao.getBoneca().getVariacao7Dias().multiply(relacao.getConservacao()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal variacaoAcessorios = o.getAcessorios().stream()
                        .map(relacao -> relacao.getAcessorio().getVariacao7Dias().multiply(relacao.getConservacao()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                o.setVariacao7Dias(variacaoBonecas.add(variacaoAcessorios));
            } else {
                o.setVariacao7Dias(null);
            }
            ofertaRepo.save(o);
        }
    }

    @Transactional(readOnly = true)
    public List<Boneca> bonecasNaOferta(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o == null) return List.of();
        return o.getBonecas().stream()
                .map(BonecaOfertaOrm::getBoneca)
                .map(bonecaMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> bonecasComConservacaoNaOferta(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o == null) return List.of();
        return o.getBonecas().stream()
                .sorted(Comparator.comparing(BonecaOfertaOrm::getId))
                .map(relacao -> Map.<String, Object>of(
                        "idmh", relacao.getBoneca().getIdmh(),
                        "conservacao", relacao.getConservacao().doubleValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Acessorio> acessoriosNaOferta(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o == null) return List.of();
        return o.getAcessorios().stream()
                .map(AcessorioOfertaOrm::getAcessorio)
                .map(acessorioMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> acessoriosComConservacaoNaOferta(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o == null) return List.of();
        return o.getAcessorios().stream()
                .sorted(Comparator.comparing(AcessorioOfertaOrm::getId))
                .map(relacao -> Map.<String, Object>of(
                        "idmh", relacao.getAcessorio().getIdmh(),
                        "conservacao", relacao.getConservacao().doubleValue()))
                .toList();
    }
}