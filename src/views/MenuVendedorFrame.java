package views;

import controllers.InventarioController;
import controllers.VentaController;
import models.Producto;
import models.Usuario;
import models.Venta;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class MenuVendedorFrame extends JFrame {

    private final InventarioController inventarioController;
    private final VentaController ventaController;
    private final JFrame loginFrame; // Para poder volver al inicio de sesión
    private final Usuario vendedor;  // Datos del vendedor logueado

    public MenuVendedorFrame(InventarioController inventarioController, JFrame loginFrame, Usuario vendedor) {
        this.inventarioController = inventarioController;
        this.ventaController = new VentaController();
        this.loginFrame = loginFrame;
        this.vendedor = vendedor;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // 1. Configuración básica de la ventana
        setTitle("Panel de Ventas - Vendedor: " + vendedor.getUser());
        setSize(450, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 2. Panel principal con márgenes
        JPanel panelCentral = new JPanel(new BorderLayout(20, 20));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // 3. Título Superior
        JLabel lblTitulo = new JLabel("💼 MENÚ VENDEDOR", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(41, 128, 185)); // Color Azul Ejecutivo
        panelCentral.add(lblTitulo, BorderLayout.NORTH);

        // 4. Panel de Botones distribuidos en cuadrícula (5 filas, 1 columna)
        JPanel panelBotones = new JPanel(new GridLayout(5, 1, 12, 12));

        JButton btnVerProductos = crearBoton("Ver Productos");
        JButton btnBuscarProducto = crearBoton("Buscar Producto");
        JButton btnVenderProducto = crearBoton("Vender Producto 🧾");
        JButton btnVerVentas = crearBoton("Ver Mis Ventas 📄");
        JButton btnCerrarSesion = crearBotonSalir("Cerrar Sesión");

        panelBotones.add(btnVerProductos);
        panelBotones.add(btnBuscarProducto);
        panelBotones.add(btnVenderProducto);
        panelBotones.add(btnVerVentas);
        panelBotones.add(btnCerrarSesion);

        panelCentral.add(panelBotones, BorderLayout.CENTER);
        add(panelCentral);

        // =====================================================================
        // ASIGNACIÓN DE EVENTOS DE LOS BOTONES
        // =====================================================================
        
        btnVerProductos.addActionListener(e -> inventarioController.listarProductos());
        btnBuscarProducto.addActionListener(e -> inventarioController.buscarProducto());
        btnVenderProducto.addActionListener(e -> abrirVentanaVenta());
        btnVerVentas.addActionListener(e -> mostrarHistorialVentas());

        // Botón salir: Cierra esta ventana y regresa al Login de CONFECTEX
        btnCerrarSesion.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(
                    this, 
                    "¿Estás seguro de que deseas cerrar sesión?", 
                    "Cerrar Sesión", 
                    JOptionPane.YES_NO_OPTION
            );
            if (confirmacion == JOptionPane.YES_OPTION) {
                this.dispose(); // Destruye el menú del vendedor
                if (loginFrame != null) {
                    loginFrame.setVisible(true); // Reaparece el Login
                }
            }
        });
    }

    // =====================================================================
    // LÓGICA DE PROCESAMIENTO DE VENTAS GRAFICAS
    // =====================================================================
    private void abrirVentanaVenta() {
        JTextField txtCedula = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtTelefono = new JTextField();

        Object[] formularioCliente = {
            "--- DATOS DE IDENTIFICACIÓN DEL CLIENTE ---",
            "Cédula:", txtCedula,
            "Nombre Completo:", txtNombre,
            "Teléfono:", txtTelefono
        };

        int opcionCliente = JOptionPane.showConfirmDialog(this, formularioCliente, "Nueva Venta - Cliente", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcionCliente != JOptionPane.OK_OPTION) return;

        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (cedula.isEmpty() || nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ La cédula y el nombre son obligatorios.", "Campos vacíos", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Venta> carrito = new ArrayList<>();
        boolean continuarAgregando = true;

        while (continuarAgregando) {
            List<Producto> listaProductos = inventarioController.obtenerProductos();
            if (listaProductos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❌ No hay productos registrados en el inventario.", "Inventario Vacío", JOptionPane.ERROR_MESSAGE);
                break;
            }

            // Búsqueda dinámica con filtro
            JTextField txtBuscar = new JTextField();
            JComboBox<String> cbProductos = new JComboBox<>();
            JTextField txtCantidad = new JTextField("1");

            // Guardamos todos los textos de los productos en una lista para poder filtrarlos
            List<String> textosProductos = new ArrayList<>();
            for (Producto p : listaProductos) {
                String itemStr = p.getNombre() + " (Stock: " + p.getCantidad() + " | Precio: $" + p.getValorVenta() + ")";
                textosProductos.add(itemStr);
                cbProductos.addItem(itemStr);
            }

            // Evento que se dispara cada vez que el usuario escribe algo en "Buscar"
            txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
                private void filtrarLista() {
                    String busqueda = txtBuscar.getText().toLowerCase();
                    cbProductos.removeAllItems();
                    for (String item : textosProductos) {
                        if (item.toLowerCase().contains(busqueda)) {
                            cbProductos.addItem(item);
                        }
                    }
                }
                @Override public void insertUpdate(DocumentEvent e) { filtrarLista(); }
                @Override public void removeUpdate(DocumentEvent e) { filtrarLista(); }
                @Override public void changedUpdate(DocumentEvent e) { filtrarLista(); }
            });

            Object[] formularioProducto = {
                "🔍 Buscar (escribe para filtrar):", txtBuscar,
                "📦 Seleccione el Producto:", cbProductos,
                "🔢 Cantidad a comprar:", txtCantidad
            };

            int opcionProd = JOptionPane.showConfirmDialog(this, formularioProducto, "Agregar al carrito", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcionProd != JOptionPane.OK_OPTION) break;

            if (cbProductos.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "❌ Debes seleccionar un producto válido.", "Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            // Encontrar el objeto Producto basándonos en la selección del ComboBox
            String seleccion = cbProductos.getSelectedItem().toString();
            Producto productoSeleccionado = null;
            for (Producto p : listaProductos) {
                String itemStr = p.getNombre() + " (Stock: " + p.getCantidad() + " | Precio: $" + p.getValorVenta() + ")";
                if (itemStr.equals(seleccion)) {
                    productoSeleccionado = p;
                    break;
                }
            }

            if (productoSeleccionado == null) continue;

            try {
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                if (cantidad <= 0) {
                    JOptionPane.showMessageDialog(this, "❌ La cantidad debe ser un número entero mayor a cero.", "Error", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                // Calcular cuánto lleva de este ítem en el carrito para validar stock real
                int cantidadPreviaEnCarrito = 0;
                for (Venta v : carrito) {
                    if (v.getProducto().equals(productoSeleccionado.getNombre())) {
                        cantidadPreviaEnCarrito += v.getCantidad();
                    }
                }

                if ((cantidad + cantidadPreviaEnCarrito) > productoSeleccionado.getCantidad()) {
                    JOptionPane.showMessageDialog(this, "❌ Stock insuficiente. Solo quedan " + productoSeleccionado.getCantidad() + " unidades.", "Insuficiencia de Inventario", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                double subtotal = cantidad * productoSeleccionado.getValorVenta();
                carrito.add(new Venta("", vendedor.getUser(), cedula, nombre, telefono, productoSeleccionado.getNombre(), cantidad, subtotal));
                
                int rta = JOptionPane.showConfirmDialog(this, "✅ Producto agregado.\n¿Desea agregar otro producto al carrito?", "Carrito", JOptionPane.YES_NO_OPTION);
                continuarAgregando = (rta == JOptionPane.YES_OPTION);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "❌ Ingrese un formato de número entero válido para la cantidad.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }
        }

        // Procesar Facturación Final si el carrito contiene ítems
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Venta cancelada. El carrito de compras quedó vacío.", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String numeroVenta = ventaController.generarNumeroVenta();
        double granTotal = 0;
        StringBuilder resumenFactura = new StringBuilder();
        resumenFactura.append("=== FACTURA EMITIDA ===\n")
                      .append("Factura #: ").append(numeroVenta).append("\n")
                      .append("Cliente: ").append(nombre).append(" (").append(cedula).append(")\n")
                      .append("--------------------------------------------------\n");

        for (Venta item : carrito) {
            Venta ventaFinal = new Venta(numeroVenta, item.getVendedor(), item.getCedulaCliente(), item.getNombreCliente(), item.getTelefonoCliente(), item.getProducto(), item.getCantidad(), item.getTotal());
            
            Producto pActual = null;
            for (Producto prod : inventarioController.obtenerProductos()) {
                if (prod.getNombre().equals(item.getProducto())) {
                    pActual = prod;
                    break;
                }
            }

            if (pActual != null && inventarioController.venderProducto(pActual.getCodigo(), item.getCantidad())) {
                ventaController.guardarVenta(ventaFinal);
                resumenFactura.append("- ").append(item.getProducto()).append(" x").append(item.getCantidad()).append(" : $").append(item.getTotal()).append("\n");
                granTotal += item.getTotal();
            } else {
                resumenFactura.append("❌ Error procesando ítem: ").append(item.getProducto()).append("\n");
            }
        }

        resumenFactura.append("--------------------------------------------------\n")
                      .append("TOTAL COBRADO: $").append(granTotal).append("\n\n")
                      .append("✅ Venta registrada correctamente en el sistema.");

        JTextArea areaTexto = new JTextArea(resumenFactura.toString());
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(areaTexto), "Recibo de Venta - CONFECTEX", JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================================
    // VISUALIZACIÓN EN TABLA DEL HISTORIAL DE FACTURAS PROPIAS
    // =====================================================================
    private void mostrarHistorialVentas() {
        List<Venta> todasLasVentas = ventaController.obtenerVentas();
        Map<String, List<Venta>> ventasAgrupadas = new LinkedHashMap<>();

        for (Venta v : todasLasVentas) {
            if (v.getVendedor().equals(vendedor.getUser())) {
                ventasAgrupadas.computeIfAbsent(v.getNumeroVenta(), k -> new ArrayList<>()).add(v);
            }
        }

        if (ventasAgrupadas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ℹ️ No tienes ventas registradas a tu nombre.", "Sin Ventas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Ventana secundaria limpia para mostrar el listado acumulativo
        JFrame ventanaHistorial = new JFrame("Mis Facturas Registradas - Historial");
        ventanaHistorial.setSize(700, 450); // Ligeramente más ancha
        ventanaHistorial.setLocationRelativeTo(this);

        String[] columnas = {"Factura #", "Cliente", "Cédula", "Productos Vendidos", "Total Facturado"};
        
        // 🔥 MEJORA 1 y 2: Hacer que el modelo no sea editable para evitar doble clics molestos
        DefaultTableModel modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Bloquea la edición de todas las celdas
            }
        };

        for (Map.Entry<String, List<Venta>> entry : ventasAgrupadas.entrySet()) {
            String numFactura = entry.getKey();
            List<Venta> items = entry.getValue();
            Venta primera = items.get(0);

            StringBuilder detalleProductos = new StringBuilder();
            double totalFactura = 0;
            for (Venta item : items) {
                detalleProductos.append(item.getProducto()).append(" (x").append(item.getCantidad()).append(") ");
                totalFactura += item.getTotal();
            }

            modeloTabla.addRow(new Object[]{
                numFactura,
                primera.getNombreCliente(),
                primera.getCedulaCliente(),
                detalleProductos.toString().trim(), // Quitamos espacios en blanco al final
                "$" + totalFactura
            });
        }

        JTable tablaVentas = new JTable(modeloTabla);
        tablaVentas.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaVentas.setRowHeight(25); // Filas un poco más altas para mejor lectura
        
        // 🔥 MEJORA 3: Evitar que se puedan arrastrar y mover las columnas
        tablaVentas.getTableHeader().setReorderingAllowed(false);

        // 🔥 MEJORA 4: Evento para mostrar los productos completos al seleccionar la celda
        tablaVentas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaSeleccionada = tablaVentas.getSelectedRow();
                if (filaSeleccionada != -1) {
                    // Extraemos los datos de la fila
                    String factura = tablaVentas.getValueAt(filaSeleccionada, 0).toString();
                    String cliente = tablaVentas.getValueAt(filaSeleccionada, 1).toString();
                    String cedula = tablaVentas.getValueAt(filaSeleccionada, 2).toString();
                    String productos = tablaVentas.getValueAt(filaSeleccionada, 3).toString();
                    String total = tablaVentas.getValueAt(filaSeleccionada, 4).toString();

                    // Formateamos los productos para que se vean de corrido (como lista)
                    // Reemplazamos el cierre de paréntesis más espacio ") " por un salto de línea
                    String listaProductosFormateada = "- " + productos.replace(") ", ")\n- ");

                    String mensaje = "=== DETALLE DEL PEDIDO ===\n\n"
                                   + "Factura: " + factura + "\n"
                                   + "Cliente: " + cliente + " (C.C. " + cedula + ")\n"
                                   + "Total: " + total + "\n\n"
                                   + "PRODUCTOS EN LA ORDEN:\n"
                                   + listaProductosFormateada;

                    // Mostramos la ventana emergente con el detalle completo
                    JOptionPane.showMessageDialog(ventanaHistorial, mensaje, "Detalle Completo de Factura " + factura, JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        ventanaHistorial.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);
        ventanaHistorial.setVisible(true);
    }

    // Métodos utilitarios de estilo visual para renderización de botones
    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 13));
        boton.setBackground(new Color(236, 240, 241));
        boton.setForeground(new Color(44, 62, 80));
        boton.setFocusPainted(false);
        return boton;
    }

    private JButton crearBotonSalir(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 13));
        boton.setBackground(new Color(231, 76, 60)); // Color Rojo Alerta
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        return boton;
    }
}