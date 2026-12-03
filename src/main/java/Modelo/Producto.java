/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author jose.rodriguez
 */
public abstract class Producto {
    private String codigo;
    private String nombre;
    private double precioBase;
    private int stockDisponible;

    public Producto(String codigo, String nombre, double precioBase, int stockDisponible) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.stockDisponible = stockDisponible;
    }

    public boolean descontarStock(int cantidad) {
        if (cantidad > 0 && cantidad <= this.stockDisponible) {
            this.stockDisponible = this.stockDisponible - cantidad;
            return true;
        }
        return false;
    }

    public boolean reabastecerStock(int cantidad) {
        if (cantidad > 0) {
            this.stockDisponible = this.stockDisponible + cantidad;
            return true;
        }
        return false;
    }

    
    public abstract double calcularPrecioFinal(int cantidad);
    public abstract String getTipo();
    public abstract String getDatoExtra();

    
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase >= 0) {
            this.precioBase = precioBase;
        }
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int stockDisponible) {
        if (stockDisponible >= 0) {
            this.stockDisponible = stockDisponible;
        }
    }
}
