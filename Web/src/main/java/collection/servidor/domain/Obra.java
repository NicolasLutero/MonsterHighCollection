/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.domain;

/**
 *
 * @author henri
 */
public class Obra {
    private int idmh;
    private String titulo;
    private int ano;
    
    public Obra(int idmh, String titulo, int ano) {
        this.idmh = idmh;
        this.titulo = titulo;
        this.ano = ano;
    }
    
    public int getIdmh() {
        return idmh;
    }
    
    public String getTitulo() {
        return titulo;
    }
    
    public int getAno() {
        return ano;
    }
}