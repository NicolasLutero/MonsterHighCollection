package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "boneca_oferta", schema = "public")
public class BonecaOfertaOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_idmh", nullable = false)
    private OfertaOrm oferta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boneca_idmh", nullable = false)
    private BonecaOrm boneca;

    @Column(name = "conservacao", nullable = false, precision = 6, scale = 5)
    private BigDecimal conservacao;

    public BonecaOfertaOrm() {}

    public BonecaOfertaOrm(OfertaOrm oferta, BonecaOrm boneca, BigDecimal conservacao) {
        this.oferta = oferta;
        this.boneca = boneca;
        this.conservacao = conservacao;
    }

    public Integer getId() { return id; }
    public OfertaOrm getOferta() { return oferta; }
    public void setOferta(OfertaOrm oferta) { this.oferta = oferta; }
    public BonecaOrm getBoneca() { return boneca; }
    public void setBoneca(BonecaOrm boneca) { this.boneca = boneca; }
    public BigDecimal getConservacao() { return conservacao; }
    public void setConservacao(BigDecimal conservacao) { this.conservacao = conservacao; }
}
