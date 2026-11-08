package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "personagem", schema = "public")
public class PersonagemOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmh")
    private Integer idmh;

    @Column(name = "nome", nullable = false)
    private String nome;

    @ManyToMany(mappedBy = "personagens", fetch = FetchType.LAZY)
    private Set<BonecaOrm> bonecas = new HashSet<>();

    public PersonagemOrm() {}

    public PersonagemOrm(Integer idmh, String nome) {
        this.idmh = idmh;
        this.nome = nome;
    }

    public Integer getIdmh() { return idmh; }
    public void setIdmh(Integer idmh) { this.idmh = idmh; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Set<BonecaOrm> getBonecas() { return bonecas; }
    public void setBonecas(Set<BonecaOrm> bonecas) { this.bonecas = bonecas; }
}
