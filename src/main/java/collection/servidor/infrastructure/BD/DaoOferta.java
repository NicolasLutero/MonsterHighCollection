package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.mappers.AcessorioMapper;
import collection.servidor.infrastructure.mappers.BonecaMapper;
import collection.servidor.infrastructure.mappers.OfertaMapper;
import collection.servidor.infrastructure.orm.AcessorioOrm;
import collection.servidor.infrastructure.orm.BonecaOrm;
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
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List getAllDetalhado() throws SQLException {
        List<OfertaOrm> todas = ofertaRepo.findAllByOrderByDataDescIdmhDesc();
        List ofertas = new ArrayList();

        for (OfertaOrm o : todas) {
            Map<String, Object> oferta = new LinkedHashMap<>();
            oferta.put("idmh", o.getIdmh());
            oferta.put("valor", o.getValor().doubleValue());
            oferta.put("valor_previsto", o.getValorPrevisto());
            oferta.put("data", o.getData().toLocalDate().toString());

            List<Integer> bonecas = o.getBonecas().stream()
                    .map(BonecaOrm::getIdmh)
                    .distinct()
                    .sorted()
                    .toList();
            oferta.put("bonecas", bonecas);

            List<Integer> acessorios = o.getAcessorios().stream()
                    .map(AcessorioOrm::getIdmh)
                    .distinct()
                    .sorted()
                    .toList();
            oferta.put("acessorios", acessorios);

            ofertas.add(oferta);
        }
        return ofertas;
    }

    @Transactional(readOnly = true)
    public List<Oferta> getByAcessorio(int acessorioIdmh) throws SQLException {
        return ofertaRepo.findByAcessorios_Idmh(acessorioIdmh).stream()
                .map(ofertaMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Oferta> getByBoneca(int bonecaIdmh) throws SQLException {
        return ofertaRepo.findByBonecas_Idmh(bonecaIdmh).stream()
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
            o.getBonecas().stream()
                    .map(BonecaOrm::getIdmh)
                    .sorted()
                    .forEach(id -> itens.add("B(" + id + ")"));

            o.getAcessorios().stream()
                    .map(AcessorioOrm::getIdmh)
                    .sorted()
                    .forEach(id -> itens.add("A(" + id + ")"));

            oferta.put("itens", itens);
            body.put(String.valueOf(o.getIdmh()), oferta);
        }
        return body;
    }

    @Transactional
    public void relacionarAcessorio(int ofertaIdmh, int acessorioIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        AcessorioOrm a = acessorioRepo.findById(acessorioIdmh).orElse(null);
        if (o != null && a != null) {
            o.getAcessorios().add(a);
            ofertaRepo.save(o);
        }
    }

    @Transactional
    public void relacionarBoneca(int ofertaIdmh, int bonecaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        BonecaOrm b = bonecaRepo.findById(bonecaIdmh).orElse(null);
        if (o != null && b != null) {
            o.getBonecas().add(b);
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
                    .map(BonecaOrm::getValorEstimado)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal somaAcessorios = o.getAcessorios().stream()
                    .map(AcessorioOrm::getValorEstimado)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            o.setValorPrevisto(somaBonecas.add(somaAcessorios));
            ofertaRepo.save(o);
        }
    }

    @Transactional(readOnly = true)
    public List<Boneca> bonecasNaOferta(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o == null) return List.of();
        return o.getBonecas().stream().map(bonecaMapper::toDomain).toList();
    }

    @Transactional(readOnly = true)
    public List<Acessorio> acessoriosNaOferta(int ofertaIdmh) throws SQLException {
        OfertaOrm o = ofertaRepo.findById(ofertaIdmh).orElse(null);
        if (o == null) return List.of();
        return o.getAcessorios().stream().map(acessorioMapper::toDomain).toList();
    }
}