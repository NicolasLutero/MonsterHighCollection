/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package collection.servidor.domain;

import java.time.LocalDate;

/**
 *
 * @author henri
 */
public class Oferta {
    private int idmh;
    private double valor;
    private LocalDate data;
    
    public Oferta(int idmh, double valor, LocalDate data) {
        this.idmh = idmh;
        this.valor = valor;
        this.data = data;
    }
    
    public int getIdmh() {
        return idmh;
    }
    
    public double getValor() {
        return valor;
    }
    
    public LocalDate getData() {
        return data;
    }
}
