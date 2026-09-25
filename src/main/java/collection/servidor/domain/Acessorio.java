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
    
    public Acessorio(int idmh, String nome, Boneca boneca) {
        this.idmh = idmh;
        this.nome = nome;
        this.boneca = boneca;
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
}
