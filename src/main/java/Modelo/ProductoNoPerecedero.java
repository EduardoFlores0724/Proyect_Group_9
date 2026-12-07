/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author jose.rodriguez
 */
public class ProductoNoPerecedero extends Producto {
    private String categoria;
    private int mesesGarantia;

    public ProductoNoPerecedero(String codigo, String nombre, double precioBase, int stock,
                                boolean exentoISV, String categoria, int mesesGarantia) {
        super(codigo, nombre, precioBase, stock, exentoISV);
        this.categoria = "";
        this.mesesGarantia = -1;
        setCategoria(categoria);
        setMesesGarantia(mesesGarantia);
    }

    @Override
    public double calcularDescuento() {
        if (getStock() >= 20) {
            return getPrecioBase() * 0.10;
        }
        return 0.0;
    }

    @Override
    public double calcularPrecioFinal() {
        double neto = getPrecioBase() - calcularDescuento();
        return neto + calcularISV(neto);
    }

    @Override
    public String getTipo() {
        return "No perecedero";
    }

    @Override
    public String generarResumen() {
        return "Categoría: " + categoria + " garantia: " + mesesGarantia + " meses";
    }

    @Override
    public boolean esValido() {
        return datosBaseValidos() && !categoria.isEmpty() && mesesGarantia >= 0 && mesesGarantia <= 120;
    }

    @Override
    public String toCSV() {
        return "noPerecedero;" + getCodigo() + ";" + getNombre() + ";" + getPrecioBase() + ";"
                + getStock() + ";" + isExentoISV() + ";" + categoria + ";" + mesesGarantia;
    }

    public String getCategoria() {
        return categoria;
    }

    public final boolean setCategoria(String categoria) {
        if (categoria != null && !categoria.trim().isEmpty()) {
            this.categoria = categoria.trim();
            return true;
        }
        return false;
    }

    public int getMesesGarantia() {
        return mesesGarantia;
    }

    public final boolean setMesesGarantia(int mesesGarantia) {
        if (mesesGarantia >= 0 && mesesGarantia <= 120) {
            this.mesesGarantia = mesesGarantia;
            return true;
        }
        return false;
    }
}