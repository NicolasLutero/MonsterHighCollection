/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.domain;

/**
 *
 * @author henri
 */
public class Colecao {
    private int idmh;
    private String geracao;
    private String nome;
    private int ano;
    
    public Colecao(int idmh, String geracao, String nome, int ano) {
        this.idmh = idmh;
        this.geracao = geracao;
        this.nome = nome;
        this.ano = ano;
    }
    
    public int getIdmh() {
        return idmh;
    }
    
    public String getGeracao() {
        return geracao;
    }
    
    public String getNome() {
        return nome;
    }
    
    public int getAno() {
        return ano;
    }
}
