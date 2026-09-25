/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.domain;

/**
 *
 * @author henri
 */
public class Personagem {
    private int idmh;
    private String nome;
    
    public Personagem(int idmh, String nome) {
        this.idmh = idmh;
        this.nome = nome;
    }
    
    public int getIdhm() {
        return idmh;
    }
    
    public String getNome() {
        return nome;
    }
}
