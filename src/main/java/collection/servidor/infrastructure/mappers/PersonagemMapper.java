package collection.servidor.infrastructure.mappers;

import collection.servidor.domain.Personagem;
import collection.servidor.infrastructure.orm.PersonagemOrm;
import org.springframework.stereotype.Component;

@Component
public class PersonagemMapper {
    public Personagem toDomain(PersonagemOrm orm) {
        if (orm == null) return null;
        return new Personagem(orm.getIdmh(), orm.getNome());
    }

    public PersonagemOrm toOrm(Personagem domain) {
        if (domain == null) return null;
        return new PersonagemOrm(domain.getIdhm() == 0 ? null : domain.getIdhm(), domain.getNome());
    }
}