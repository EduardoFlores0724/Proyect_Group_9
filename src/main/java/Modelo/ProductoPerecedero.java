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

    public ProductoPerecedero(String codigo, String nombre, double precioBase, int stock,
                              boolean exentoISV, LocalDate fechaVencimiento, String numeroLote) {
        super(codigo, nombre, precioBase, stock, exentoISV);
        this.fechaVencimiento = null;
        this.numeroLote = "";
        setFechaVencimiento(fechaVencimiento);
        setNumeroLote(numeroLote);
    }

    public long diasParaVencer() {
        if (fechaVencimiento == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    @Override
    public double calcularDescuento() {
        if (diasParaVencer() <= 7) {
            return getPrecioBase() * 0.25;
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
        return "Perecedero";
    }

    @Override
    public String generarResumen() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/mm/yyyy");
        return "Lote: " + numeroLote + " Vence: " + fechaVencimiento.format(fmt)
                + " (" + diasParaVencer() + " días)";
    }

    @Override
    public boolean esValido() {
        return datosBaseValidos() && fechaVencimiento != null && !numeroLote.isEmpty();
    }

    @Override
    public String toCSV() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/mm/yyyy");
        return "PERECEDERO;" + getCodigo() + ";" + getNombre() + ";" + getPrecioBase() + ";"
                + getStock() + ";" + isExentoISV() + ";" + fechaVencimiento.format(fmt) + ";" + numeroLote;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public final boolean setFechaVencimiento(LocalDate fechaVencimiento) {
        if (fechaVencimiento != null) {
            this.fechaVencimiento = fechaVencimiento;
            return true;
        }
        return false;
    }

    public String getNumeroLote() {
        return numeroLote;
    }

    public final boolean setNumeroLote(String numeroLote) {
        if (numeroLote != null && !numeroLote.trim().isEmpty()) {
            this.numeroLote = numeroLote.trim().toUpperCase();
            return true;
        }
        return false;
    }
}
