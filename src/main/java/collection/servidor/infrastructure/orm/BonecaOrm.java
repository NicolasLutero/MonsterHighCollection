package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "boneca", schema = "public")
public class BonecaOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmh")
    private Integer idmh;

    @Column(name = "nome", nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "colecao_idmh", nullable = false)
    private ColecaoOrm colecao;

    @Column(name = "valor_estimado", precision = 10, scale = 2)
    private BigDecimal valorEstimado;

    @Column(name = "variacao_7_dias", precision = 12, scale = 2)
    private BigDecimal variacao7Dias;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "boneca_personagem",
            schema = "public",
            joinColumns = @JoinColumn(name = "boneca_idmh"),
            inverseJoinColumns = @JoinColumn(name = "personagem_idmh")
    )
    private Set<PersonagemOrm> personagens = new HashSet<>();

    public BonecaOrm() {}

    public BonecaOrm(Integer idmh, String nome, ColecaoOrm colecao, BigDecimal valorEstimado) {
        this.idmh = idmh;
        this.nome = nome;
        this.colecao = colecao;
        this.valorEstimado = valorEstimado;
    }

    public Integer getIdmh() { return idmh; }
    public void setIdmh(Integer idmh) { this.idmh = idmh; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public ColecaoOrm getColecao() { return colecao; }
    public void setColecao(ColecaoOrm colecao) { this.colecao = colecao; }
    public BigDecimal getValorEstimado() { return valorEstimado; }
    public void setValorEstimado(BigDecimal valorEstimado) { this.valorEstimado = valorEstimado; }
    public BigDecimal getVariacao7Dias() { return variacao7Dias; }
    public void setVariacao7Dias(BigDecimal variacao7Dias) { this.variacao7Dias = variacao7Dias; }
    public Set<PersonagemOrm> getPersonagens() { return personagens; }
    public void setPersonagens(Set<PersonagemOrm> personagens) { this.personagens = personagens; }
}