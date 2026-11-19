package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "acessorio_oferta", schema = "public")
public class AcessorioOfertaOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_idmh", nullable = false)
    private OfertaOrm oferta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acessorio_idmh", nullable = false)
    private AcessorioOrm acessorio;

    @Column(name = "conservacao", nullable = false, precision = 6, scale = 5)
    private BigDecimal conservacao;

    public AcessorioOfertaOrm() {}

    public AcessorioOfertaOrm(OfertaOrm oferta, AcessorioOrm acessorio, BigDecimal conservacao) {
        this.oferta = oferta;
        this.acessorio = acessorio;
        this.conservacao = conservacao;
    }

    public Integer getId() { return id; }
    public OfertaOrm getOferta() { return oferta; }
    public void setOferta(OfertaOrm oferta) { this.oferta = oferta; }
    public AcessorioOrm getAcessorio() { return acessorio; }
    public void setAcessorio(AcessorioOrm acessorio) { this.acessorio = acessorio; }
    public BigDecimal getConservacao() { return conservacao; }
    public void setConservacao(BigDecimal conservacao) { this.conservacao = conservacao; }
}
