package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "oferta", schema = "public")
public class OfertaOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmh")
    private Integer idmh;

    @Column(name = "valor", nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "valor_previsto", precision = 12, scale = 2)
    private BigDecimal valorPrevisto;

    @Column(name = "variacao_7_dias", precision = 12, scale = 2)
    private BigDecimal variacao7Dias;

    @Column(name = "data", nullable = false)
    private LocalDateTime data;

    @OneToMany(mappedBy = "oferta", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BonecaOfertaOrm> bonecas = new HashSet<>();

    @OneToMany(mappedBy = "oferta", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AcessorioOfertaOrm> acessorios = new HashSet<>();

    public OfertaOrm() {}

    public OfertaOrm(Integer idmh, BigDecimal valor, BigDecimal valorPrevisto, LocalDateTime data) {
        this.idmh = idmh;
        this.valor = valor;
        this.valorPrevisto = valorPrevisto;
        this.data = data;
    }

    public Integer getIdmh() { return idmh; }
    public void setIdmh(Integer idmh) { this.idmh = idmh; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public BigDecimal getValorPrevisto() { return valorPrevisto; }
    public void setValorPrevisto(BigDecimal valorPrevisto) { this.valorPrevisto = valorPrevisto; }
    public BigDecimal getVariacao7Dias() { return variacao7Dias; }
    public void setVariacao7Dias(BigDecimal variacao7Dias) { this.variacao7Dias = variacao7Dias; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public Set<BonecaOfertaOrm> getBonecas() { return bonecas; }
    public void setBonecas(Set<BonecaOfertaOrm> bonecas) { this.bonecas = bonecas; }
    public Set<AcessorioOfertaOrm> getAcessorios() { return acessorios; }
    public void setAcessorios(Set<AcessorioOfertaOrm> acessorios) { this.acessorios = acessorios; }
}