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
                              boolean exentoISV, LocalDate fechaVencimiento, String numeroLote) {
        super(codigo, nombre, precioBase, stockDisponible, exentoISV);
        this.fechaVencimiento = fechaVencimiento;
        this.numeroLote = (numeroLote != null) ? numeroLote.trim() : "";
    }

    public long diasParaVencer() {
        if (fechaVencimiento == null) {
            return Long.MAX_VALUE;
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
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fechaTexto = (fechaVencimiento != null) ? fechaVencimiento.format(formato) : "Sin fecha";
        return "Vence: " + fechaTexto + " | Lote: " + numeroLote + " (" + diasParaVencer() + " días)";
    }

    @Override
    public boolean esValido() {
        return datosBaseValidos() && fechaVencimiento != null && !numeroLote.isEmpty();
    }

    @Override
    public String toCSV() {
        return "perecedero;" + getCodigo() + ";" + getNombre() + ";" + getPrecioBase() + ";"
                + getStock() + ";" + isExentoISV() + ";" + fechaVencimiento + ";" + numeroLote;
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
        if (numeroLote != null) {
            this.numeroLote = numeroLote.trim();
        }
    }
}