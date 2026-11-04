package collection.servidor.application;

import collection.servidor.domain.Acessorio;
import collection.servidor.domain.Boneca;
import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.BD.DaoAcessorio;
import collection.servidor.infrastructure.BD.DaoBoneca;
import collection.servidor.infrastructure.BD.DaoOferta;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class OfertaService {
    private final DaoAcessorio daoAcessorio;
    private final DaoBoneca daoBoneca;
    private final DaoOferta daoOferta;

    public OfertaService(
            DaoAcessorio daoAcessorio,
            DaoBoneca daoBoneca,
            DaoOferta daoOferta
    ){
        this.daoAcessorio = daoAcessorio;
        this.daoBoneca = daoBoneca;
        this.daoOferta = daoOferta;
    }

    public void registrarOferta(double valor, LocalDate data, List<Integer> acessorios, List<Integer> bonecas){
        try{
            Oferta novaOferta = daoOferta.create(valor, data);

            for (int acessorio_idmh : acessorios){
                daoOferta.relacionarAcessorio(novaOferta.getIdmh(), acessorio_idmh);
            }
            for (int boneca_idmh : acessorios){
                daoOferta.relacionarBoneca(novaOferta.getIdmh(), boneca_idmh);
            }
        } catch (SQLException e){
            throw new RuntimeException("Erro ao criar ofertas.", e);
        }
    }

    public List<Map<String, Object>> consultarOfertaPorAcessorio(int acessorioIdmh){
        try {
            List<Oferta> ofertas = daoOferta.getByAcessorio(acessorioIdmh);
            List<Map<String, Object>> ofertas_objects = new ArrayList<>();
            for (Oferta oferta : ofertas){
                Map<String, Object> oferta_map = new HashMap<>();
                oferta_map.put("idmh", oferta.getIdmh());
                oferta_map.put("valor real", oferta.getValor());
                oferta_map.put("valor previsto", oferta.getValorPrevisto());
                oferta_map.put("data", oferta.getData());

                List<Integer> idmhBonecas = daoOferta.bonecasNaOferta(oferta.getIdmh())
                        .stream().map(Boneca::getIdmh).toList();

                List<Integer> idmhAcessorios = daoOferta.acessoriosNaOferta(oferta.getIdmh())
                        .stream().map(Acessorio::getIdmh).toList();

                oferta_map.put("bonecas", idmhBonecas);
                oferta_map.put("acessorios", idmhAcessorios);

                ofertas_objects.add(oferta_map);
            }
            return ofertas_objects;
        } catch (SQLException e){
            throw new RuntimeException("Erro ao buscar ofertas.", e);
        }
    }

    public List<Map<String, Object>> consultarOfertaPorBoneca(int bonecaIdmh){
        try {
            List<Oferta> ofertas = daoOferta.getByBoneca(bonecaIdmh);
            List<Map<String, Object>> ofertas_objects = new ArrayList<>();
            for (Oferta oferta : ofertas){
                Map<String, Object> oferta_map = new HashMap<>();
                oferta_map.put("idmh", oferta.getIdmh());
                oferta_map.put("valor real", oferta.getValor());
                oferta_map.put("valor previsto", oferta.getValorPrevisto());
                oferta_map.put("data", oferta.getData());

                List<Integer> idmhBonecas = daoOferta.bonecasNaOferta(oferta.getIdmh())
                        .stream().map(Boneca::getIdmh).toList();

                List<Integer> idmhAcessorios = daoOferta.acessoriosNaOferta(oferta.getIdmh())
                        .stream().map(Acessorio::getIdmh).toList();

                oferta_map.put("bonecas", idmhBonecas);
                oferta_map.put("acessorios", idmhAcessorios);

                ofertas_objects.add(oferta_map);
            }
            return ofertas_objects;
        } catch (SQLException e){
            throw new RuntimeException("Erro ao buscar ofertas.", e);
        }
    }
}
