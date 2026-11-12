package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "acessorio", schema = "public")
public class AcessorioOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmh")
    private Integer idmh;

    @Column(name = "nome", nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "boneca_idmh", nullable = false)
    private BonecaOrm boneca;

    @Column(name = "valor_estimado", precision = 10, scale = 2)
    private BigDecimal valorEstimado;

    @Column(name = "variacao_7_dias", precision = 12, scale = 2)
    private BigDecimal variacao7Dias;

    public AcessorioOrm() {}

    public AcessorioOrm(Integer idmh, String nome, BonecaOrm boneca, BigDecimal valorEstimado) {
        this.idmh = idmh;
        this.nome = nome;
        this.boneca = boneca;
        this.valorEstimado = valorEstimado;
    }

    public Integer getIdmh() { return idmh; }
    public void setIdmh(Integer idmh) { this.idmh = idmh; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public BonecaOrm getBoneca() { return boneca; }
    public void setBoneca(BonecaOrm boneca) { this.boneca = boneca; }
    public BigDecimal getValorEstimado() { return valorEstimado; }
    public void setValorEstimado(BigDecimal valorEstimado) { this.valorEstimado = valorEstimado; }
    public BigDecimal getVariacao7Dias() { return variacao7Dias; }
    public void setVariacao7Dias(BigDecimal variacao7Dias) { this.variacao7Dias = variacao7Dias; }
}