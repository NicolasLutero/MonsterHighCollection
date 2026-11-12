/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.domain;

/**
 *
 * @author henri
 */
public class Boneca {
    private int idmh;
    private String nome;
    private Colecao colecao;
    private double valorEstimado;
    private Double variacao7Dias;
    
    public Boneca(int idmh, String nome, Colecao colecao, double valorEstimado) {
        this(idmh, nome, colecao, valorEstimado, null);
    }

    public Boneca(int idmh, String nome, Colecao colecao, double valorEstimado, Double variacao7Dias) {
        this.idmh = idmh;
        this.nome = nome;
        this.colecao = colecao;
        this.valorEstimado = valorEstimado;
        this.variacao7Dias = variacao7Dias;
    }
    
    public int getIdmh() {
        return idmh;
    }

    public String getNome() {
        return nome;
    }

    public Colecao getColecao() {
        return colecao;
    }

    public double getValorEstimado() {
        return valorEstimado;
    }

    public Double getVariacao7Dias() {
        return variacao7Dias;
    }
}
