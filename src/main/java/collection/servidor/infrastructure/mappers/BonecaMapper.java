package collection.servidor.infrastructure.mappers;

import collection.servidor.domain.Boneca;
import collection.servidor.infrastructure.orm.BonecaOrm;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class BonecaMapper {
    private final ColecaoMapper colecaoMapper;

    public BonecaMapper(ColecaoMapper colecaoMapper) {
        this.colecaoMapper = colecaoMapper;
    }

    public Boneca toDomain(BonecaOrm orm) {
        if (orm == null) return null;
        double valor = orm.getValorEstimado() != null ? orm.getValorEstimado().doubleValue() : 0.0;
        return new Boneca(
                orm.getIdmh(),
                orm.getNome(),
                colecaoMapper.toDomain(orm.getColecao()),
                valor,
                orm.getVariacao7Dias() != null ? orm.getVariacao7Dias().doubleValue() : null
        );
    }

    public BonecaOrm toOrm(Boneca domain) {
        if (domain == null) return null;
        return new BonecaOrm(
                domain.getIdmh() == 0 ? null : domain.getIdmh(),
                domain.getNome(),
                colecaoMapper.toOrm(domain.getColecao()),
                BigDecimal.valueOf(domain.getValorEstimado())
        );
    }
}