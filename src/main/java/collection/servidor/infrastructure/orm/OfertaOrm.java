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

    @Column(name = "data", nullable = false)
    private LocalDateTime data;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "boneca_oferta",
            schema = "public",
            joinColumns = @JoinColumn(name = "oferta_idmh"),
            inverseJoinColumns = @JoinColumn(name = "boneca_idmh")
    )
    private Set<BonecaOrm> bonecas = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "acessorio_oferta",
            schema = "public",
            joinColumns = @JoinColumn(name = "oferta_idmh"),
            inverseJoinColumns = @JoinColumn(name = "acessorio_idmh")
    )
    private Set<AcessorioOrm> acessorios = new HashSet<>();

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
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public Set<BonecaOrm> getBonecas() { return bonecas; }
    public void setBonecas(Set<BonecaOrm> bonecas) { this.bonecas = bonecas; }
    public Set<AcessorioOrm> getAcessorios() { return acessorios; }
    public void setAcessorios(Set<AcessorioOrm> acessorios) { this.acessorios = acessorios; }
}