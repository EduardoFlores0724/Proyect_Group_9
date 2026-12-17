/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import Interfaces.IDescontable;
import Interfaces.IExportable;

/**
 *
 * @author jose.rodriguez
 */
public abstract class Producto implements IExportable, IDescontable {
    private String codigo;
    private String nombre;
    private double precioBase;
    private int stock;
    private boolean exentoISV;

    public Producto(String codigo, String nombre, double precioBase, int stock, boolean exentoISV) {
        this.codigo = "";
        this.nombre = "";
        this.precioBase = 0.0;
        this.stock = 0;
        setCodigo(codigo);
        setNombre(nombre);
        setPrecioBase(precioBase);
        setStock(stock);
        setExentoISV(exentoISV);
    }

    public double calcularISV(double montoGravable) {
        if (exentoISV) {
            return 0.0;
        }
        return montoGravable * 0.15;
    }

    public boolean descontarStock(int cantidad) {
        if (cantidad > 0 && cantidad <= this.stock) {
            this.stock -= cantidad;
            return true;
        }
        return false;
    }

    public boolean datosBaseValidos() {
        return !codigo.isEmpty() && nombre.length() >= 2 && precioBase > 0 && stock >= 0;
    }

    public abstract double calcularPrecioFinal();
    public abstract String getTipo();
    public abstract String generarResumen();
    public abstract boolean esValido();

    public String getCodigo() {
        return codigo;
    }

    public final boolean setCodigo(String codigo) {
        if (codigo != null && !codigo.trim().isEmpty()) {
            this.codigo = codigo.trim().toUpperCase();
            return true;
        }
        return false;
    }

    public String getNombre() {
        return nombre;
    }

    public final boolean setNombre(String nombre) {
        if (nombre != null && nombre.trim().length() >= 2) {
            this.nombre = nombre.trim();
            return true;
        }
        return false;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public final boolean setPrecioBase(double precioBase) {
        if (precioBase > 0) {
            this.precioBase = precioBase;
            return true;
        }
        return false;
    }

    public int getStock() {
        return stock;
    }

    public final boolean setStock(int stock) {
        if (stock >= 0) {
            this.stock = stock;
            return true;
        }
        return false;
    }

    public boolean isExentoISV() {
        return exentoISV;
    }

    public final void setExentoISV(boolean exentoISV) {
        this.exentoISV = exentoISV;
    }
}