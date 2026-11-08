package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "colecao", schema = "public")
public class ColecaoOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "coleca_seq")
    @SequenceGenerator(name = "coleca_seq", sequenceName = "public.coleca_idmh_seq", allocationSize = 1)
    @Column(name = "idmh")
    private Integer idmh;

    @Column(name = "geracao", nullable = false)
    private Integer geracao;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "ano", nullable = false)
    private Integer ano;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "colecao_obra",
            schema = "public",
            joinColumns = @JoinColumn(name = "colecao_idmh"),
            inverseJoinColumns = @JoinColumn(name = "obra_idmh")
    )
    private Set<ObraOrm> obras = new HashSet<>();

    public ColecaoOrm() {}

    public ColecaoOrm(Integer idmh, Integer geracao, String nome, Integer ano) {
        this.idmh = idmh;
        this.geracao = geracao;
        this.nome = nome;
        this.ano = ano;
    }

    public Integer getIdmh() { return idmh; }
    public void setIdmh(Integer idmh) { this.idmh = idmh; }
    public Integer getGeracao() { return geracao; }
    public void setGeracao(Integer geracao) { this.geracao = geracao; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }
    public Set<ObraOrm> getObras() { return obras; }
    public void setObras(Set<ObraOrm> obras) { this.obras = obras; }
}
