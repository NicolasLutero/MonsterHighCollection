package collection.servidor.infrastructure.orm;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "obra", schema = "public")
public class ObraOrm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmh")
    private Integer idmh;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "ano", nullable = false)
    private Integer ano;

    @ManyToMany(mappedBy = "obras", fetch = FetchType.LAZY)
    private Set<ColecaoOrm> colecoes = new HashSet<>();

    public ObraOrm() {}

    public ObraOrm(Integer idmh, String titulo, Integer ano) {
        this.idmh = idmh;
        this.titulo = titulo;
        this.ano = ano;
    }

    public Integer getIdmh() { return idmh; }
    public void setIdmh(Integer idmh) { this.idmh = idmh; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }
    public Set<ColecaoOrm> getColecoes() { return colecoes; }
    public void setColecoes(Set<ColecaoOrm> colecoes) { this.colecoes = colecoes; }
}