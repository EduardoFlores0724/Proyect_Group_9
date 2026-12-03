/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Modelo;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 *
 * @author jose.rodriguez
 */
public class ProductoPerecedero extends Producto {
    private LocalDate fechaVencimiento;
    private String numeroLote;

    public ProductoPerecedero(String codigo, String nombre, double precioBase, int stockDisponible,
                              LocalDate fechaVencimiento, String numeroLote) {
        super(codigo, nombre, precioBase, stockDisponible);
        this.fechaVencimiento = fechaVencimiento;
        this.numeroLote = numeroLote;
    }

    public long diasParaVencer() {
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    @Override
    public double calcularPrecioFinal(int cantidad) {
        double precioUnitario = getPrecioBase();

        // Si vence en 7 dias o menos, se aplica 25% de descuento
        if (diasParaVencer() <= 7) {
            precioUnitario = precioUnitario * 0.75;
        }

        double subtotal = precioUnitario * cantidad;
        double isv = subtotal * 0.15;
        return subtotal + isv;
    }

    @Override
    public String getTipo() {
        return "Perecedero";
    }

    @Override
    public String getDatoExtra() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return "Vence: " + fechaVencimiento.format(formato) + " | Lote: " + numeroLote;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getNumeroLote() {
        return numeroLote;
    }

    public void setNumeroLote(String numeroLote) {
        this.numeroLote = numeroLote;
    }
}
