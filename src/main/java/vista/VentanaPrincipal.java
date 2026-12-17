/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;
import Logica.GestorTienda;
import Modelo.DetalleVenta;
import Modelo.Producto;
import Modelo.ProductoNoPerecedero;
import Modelo.ProductoPerecedero;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author HP
 */
public class VentanaPrincipal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());
    
    private final GestorTienda gestor = new GestorTienda();
    private final List<DetalleVenta> carrito = new ArrayList<>();
    private DefaultTableModel modeloInventario;
    private DefaultTableModel modeloCarrito;
    private String usuarioActual = "Invitado";

    
    private void refrescarCarrito() {
        if (modeloCarrito == null) {
            return;
        }
        modeloCarrito.setRowCount(0);
        double totalGeneral = 0.0;
        for (DetalleVenta dv : carrito) {
            double subtotal = dv.calcularSubtotalLinea();
            totalGeneral += subtotal;
            modeloCarrito.addRow(new Object[]{
                dv.getProducto().getCodigo(),
                dv.getProducto().getNombre(),
                dv.getCantidad(),
                String.format("L. %.2f", subtotal)
            });
        }
        if (txtFactura != null && !carrito.isEmpty()) {
            txtFactura.setText(String.format("Ítems en carrito: %d%nTotal estimado: L. %.2f%n"
                    + "Presiona 'Cobrar / Facturar' para emitir recibo.", carrito.size(), totalGeneral));
        }
    }
   
    private void refrescarTodo() {
        cargarTablaInventario(gestor.getInventario());
        cargarComboProductosVenta();
        refrescarCarrito();
        refrescarAlertas();
    }
    private void cargarTablaInventario(List<Producto> lista) {
        if (modeloInventario == null) {
            return;
        }
        modeloInventario.setRowCount(0);
        for (Producto p : lista) {
            modeloInventario.addRow(new Object[]{
                p.getCodigo(),
                p.getNombre(),
                p.getTipo(),
                String.format("L. %.2f", p.calcularPrecioFinal()),
                p.getStock(),
                p.generarResumen()
            });
        }
    }
    
    private void cargarComboProductosVenta() {
        if (cmbProductosVenta == null) {
            return;
        }
        cmbProductosVenta.removeAllItems();
        for (Producto p : gestor.getInventario()) {
            if (p.getStock() > 0) {
                cmbProductosVenta.addItem(
                        p.getCodigo() + " - " + p.getNombre() + " (Stock: " + p.getStock() + ")");
            }
        }
    }
    
    private void refrescarAlertas() {
        if (txtAlertas == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== STOCK BAJO (<= 5 UNIDADES) ===\n");
        List<Producto> bajos = gestor.getAlertasStockBajo(5);
        if (bajos.isEmpty()) {
            sb.append("Sin productos con stock bajo.\n");
        } else {
            for (Producto p : bajos) {
                sb.append(String.format("• [%s] %s -> Stock: %d%n",
                        p.getCodigo(), p.getNombre(), p.getStock()));
            }
        }

        sb.append("\n=== PRÓXIMOS A VENCER (<= 7 DÍAS) ===\n");
        List<ProductoPerecedero> porVencer = gestor.getAlertasProximosAVencer(7);
        if (porVencer.isEmpty()) {
            sb.append("Sin productos próximos a vencer.\n");
        } else {
            for (ProductoPerecedero pp : porVencer) {
                sb.append(String.format("• [%s] %s -> Vence en %d días | Lote: %s%n",
                        pp.getCodigo(), pp.getNombre(), pp.diasParaVencer(), pp.getNumeroLote()));
            }
        }
        txtAlertas.setText(sb.toString());
    }
    private void inicializarTablasYDatos() {
        modeloInventario = new DefaultTableModel(
                new String[]{"Código", "Nombre", "Tipo", "Precio Final", "Stock", "Detalle"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        if (tablaInventario != null) {
            tablaInventario.setModel(modeloInventario);
        }

        modeloCarrito = new DefaultTableModel(
                new String[]{"Código", "Producto", "Cantidad", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        if (tablaCarrito != null) {
            tablaCarrito.setModel(modeloCarrito);
        }

        if (txtCantidadVenta != null) {
            txtCantidadVenta.setText("1");
        }
        if (txtVence != null) {
            txtVence.setText(LocalDate.now().plusDays(10).toString());
        }
        refrescarTodo();
    }
    
    private void buscarProductoEnPOS() {
        if (txtBuscarPOS == null || cmbProductosVenta == null) {
            return;
        }
        String texto = txtBuscarPOS.getText().trim().toLowerCase();
        cmbProductosVenta.removeAllItems();

        for (Producto p : gestor.getInventario()) {
            boolean coincide = texto.isEmpty()
                    || p.getCodigo().toLowerCase().contains(texto)
                    || p.getNombre().toLowerCase().contains(texto);
            if (p.getStock() > 0 && coincide) {
                cmbProductosVenta.addItem(
                        p.getCodigo() + " - " + p.getNombre() + " (Stock: " + p.getStock() + ")");
            }
        }

        if (cmbProductosVenta.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No se encontraron productos con stock que coincidan con: " + txtBuscarPOS.getText());
            cargarComboProductosVenta();
        }
    }
    
    private void limpiarCamposInventario() {
        if (txtCodigo != null) txtCodigo.setText("");
        if (txtNombre != null) txtNombre.setText("");
        if (txtPrecio != null) txtPrecio.setText("");
        if (txtStock != null) txtStock.setText("");
        if (txtNumlote != null) txtNumlote.setText("");
        if (chkExento != null) chkExento.setSelected(false);
        if (tablaInventario != null) tablaInventario.clearSelection();
    }
    
    private java.util.Map<String, String> cargarMapaUsuarios(java.io.File archivo) throws java.io.IOException {
        java.util.Map<String, String> mapa = new java.util.LinkedHashMap<>();
        mapa.put("admin", "1234");

        if (archivo.exists()) {
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(archivo))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] partes = linea.split(",", 2);
                    if (partes.length == 2 && !partes[0].isBlank()) {
                        mapa.put(partes[0].trim(), partes[1].trim());
                    }
                }
            }
        }
        return mapa;
    }

    private void guardarMapaUsuarios(java.io.File archivo, java.util.Map<String, String> mapa) throws java.io.IOException {
        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(archivo))) {
            for (java.util.Map.Entry<String, String> entry : mapa.entrySet()) {
                pw.println(entry.getKey() + "," + entry.getValue());
            }
        }
    }
    

    /**
     * Creates new form VentanaPrincipal
     */
    public VentanaPrincipal(String usuarioActivo) {
        initComponents();
        inicializarTablasYDatos();
        this.usuarioActual = (usuarioActivo == null || usuarioActivo.isBlank()) ? "Invitado" : usuarioActivo;
        if (lblUsuarioActivo != null) {
            lblUsuarioActivo.setText("Usuario: " + this.usuarioActual);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        txtCodigo = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        txtVence = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        txtStock = new javax.swing.JTextField();
        txtNumlote = new javax.swing.JTextField();
        chkExento = new javax.swing.JCheckBox();
        cmbTipo = new javax.swing.JComboBox<>();
        btnRegistrar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnGuardarCSV = new javax.swing.JButton();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaInventario = new javax.swing.JTable();
        lblUsuarioActivo2 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        btnActualizar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtAlertas = new javax.swing.JTextArea();
        lblUsuarioActivo = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        cmbProductosVenta = new javax.swing.JComboBox<>();
        txtBuscarPOS = new javax.swing.JTextField();
        btnFacturar = new javax.swing.JButton();
        btnLimbiarCarrito = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnAgregarCarrito = new javax.swing.JButton();
        chkClienteFrecuente = new javax.swing.JCheckBox();
        btnQuitarItem = new javax.swing.JButton();
        txtCantidadVenta = new javax.swing.JTextField();
        jScrollPane5 = new javax.swing.JScrollPane();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablaCarrito = new javax.swing.JTable();
        jScrollPane4 = new javax.swing.JScrollPane();
        txtFactura = new javax.swing.JTextArea();
        lblUsuarioActivo1 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txtNuevoUsuario = new javax.swing.JTextField();
        txtNuevaClave = new javax.swing.JPasswordField();
        txtConfirmarClave = new javax.swing.JPasswordField();
        btnCrearUsuario = new javax.swing.JButton();
        lblUsuarioActivo3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jTabbedPane1.setBackground(new java.awt.Color(204, 255, 255));

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Registro de Productos"));

        jLabel4.setText("Codigo");

        jLabel5.setText("Precio Base");

        jLabel6.setText("Tipo Producto");

        jLabel7.setText("Vence(YYYY-MM-DD)");

        txtVence.addActionListener(this::txtVenceActionPerformed);

        jLabel8.setText("Nombre");

        jLabel9.setText("Stock");

        jLabel10.setText("Impuesto");

        jLabel11.setText("Numero de Lote");

        chkExento.setText("Exento ISV");

        cmbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Perecedero", "No Perecedero" }));

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnGuardarCSV.setText("Guardar");
        btnGuardarCSV.addActionListener(this::btnGuardarCSVActionPerformed);

        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        jLabel12.setText("Buscar");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(58, 58, 58)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtCodigo)
                            .addComponent(txtPrecio)
                            .addComponent(txtVence)
                            .addComponent(cmbTipo, 0, 161, Short.MAX_VALUE))
                        .addGap(50, 50, 50))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnRegistrar)
                        .addGap(18, 18, 18)
                        .addComponent(btnEliminar)
                        .addGap(18, 18, 18)
                        .addComponent(btnGuardarCSV)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8)
                            .addComponent(jLabel9)
                            .addComponent(jLabel11)
                            .addComponent(jLabel10))
                        .addGap(37, 37, 37)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(chkExento)
                            .addComponent(txtNumlote, javax.swing.GroupLayout.DEFAULT_SIZE, 161, Short.MAX_VALUE)
                            .addComponent(txtStock)
                            .addComponent(txtNombre)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnBuscar)))
                .addContainerGap(251, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel8)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9)
                    .addComponent(txtStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel10)
                    .addComponent(chkExento)
                    .addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtVence, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(txtNumlote, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar)
                    .addComponent(btnEliminar)
                    .addComponent(btnGuardarCSV)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar)
                    .addComponent(jLabel12))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tablaInventario.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tablaInventario);

        jScrollPane6.setViewportView(jScrollPane1);

        lblUsuarioActivo2.setText("Usuario Activo");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lblUsuarioActivo2, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblUsuarioActivo2)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Inventario", jPanel3);

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        txtAlertas.setColumns(20);
        txtAlertas.setRows(5);
        jScrollPane2.setViewportView(txtAlertas);

        lblUsuarioActivo.setText("Usuario Activo");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 751, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(lblUsuarioActivo, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(btnActualizar)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addComponent(lblUsuarioActivo))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Alertas", jPanel4);

        cmbProductosVenta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Perecedero", "No Perecedero" }));

        txtBuscarPOS.addActionListener(this::txtBuscarPOSActionPerformed);

        btnFacturar.setText("Facturar");
        btnFacturar.addActionListener(this::btnFacturarActionPerformed);

        btnLimbiarCarrito.setText("Limpiar");
        btnLimbiarCarrito.addActionListener(this::btnLimbiarCarritoActionPerformed);

        jLabel1.setText("Buscar Producto");

        jLabel2.setText("Selecionar");

        jLabel3.setText("Cantidad");

        btnAgregarCarrito.setText("Agregar Al Carrito");
        btnAgregarCarrito.addActionListener(this::btnAgregarCarritoActionPerformed);

        chkClienteFrecuente.setText("-5% cliente frecuente");

        btnQuitarItem.setText("Quitar Prod.");
        btnQuitarItem.addActionListener(this::btnQuitarItemActionPerformed);

        txtCantidadVenta.addActionListener(this::txtCantidadVentaActionPerformed);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(txtBuscarPOS, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbProductosVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(txtCantidadVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 207, Short.MAX_VALUE)
                        .addComponent(btnAgregarCarrito)
                        .addGap(12, 12, 12))
                    .addComponent(jLabel3))
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(89, 89, 89)
                        .addComponent(chkClienteFrecuente)
                        .addGap(45, 45, 45))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addComponent(btnQuitarItem)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnFacturar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnLimbiarCarrito)
                        .addContainerGap())))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(23, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(jLabel2)
                        .addComponent(chkClienteFrecuente))
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCantidadVenta, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cmbProductosVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtBuscarPOS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnFacturar)
                        .addComponent(btnLimbiarCarrito)
                        .addComponent(btnAgregarCarrito)
                        .addComponent(btnQuitarItem)))
                .addGap(32, 32, 32))
        );

        tablaCarrito.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(tablaCarrito);

        jScrollPane5.setViewportView(jScrollPane3);

        txtFactura.setColumns(20);
        txtFactura.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        txtFactura.setRows(5);
        jScrollPane4.setViewportView(txtFactura);

        lblUsuarioActivo1.setText("Usuario Activo");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 474, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lblUsuarioActivo1, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                    .addComponent(jScrollPane4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblUsuarioActivo1)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Punto de Venta", jPanel2);

        jPanel8.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "REGISTRAR NUEVA CUENTA/USUARIO", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.DEFAULT_POSITION));

        jLabel13.setText("Nuevo Usuario");

        jLabel14.setText("Contraseña");

        jLabel15.setText("Confirmar Contraseña");

        btnCrearUsuario.setText("Crear Nuevo Usuario");
        btnCrearUsuario.addActionListener(this::btnCrearUsuarioActionPerformed);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap(42, Short.MAX_VALUE)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel14)
                            .addComponent(jLabel13))
                        .addGap(374, 374, 374))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel8Layout.createSequentialGroup()
                        .addComponent(jLabel15)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNuevaClave, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtConfirmarClave, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNuevoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap())))
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(150, 150, 150)
                .addComponent(btnCrearUsuario)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(66, 66, 66)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtNuevoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNuevaClave, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(txtConfirmarClave, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnCrearUsuario)
                .addContainerGap(104, Short.MAX_VALUE))
        );

        lblUsuarioActivo3.setText("Usuario Activo");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap(255, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(184, 184, 184))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addComponent(lblUsuarioActivo3, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(85, 85, 85)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 40, Short.MAX_VALUE)
                .addComponent(lblUsuarioActivo3)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Usuario", jPanel7);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
        int fila = tablaInventario.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona primero un producto en la tabla.");
            return;
        }

        String codigo = modeloInventario.getValueAt(fila, 0).toString();
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el producto con código " + codigo + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION && gestor.eliminarProducto(codigo)) {
            gestor.guardarEnCSV();
            limpiarCamposInventario();
            refrescarTodo();
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnAgregarCarritoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarCarritoActionPerformed
        // TODO add your handling code here:
        try {
            Object seleccionado = cmbProductosVenta.getSelectedItem();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "No hay productos disponibles.");
                return;
            }

            String codigo = seleccionado.toString().split(" - ")[0].trim();
            Producto prod = gestor.buscarPorCodigo(codigo);
            int cantidad = Integer.parseInt(txtCantidadVenta.getText().trim());

            if (prod == null || cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "Ingresa una cantidad mayor que 0.");
                return;
            }

            int enCarrito = 0;
            for (DetalleVenta dv : carrito) {
                if (dv.getProducto().getCodigo().equalsIgnoreCase(prod.getCodigo())) {
                    enCarrito += dv.getCantidad();
                }
            }

            if (cantidad + enCarrito > prod.getStock()) {
                JOptionPane.showMessageDialog(this,
                        "Stock insuficiente. Disponible: " + prod.getStock());
                return;
            }

            carrito.add(new DetalleVenta(prod, cantidad, chkClienteFrecuente.isSelected()));
            txtCantidadVenta.setText("1");
            refrescarCarrito();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.");
        }
    }//GEN-LAST:event_btnAgregarCarritoActionPerformed

    private void btnQuitarItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarItemActionPerformed
        // TODO add your handling code here:
        int fila = tablaCarrito.getSelectedRow();
        if (fila >= 0 && fila < carrito.size()) {
            carrito.remove(fila);
            refrescarCarrito();
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un ítem en la tabla del carrito.");
        }
    }//GEN-LAST:event_btnQuitarItemActionPerformed

    private void btnFacturarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacturarActionPerformed
        // TODO add your handling code here:
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito está vacío.");
            return;
        }

        String recibo = gestor.procesarVenta(carrito);
        txtFactura.setText(recibo);

        if (!recibo.startsWith("El carrito") && !recibo.startsWith("Stock insuficiente")) {
            carrito.clear();
            refrescarTodo();
        }
    }//GEN-LAST:event_btnFacturarActionPerformed

    private void btnLimbiarCarritoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimbiarCarritoActionPerformed
        // TODO add your handling code here:
        carrito.clear();
        txtFactura.setText("");
        refrescarCarrito();
    }//GEN-LAST:event_btnLimbiarCarritoActionPerformed

    private void txtBuscarPOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarPOSActionPerformed
        // TODO add your handling code here:
        buscarProductoEnPOS();
    }//GEN-LAST:event_txtBuscarPOSActionPerformed

    private void txtVenceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtVenceActionPerformed
        // TODO add your handling code here:
        if ("Perecedero".equals(cmbTipo.getSelectedItem())) {
            txtVence.setText(LocalDate.now().plusDays(10).toString());
            txtNumlote.setText("");
        } else {
            txtVence.setText("Papelería");
            txtNumlote.setText("12");
        }
    }//GEN-LAST:event_txtVenceActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        // TODO add your handling code here:
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            boolean exento = chkExento.isSelected();

            Producto nuevo;
            if ("Perecedero".equals(cmbTipo.getSelectedItem())) {
                LocalDate fecha = LocalDate.parse(txtVence.getText().trim());
                String lote = txtNumlote.getText().trim();
                nuevo = new ProductoPerecedero(codigo, nombre, precio, stock, exento, fecha, lote);
            } else {
                String categoria = txtVence.getText().trim();
                int garantia = Integer.parseInt(txtNumlote.getText().trim());
                nuevo = new ProductoNoPerecedero(codigo, nombre, precio, stock, exento, categoria, garantia);
            }

            if (gestor.registrarProducto(nuevo)) {
                gestor.guardarEnCSV();
                JOptionPane.showMessageDialog(this, "Producto registrado y guardado en CSV.");
                limpiarCamposInventario();
                refrescarTodo();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Revisa los datos: código único, nombre de al menos 2 caracteres, precio > 0 y stock >= 0.",
                        "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Precio, stock o meses de garantía deben ser números válidos.",
                    "Error numérico", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "La fecha debe tener el formato AAAA-MM-DD (ejemplo: 2026-12-25).",
                    "Fecha inválida", JOptionPane.ERROR_MESSAGE);
        }
        
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnGuardarCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarCSVActionPerformed
        // TODO add your handling code here:
        gestor.guardarEnCSV();
        JOptionPane.showMessageDialog(this, "Inventario guardado en CSV.");
    }//GEN-LAST:event_btnGuardarCSVActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        // TODO add your handling code here:
        cargarTablaInventario(gestor.buscarPorNombre(txtBuscar.getText()));
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        // TODO add your handling code here:
        refrescarAlertas();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void txtCantidadVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantidadVentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadVentaActionPerformed

    private void btnCrearUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearUsuarioActionPerformed
        // TODO add your handling code here:
        String nuevoUsuario = txtNuevoUsuario.getText().trim();
        String nuevaClave = new String(txtNuevaClave.getPassword()).trim();
        String confirmarClave = new String(txtConfirmarClave.getPassword()).trim();

        if (nuevoUsuario.length() < 3) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "El nombre de usuario debe tener al menos 3 caracteres.",
                    "Usuario inválido", javax.swing.JOptionPane.WARNING_MESSAGE);
            txtNuevoUsuario.requestFocus();
            return;
        }

        if (nuevaClave.length() < 4) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "La contraseña debe tener al menos 4 caracteres.",
                    "Contraseña muy corta", javax.swing.JOptionPane.WARNING_MESSAGE);
            txtNuevaClave.requestFocus();
            return;
        }

        if (!nuevaClave.equals(confirmarClave)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Las contraseñas no coinciden. Revísalas e inténtalo de nuevo.",
                    "Contraseñas distintas", javax.swing.JOptionPane.WARNING_MESSAGE);
            txtConfirmarClave.setText("");
            txtConfirmarClave.requestFocus();
            return;
        }

        try {
            java.io.File archivo = new java.io.File("usuarios.csv");
            java.util.Map<String, String> mapaUsuarios = cargarMapaUsuarios(archivo);

            if (mapaUsuarios.containsKey(nuevoUsuario)) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Ese nombre de usuario ya existe.",
                        "Usuario duplicado", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }

            mapaUsuarios.put(nuevoUsuario, nuevaClave);
            guardarMapaUsuarios(archivo, mapaUsuarios);

            javax.swing.JOptionPane.showMessageDialog(this,
                    "Usuario '" + nuevoUsuario + "' registrado correctamente.");
            txtNuevoUsuario.setText("");
            txtNuevaClave.setText("");
            txtConfirmarClave.setText("");
        } catch (java.io.IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el usuario: " + ex.getMessage(),
                    "Error de archivo", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCrearUsuarioActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        
    java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal("Invitado").setVisible(true));

    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnAgregarCarrito;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCrearUsuario;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnFacturar;
    private javax.swing.JButton btnGuardarCSV;
    private javax.swing.JButton btnLimbiarCarrito;
    private javax.swing.JButton btnQuitarItem;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JCheckBox chkClienteFrecuente;
    private javax.swing.JCheckBox chkExento;
    private javax.swing.JComboBox<String> cmbProductosVenta;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblUsuarioActivo;
    private javax.swing.JLabel lblUsuarioActivo1;
    private javax.swing.JLabel lblUsuarioActivo2;
    private javax.swing.JLabel lblUsuarioActivo3;
    private javax.swing.JTable tablaCarrito;
    private javax.swing.JTable tablaInventario;
    private javax.swing.JTextArea txtAlertas;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtBuscarPOS;
    private javax.swing.JTextField txtCantidadVenta;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JPasswordField txtConfirmarClave;
    private javax.swing.JTextArea txtFactura;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JPasswordField txtNuevaClave;
    private javax.swing.JTextField txtNuevoUsuario;
    private javax.swing.JTextField txtNumlote;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtStock;
    private javax.swing.JTextField txtVence;
    // End of variables declaration//GEN-END:variables
}
