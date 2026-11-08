package collection.servidor.infrastructure.mappers;

import collection.servidor.domain.Obra;
import collection.servidor.infrastructure.orm.ObraOrm;
import org.springframework.stereotype.Component;

@Component
public class ObraMapper {
    public Obra toDomain(ObraOrm orm) {
        if (orm == null) return null;
        return new Obra(orm.getIdmh(), orm.getTitulo(), orm.getAno());
    }

    public ObraOrm toOrm(Obra domain) {
        if (domain == null) return null;
        return new ObraOrm(domain.getIdmh() == 0 ? null : domain.getIdmh(), domain.getTitulo(), domain.getAno());
    }
}