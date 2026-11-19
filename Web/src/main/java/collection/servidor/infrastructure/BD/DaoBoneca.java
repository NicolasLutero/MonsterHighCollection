package collection.servidor.infrastructure.BD;

import collection.servidor.domain.Boneca;
import collection.servidor.infrastructure.mappers.BonecaMapper;
import collection.servidor.infrastructure.orm.*;
import collection.servidor.infrastructure.repositories.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

@Repository
public class DaoBoneca {

    private final BonecaJpaRepository bonecaRepo;
    private final ColecaoJpaRepository colecaoRepo;
    private final PersonagemJpaRepository personagemRepo;
    private final AcessorioJpaRepository acessorioRepo;
    private final OfertaJpaRepository ofertaRepo;
    private final BonecaMapper mapper;

    public DaoBoneca(
            BonecaJpaRepository bonecaRepo,
            ColecaoJpaRepository colecaoRepo,
            PersonagemJpaRepository personagemRepo,
            AcessorioJpaRepository acessorioRepo,
            OfertaJpaRepository ofertaRepo,
            BonecaMapper mapper) {
        this.bonecaRepo = bonecaRepo;
        this.colecaoRepo = colecaoRepo;
        this.personagemRepo = personagemRepo;
        this.acessorioRepo = acessorioRepo;
        this.ofertaRepo = ofertaRepo;
        this.mapper = mapper;
    }

    @Transactional
    public Boneca create(String nome, int colecaoIdmh, double valorEstimado) throws SQLException {
        ColecaoOrm colecao = colecaoRepo.findById(colecaoIdmh).orElse(null);
        BonecaOrm orm = new BonecaOrm(null, nome, colecao, BigDecimal.valueOf(valorEstimado));
        return mapper.toDomain(bonecaRepo.save(orm));
    }

    @Transactional
    public Boneca create(String nome, int colecaoIdmh) throws SQLException {
        ColecaoOrm colecao = colecaoRepo.findById(colecaoIdmh).orElse(null);
        BonecaOrm orm = new BonecaOrm(null, nome, colecao, null);
        return mapper.toDomain(bonecaRepo.save(orm));
    }

    public Boneca getByIdmh(int idmh) throws SQLException {
        return bonecaRepo.findById(idmh).map(mapper::toDomain).orElse(null);
    }

