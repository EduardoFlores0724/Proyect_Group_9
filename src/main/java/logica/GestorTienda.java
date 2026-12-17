/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Logica;

import Modelo.DetalleVenta;
import Modelo.Producto;
import Modelo.ProductoNoPerecedero;
import Modelo.ProductoPerecedero;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestorTienda {
    private final List<Producto> inventario = new ArrayList<>();
    private static final String ARCHIVO_CSV = "inventario_pos.csv";

    public GestorTienda() {
        cargarDesdeCSV();
        if (inventario.isEmpty()) {
            cargarDatosEjemplo();
        }
    }

    private void cargarDatosEjemplo() {
        registrarProducto(new ProductoPerecedero("PER01", "Leche Entera 1L", 28.00, 4, false,
                LocalDate.now().plusDays(5), "L-2026-A"));
        registrarProducto(new ProductoNoPerecedero("NPE01", "Cuaderno Espiral", 65.00, 25, false,
                "Papelería", 6));
    }

    public boolean registrarProducto(Producto p) {
        if (p == null || !p.esValido() || buscarPorCodigo(p.getCodigo()) != null) {
            return false;
        }
        inventario.add(p);
        return true;
    }

    public boolean eliminarProducto(String codigo) {
        Producto encontrado = buscarPorCodigo(codigo);
        if (encontrado != null) {
            return inventario.remove(encontrado);
        }
        return false;
    }

    public Producto buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        String buscado = codigo.trim().toUpperCase();
        for (Producto p : inventario) {
            if (p.getCodigo().equalsIgnoreCase(buscado)) {
                return p;
            }
        }
        return null;
    }

    public List<Producto> buscarPorNombre(String texto) {
        List<Producto> resultados = new ArrayList<>();
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        for (Producto p : inventario) {
            if (p.getNombre().toLowerCase().contains(filtro)
                    || p.getCodigo().toLowerCase().contains(filtro)) {
                resultados.add(p);
            }
        }
        return resultados;
    }

    public List<Producto> getInventario() {
        return inventario;
    }

    public List<Producto> getAlertasStockBajo(int limiteStock) {
        List<Producto> alertas = new ArrayList<>();
        for (Producto p : inventario) {
            if (p.getStock() <= limiteStock) {
                alertas.add(p);
            }
        }
        return alertas;
    }

    public List<ProductoPerecedero> getAlertasProximosAVencer(long diasLimite) {
        List<ProductoPerecedero> alertas = new ArrayList<>();
        for (Producto p : inventario) {
            if (p instanceof ProductoPerecedero) {
                ProductoPerecedero pp = (ProductoPerecedero) p;
                if (pp.diasParaVencer() <= diasLimite) {
                    alertas.add(pp);
                }
            }
        }
        return alertas;
    }

    public String procesarVenta(List<DetalleVenta> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            return "El carrito está vacío.";
        }
        for (DetalleVenta item : carrito) {
            if (item.getProducto() == null || item.getCantidad() > item.getProducto().getStock()) {
                return "Stock insuficiente para: "
                        + (item.getProducto() != null ? item.getProducto().getNombre() : "producto");
            }
        }

        StringBuilder factura = new StringBuilder();
        factura.append("============== FACTURA PUNTO DE VENTA ==============\n");
        double totalGeneral = 0.0;

        for (DetalleVenta item : carrito) {
            Producto prod = item.getProducto();
            prod.descontarStock(item.getCantidad());
            double subtotal = item.calcularSubtotalLinea();
            totalGeneral += subtotal;

            factura.append(String.format("%s (%s) x%d -> L. %.2f%n",
                    prod.getNombre(), prod.getCodigo(), item.getCantidad(), subtotal));
        }

        factura.append("----------------------------------------------------\n");
        factura.append(String.format("TOTAL A PAGAR: L. %.2f%n", totalGeneral));
        factura.append("====================================================\n");
        guardarEnCSV();
        return factura.toString();
    }

    public void guardarEnCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_CSV))) {
            for (Producto p : inventario) {
                pw.println(p.toCSV());
            }
        } catch (IOException ex) {
            System.err.println("Error al guardar CSV: " + ex.getMessage());
        }
    }

    public final void cargarDesdeCSV() {
        File archivo = new File(ARCHIVO_CSV);
        if (!archivo.exists()) {
            return;
        }

        inventario.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(";");
                if (partes.length >= 7) {
                    String tipo = partes[0].trim();
                    String codigo = partes[1].trim();
                    String nombre = partes[2].trim();
                    double precio = Double.parseDouble(partes[3].trim());
                    int stock = Integer.parseInt(partes[4].trim());
                    boolean exento = Boolean.parseBoolean(partes[5].trim());

                    if (tipo.equalsIgnoreCase("perecedero") && partes.length >= 8) {
                        LocalDate fecha = LocalDate.parse(partes[6].trim());
                        String lote = partes[7].trim();
                        ProductoPerecedero pp = new ProductoPerecedero(
                                codigo, nombre, precio, stock, exento, fecha, lote);
                        if (pp.esValido()) {
                            inventario.add(pp);
                        }
                    } else if (tipo.equalsIgnoreCase("noPerecedero") && partes.length >= 8) {
                        String cat = partes[6].trim();
                        int garantia = Integer.parseInt(partes[7].trim());
                        ProductoNoPerecedero pnp = new ProductoNoPerecedero(
                                codigo, nombre, precio, stock, exento, cat, garantia);
                        if (pnp.esValido()) {
                            inventario.add(pnp);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("Error al cargar CSV: " + ex.getMessage());
        }
    }
}
