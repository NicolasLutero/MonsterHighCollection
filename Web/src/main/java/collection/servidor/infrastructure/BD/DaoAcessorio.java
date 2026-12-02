package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Acessorio;
import collection.servidor.infrastructure.mappers.AcessorioMapper;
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
import java.util.*;

@Repository
public class DaoAcessorio {

    private final AcessorioJpaRepository acessorioRepo;
    private final BonecaJpaRepository bonecaRepo;
    private final OfertaJpaRepository ofertaRepo;
    private final AcessorioMapper mapper;

    public DaoAcessorio(
            AcessorioJpaRepository acessorioRepo,
            BonecaJpaRepository bonecaRepo,
            OfertaJpaRepository ofertaRepo,
            AcessorioMapper mapper) {
        this.acessorioRepo = acessorioRepo;
        this.bonecaRepo = bonecaRepo;
        this.ofertaRepo = ofertaRepo;
        this.mapper = mapper;
    }

    @Transactional
    public Acessorio create(String nome, int bonecaIdmh, double valorEstimado) throws SQLException {
        BonecaOrm boneca = bonecaRepo.findById(bonecaIdmh).orElse(null);
        AcessorioOrm orm = new AcessorioOrm(null, nome, boneca, BigDecimal.valueOf(valorEstimado));
        return mapper.toDomain(acessorioRepo.save(orm));
    }

    @Transactional
    public Acessorio create(String nome, int bonecaIdmh) throws SQLException {
        BonecaOrm boneca = bonecaRepo.findById(bonecaIdmh).orElse(null);
        AcessorioOrm orm = new AcessorioOrm(null, nome, boneca, null);
        return mapper.toDomain(acessorioRepo.save(orm));
    }

    @Transactional
    public void atualizar(int idmh, String nome, int bonecaIdmh, double valorEstimado) throws SQLException {
        AcessorioOrm orm = acessorioRepo.findById(idmh).orElse(null);
        BonecaOrm boneca = bonecaRepo.findById(bonecaIdmh).orElse(null);
        if (orm != null && boneca != null) {
            orm.setNome(nome);
            orm.setBoneca(boneca);
            orm.setValorEstimado(BigDecimal.valueOf(valorEstimado));
            acessorioRepo.save(orm);
        }
    }

    @Transactional
    public void atualizar(int idmh, String nome, int bonecaIdmh) throws SQLException {
        AcessorioOrm orm = acessorioRepo.findById(idmh).orElse(null);
        BonecaOrm boneca = bonecaRepo.findById(bonecaIdmh).orElse(null);
        if (orm != null && boneca != null) {
            orm.setNome(nome);
            orm.setBoneca(boneca);
            acessorioRepo.save(orm);
        }
    }

    @Transactional
    public void excluir(int idmh) throws SQLException {
        List<OfertaOrm> ofertas = ofertaRepo.findByAcessorios_Acessorio_Idmh(idmh);
        for (OfertaOrm o : ofertas) {
            o.getAcessorios().removeIf(relacao -> relacao.getAcessorio().getIdmh().equals(idmh));
            ofertaRepo.save(o);
        }
        acessorioRepo.deleteById(idmh);
    }

    public Acessorio getByIdmh(int idmh) throws SQLException {
        return acessorioRepo.findById(idmh).map(mapper::toDomain).orElse(null);
    }

    public List<Acessorio> getAll() throws SQLException {
        return acessorioRepo.findAllByOrderByNomeAsc().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List getAllDetalhado() throws SQLException {
        List<AcessorioOrm> todos = acessorioRepo.findAllByOrderByNomeAsc();
        List acessorios = new ArrayList();

        for (AcessorioOrm a : todos) {
            Map<String, Object> acessorio = new HashMap<>();
            acessorio.put("idmh", a.getIdmh());
            acessorio.put("nome", a.getNome());
            acessorio.put("valor_estimado", a.getValorEstimado() != null ? a.getValorEstimado().doubleValue() : 0.0);
            acessorio.put("variacao_7_dias", a.getVariacao7Dias() != null ? a.getVariacao7Dias().doubleValue() : null);

            Map<String, Object> boneca = new HashMap<>();
            if (a.getBoneca() != null) {
                boneca.put("idmh", a.getBoneca().getIdmh());
                boneca.put("nome", a.getBoneca().getNome());
            }
            acessorio.put("boneca", boneca);
            acessorios.add(acessorio);
        }
        return acessorios;
    }

    @Transactional(readOnly = true)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List getByBonecaNome(String nomeBoneca) throws SQLException {
        List<AcessorioOrm> lista = acessorioRepo.findByBoneca_Nome(nomeBoneca);
        List acessorios = new ArrayList();

        for (AcessorioOrm a : lista) {
            Map<String, Object> acessorio = new HashMap<>();
            acessorio.put("idmh", a.getIdmh());
            acessorio.put("nome", a.getNome());
            acessorio.put("boneca_idmh", a.getBoneca().getIdmh());
            acessorio.put("valor_estimado", a.getValorEstimado() != null ? a.getValorEstimado().doubleValue() : 0.0);
            acessorio.put("variacao_7_dias", a.getVariacao7Dias() != null ? a.getVariacao7Dias().doubleValue() : null);
            acessorios.add(acessorio);
        }
        return acessorios;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getByBonecaId(int bonecaIdmh) throws SQLException {
        return acessorioRepo.findByBoneca_Idmh(bonecaIdmh).stream()
                .sorted(Comparator.comparing(AcessorioOrm::getNome))
                .map(a -> {
                    Map<String, Object> acessorio = new HashMap<>();
                    acessorio.put("idmh", a.getIdmh());
                    acessorio.put("nome", a.getNome());
                    acessorio.put("boneca_idmh", bonecaIdmh);
                    acessorio.put("valor_estimado",
                            a.getValorEstimado() != null ? a.getValorEstimado().doubleValue() : 0.0);
                    acessorio.put("variacao_7_dias",
                            a.getVariacao7Dias() != null ? a.getVariacao7Dias().doubleValue() : null);
                    return acessorio;
                })
                .toList();
    }

    @Transactional
    public void atualizarValoresEstimados(Map<Integer, Float> valores) throws SQLException {
        atualizarValoresEstimados(valores, Map.of());
    }

    @Transactional
    public void atualizarValoresEstimados(
            Map<Integer, Float> valores,
            Map<Integer, BigDecimal> variacoes) throws SQLException {
        for (Map.Entry<Integer, Float> entrada : valores.entrySet()) {
            AcessorioOrm a = acessorioRepo.findById(entrada.getKey()).orElse(null);
            if (a != null) {
                a.setValorEstimado(BigDecimal.valueOf(entrada.getValue()));
                if (variacoes.containsKey(entrada.getKey())) {
                    a.setVariacao7Dias(variacoes.get(entrada.getKey()));
                }
                acessorioRepo.save(a);
            }
        }
    }
}