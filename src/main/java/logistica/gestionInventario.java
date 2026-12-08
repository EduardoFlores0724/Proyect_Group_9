/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logistica;
import Modelo.Producto;
import Modelo.ProductoNoPerecedero;
import Modelo.ProductoPerecedero;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
/**
 *
 * @author jose.rodriguez
 */
public class gestionInventario {
    private ArrayList<Producto> listaProductos;

    public gestionInventario() {
        this.listaProductos = new ArrayList<>();
    }

    public boolean registrar(Producto nuevo) {
        if (nuevo == null || !nuevo.esValido()) {
            return false;
        }
        if (buscarPorCodigo(nuevo.getCodigo()) != null) {
            return false;
        }
        listaProductos.add(nuevo);
        return true;
    }

    public boolean modificar(String codigoOriginal, Producto productoActualizado) {
        if (productoActualizado == null || !productoActualizado.esValido()) {
            return false;
        }

        int indice = -1;
        for (int i = 0; i < listaProductos.size(); i++) {
            if (listaProductos.get(i).getCodigo().equalsIgnoreCase(codigoOriginal)) {
                indice = i;
                break;
            }
        }
        if (indice == -1) {
            return false;
        }

        if (!codigoOriginal.equalsIgnoreCase(productoActualizado.getCodigo())
                && buscarPorCodigo(productoActualizado.getCodigo()) != null) {
            return false;
        }

        listaProductos.set(indice, productoActualizado);
        return true;
    }

    public boolean eliminar(String codigo) {
        Producto encontrado = buscarPorCodigo(codigo);
        if (encontrado != null) {
            return listaProductos.remove(encontrado);
        }
        return false;
    }

    public Producto buscarPorCodigo(String codigo) {
        for (Producto p : listaProductos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return p;
            }
        }
        return null;
    }

    public ArrayList<Producto> getListaProductos() {
        return listaProductos;
    }

    public double calcularValorTotalInventario() {
        double total = 0;
        for (Producto p : listaProductos) {
            total += p.calcularPrecioFinal() * p.getStock();
        }
        return total;
    }

    public int calcularTotalUnidades() {
        int unidades = 0;
        for (Producto p : listaProductos) {
            unidades += p.getStock();
        }
        return unidades;
    }

    public void guardarArchivo(File archivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
            for (Producto p : listaProductos) {
                bw.write(p.toCSV());
                bw.newLine();
            }
        }
    }

    public void exportarReporte(File archivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
            bw.write("TIPO;CODIGO;NOMBRE;PRECIOBASE;STOCK;EXENTO_ISV;PRECIO_FINAL_UNIT;RESUMEN");
            bw.newLine();
            for (Producto p : listaProductos) {
                bw.write(p.getTipo() + ";" + p.getCodigo() + ";" + p.getNombre() + ";"
                        + String.format("%.2f", p.getPrecioBase()) + ";" + p.getStock() + ";"
                        + (p.isExentoISV() ? "SI" : "NO") + ";"
                        + String.format("%.2f", p.calcularPrecioFinal()) + ";"
                        + p.generarResumen());
                bw.newLine();
            }
        }
    }

    public void cargarDesdeArchivo(File archivo) throws IOException {
        ArrayList<Producto> cargados = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] d = linea.split(";");
                if (d.length == 8) {
                    String tipo = d[0];
                    String codigo = d[1];
                    String nombre = d[2];
                    double precio = Double.parseDouble(d[3]);
                    int stock = Integer.parseInt(d[4]);
                    boolean exento = Boolean.parseBoolean(d[5]);

                    if ("Perecedero".equals(tipo)) {
                        LocalDate fecha = LocalDate.parse(d[6], fmt);
                        String lote = d[7];
                        cargados.add(new ProductoPerecedero(codigo, nombre, precio, stock, exento, fecha, lote));
                    } else if ("Noperecedero".equals(tipo)) {
                        String cat = d[6];
                        int garantia = Integer.parseInt(d[7]);
                        cargados.add(new ProductoNoPerecedero(codigo, nombre, precio, stock, exento, cat, garantia));
                    }
                }
            }
        }
        this.listaProductos = cargados;
    }
}