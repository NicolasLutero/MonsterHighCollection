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
    
    public Boneca(int idmh, String nome, Colecao colecao, double valorEstimado) {
        this.idmh = idmh;
        this.nome = nome;
        this.colecao = colecao;
        this.valorEstimado = valorEstimado;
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
}
