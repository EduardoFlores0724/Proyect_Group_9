/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Interfaces.IExportable;
/**
 *
 * @author jose.rodriguez
 */
public class DetalleVenta implements IExportable {
    private Producto producto;
    private int cantidad;
    private boolean clientefrecuente;

    public DetalleVenta(Producto producto, int cantidad, boolean clienteFrecuente) {
        this.producto = producto;
        this.cantidad = (cantidad > 0) ? cantidad : 1;
        this.clientefrecuente = clienteFrecuente;
    }

    public boolean setCantidad(int cantidad) {
        if (cantidad > 0) {
            this.cantidad = cantidad;
            return true;
        }
        return false;
    }

    public double calcularSubtotalLinea() {
        if (producto == null) {
            return 0.0;
        }
        double total = producto.calcularPrecioFinal() * cantidad;
        if (clientefrecuente) {
            total = total * 0.95;
        }
        return total;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public boolean isClienteFrecuente() { return clientefrecuente; }

    @Override
    public String toCSV() {
        return producto.getCodigo() + ";" + producto.getNombre() + ";" + cantidad + ";"
                + String.format("%.2f", calcularSubtotalLinea());
    }
}
