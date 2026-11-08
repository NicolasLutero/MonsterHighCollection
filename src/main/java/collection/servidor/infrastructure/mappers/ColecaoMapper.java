package collection.servidor.infrastructure.mappers;

import collection.servidor.domain.Colecao;
import collection.servidor.infrastructure.orm.ColecaoOrm;
import org.springframework.stereotype.Component;

@Component
public class ColecaoMapper {
    public Colecao toDomain(ColecaoOrm orm) {
        if (orm == null) return null;
        return new Colecao(
                orm.getIdmh(),
                String.valueOf(orm.getGeracao()),
                orm.getNome(),
                orm.getAno()
        );
    }

    public ColecaoOrm toOrm(Colecao domain) {
        if (domain == null) return null;
        return new ColecaoOrm(
                domain.getIdmh() == 0 ? null : domain.getIdmh(),
                Integer.parseInt(domain.getGeracao()),
                domain.getNome(),
                domain.getAno()
        );
    }
}