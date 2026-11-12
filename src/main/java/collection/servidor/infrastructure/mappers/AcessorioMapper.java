package collection.servidor.infrastructure.mappers;

import collection.servidor.domain.Acessorio;
import collection.servidor.infrastructure.orm.AcessorioOrm;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class AcessorioMapper {
    private final BonecaMapper bonecaMapper;

    public AcessorioMapper(BonecaMapper bonecaMapper) {
        this.bonecaMapper = bonecaMapper;
    }

    public Acessorio toDomain(AcessorioOrm orm) {
        if (orm == null) return null;
        double valor = orm.getValorEstimado() != null ? orm.getValorEstimado().doubleValue() : 0.0;
        return new Acessorio(
                orm.getIdmh(),
                orm.getNome(),
                bonecaMapper.toDomain(orm.getBoneca()),
                valor,
                orm.getVariacao7Dias() != null ? orm.getVariacao7Dias().doubleValue() : null
        );
    }

    public AcessorioOrm toOrm(Acessorio domain) {
        if (domain == null) return null;
        return new AcessorioOrm(
                domain.getIdmh() == 0 ? null : domain.getIdmh(),
                domain.getNome(),
                bonecaMapper.toOrm(domain.getBoneca()),
                BigDecimal.valueOf(domain.getValorEstimado())
        );
    }
}