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
    private double valorPrevisto;
    private LocalDate data;
    
    public Oferta(int idmh, double valor, double valorPrevisto, LocalDate data) {
        this.idmh = idmh;
        this.valor = valor;
        this.valorPrevisto = valorPrevisto;
        this.data = data;
    }
    
    public int getIdmh() {
        return idmh;
    }
    
    public double getValor() {
        return valor;
    }

    public double getValorPrevisto() {
        return valorPrevisto;
    }
    
    public LocalDate getData() {
        return data;
    }
}
