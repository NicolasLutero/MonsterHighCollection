/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.domain;

/**
 *
 * @author henri
 */
public class Acessorio {
    private int idmh;
    private String nome;
    private Boneca boneca;
    private double valorEstimado;
    private Double variacao7Dias;
    
    public Acessorio(int idmh, String nome, Boneca boneca, double valorEstimado) {
        this(idmh, nome, boneca, valorEstimado, null);
    }

    public Acessorio(int idmh, String nome, Boneca boneca, double valorEstimado, Double variacao7Dias) {
        this.idmh = idmh;
        this.nome = nome;
        this.boneca = boneca;
        this.valorEstimado = valorEstimado;
        this.variacao7Dias = variacao7Dias;
    }
    
    public int getIdmh() {
        return idmh;
    }
    
    public String getNome() {
        return nome;
    }
    
    public Boneca getBoneca() {
        return boneca;
    }

    public double getValorEstimado() {
        return valorEstimado;
    }

    public Double getVariacao7Dias() {
        return variacao7Dias;
    }
}