    public List<Boneca> getAll() throws SQLException {
        return bonecaRepo.findAll().stream().map(mapper::toDomain).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getByColecoesAndPersonagens(
            List<String> colecoes,
            List<String> personagens) throws SQLException {

        List<BonecaOrm> todas = bonecaRepo.findAllByOrderByNomeAsc();
        List<Map<String, Object>> resultado = new ArrayList<>();

        for (BonecaOrm b : todas) {
            String nomeColecao = b.getColecao() != null ? b.getColecao().getNome() : null;
            boolean matchColecao = colecoes == null || colecoes.isEmpty()
                    || (nomeColecao != null && colecoes.contains(nomeColecao));

            boolean matchPersonagem = personagens == null || personagens.isEmpty()
                    || b.getPersonagens().stream().anyMatch(p -> personagens.contains(p.getNome()));

            if (matchColecao && matchPersonagem) {
                Map<String, Object> map = new HashMap<>();
                map.put("idmh", b.getIdmh());
                map.put("nome", b.getNome());
                map.put("colecao", nomeColecao);

                List<String> nomesPersonagens = b.getPersonagens().stream()
                        .map(PersonagemOrm::getNome)
                        .distinct()
                        .sorted()
                        .toList();

                if (!nomesPersonagens.isEmpty()) {
                    map.put("personagens", nomesPersonagens);
                } else {
                    map.put("personagens", List.of("Sem Personagem Associado"));
                }

                map.put("valor_estimado", b.getValorEstimado());
                map.put("variacao_7_dias", b.getVariacao7Dias());
                resultado.add(map);
            }
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllDetalhado() throws SQLException {
        List<BonecaOrm> todas = bonecaRepo.findAllByOrderByNomeAsc();
        List<Map<String, Object>> bonecas = new ArrayList<>();

        for (BonecaOrm b : todas) {
            Map<String, Object> boneca = new HashMap<>();
            boneca.put("idmh", b.getIdmh());
            boneca.put("nome", b.getNome());
            boneca.put("valor_estimado", b.getValorEstimado());
            boneca.put("variacao_7_dias", b.getVariacao7Dias());

            Map<String, Object> colecao = new HashMap<>();
            if (b.getColecao() != null) {
                colecao.put("idmh", b.getColecao().getIdmh());
                colecao.put("nome", b.getColecao().getNome());
                colecao.put("ano", b.getColecao().getAno());
                colecao.put("geracao", b.getColecao().getGeracao());
            }
            boneca.put("colecao", colecao);

            List personagensList = b.getPersonagens().stream()
                    .sorted(Comparator.comparing(PersonagemOrm::getIdmh))
                    .map(p -> {
                        Map<String, Object> pMap = new HashMap<>();
                        pMap.put("idmh", p.getIdmh());
                        pMap.put("nome", p.getNome());
                        return pMap;
                    })
                    .toList();

            boneca.put("personagens", personagensList);
            bonecas.add(boneca);
        }
        return bonecas;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPersonagensDaBoneca(int bonecaIdmh) throws SQLException {
        BonecaOrm b = bonecaRepo.findById(bonecaIdmh).orElse(null);
        if (b == null) return List.of();

        return b.getPersonagens().stream()
                .sorted(Comparator.comparing(PersonagemOrm::getNome))
                .map(p -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("idmh", p.getIdmh());
                    map.put("nome", p.getNome());
                    return map;
                })
                .toList();
    }

    @Transactional
    public void atualizar(int idmh, String nome, int colecaoIdmh) throws SQLException {
        BonecaOrm b = bonecaRepo.findById(idmh).orElse(null);
        ColecaoOrm c = colecaoRepo.findById(colecaoIdmh).orElse(null);
        if (b != null && c != null) {
            b.setNome(nome);
            b.setColecao(c);
            bonecaRepo.save(b);
        }
    }

    @Transactional
    public void associarPersonagem(int bonecaIdmh, int personagemIdmh) throws SQLException {
        BonecaOrm b = bonecaRepo.findById(bonecaIdmh).orElse(null);
        PersonagemOrm p = personagemRepo.findById(personagemIdmh).orElse(null);
        if (b != null && p != null) {
            b.getPersonagens().add(p);
            bonecaRepo.save(b);
        }
    }

    @Transactional
    public void removerAssociacoesPersonagens(int bonecaIdmh) throws SQLException {
        BonecaOrm b = bonecaRepo.findById(bonecaIdmh).orElse(null);
        if (b != null) {
            b.getPersonagens().clear();
            bonecaRepo.save(b);
        }
    }

    @Transactional
    public void excluir(int idmh) throws SQLException {
        BonecaOrm b = bonecaRepo.findById(idmh).orElse(null);
        if (b == null) return;

        b.getPersonagens().clear();

        List<AcessorioOrm> acessorios = acessorioRepo.findByBoneca_Idmh(idmh);
        for (AcessorioOrm a : acessorios) {
            List<OfertaOrm> ofertasComAcessorio = ofertaRepo.findByAcessorios_Acessorio_Idmh(a.getIdmh());
            for (OfertaOrm o : ofertasComAcessorio) {
                o.getAcessorios().removeIf(relacao -> relacao.getAcessorio().getIdmh().equals(a.getIdmh()));
                ofertaRepo.save(o);
            }
            acessorioRepo.delete(a);
        }

        List<OfertaOrm> ofertasWithBoneca = ofertaRepo.findByBonecas_Boneca_Idmh(idmh);
        for (OfertaOrm o : ofertasWithBoneca) {
            o.getBonecas().removeIf(relacao -> relacao.getBoneca().getIdmh().equals(idmh));
            ofertaRepo.save(o);
        }

        bonecaRepo.delete(b);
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
            BonecaOrm b = bonecaRepo.findById(entrada.getKey()).orElse(null);
            if (b != null) {
                b.setValorEstimado(BigDecimal.valueOf(entrada.getValue()));
                if (variacoes.containsKey(entrada.getKey())) {
                    b.setVariacao7Dias(variacoes.get(entrada.getKey()));
                }
                bonecaRepo.save(b);
            }
        }
    }
}