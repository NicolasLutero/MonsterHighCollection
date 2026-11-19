package collection.servidor.infrastructure.mappers;

import collection.servidor.domain.Oferta;
import collection.servidor.infrastructure.orm.OfertaOrm;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class OfertaMapper {
    public Oferta toDomain(OfertaOrm orm) {
        if (orm == null) return null;
        double valor = orm.getValor() != null ? orm.getValor().doubleValue() : 0.0;
        double valorPrevisto = orm.getValorPrevisto() != null ? orm.getValorPrevisto().doubleValue() : 0.0;
        return new Oferta(
                orm.getIdmh(),
                valor,
                valorPrevisto,
                orm.getData().toLocalDate(),
                orm.getVariacao7Dias() != null ? orm.getVariacao7Dias().doubleValue() : null
        );
    }

    public OfertaOrm toOrm(Oferta domain) {
        if (domain == null) return null;
        return new OfertaOrm(
                domain.getIdmh() == 0 ? null : domain.getIdmh(),
                BigDecimal.valueOf(domain.getValor()),
                BigDecimal.valueOf(domain.getValorPrevisto()),
                domain.getData().atStartOfDay()
        );
    }
}