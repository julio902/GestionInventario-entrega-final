package views;

import controllers.InventarioController;
import controllers.UsuarioController;
import controllers.VentaController;
import models.Administrador;
import models.Almacenista;
import models.Usuario;
import models.Vendedor;
import models.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class MenuAdministradorFrame extends JFrame {

    private final UsuarioController usuarioController = new UsuarioController();
    private final InventarioController inventarioController;
    private final VentaController ventaController = new VentaController();

    // Tablas y modelos para actualizar datos
    private DefaultTableModel modeloTablaUsuarios;
    private JComboBox<String> cbUsuariosEliminar;
    private JTextArea txtResumenVentas;

    public MenuAdministradorFrame(InventarioController inventarioController) {
        this.inventarioController = inventarioController;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Bienvenido al menu de administrador");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // ==========================================
        // PESTAÑAS (JTabbedPane)
        // ==========================================
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Registrar usuario", crearPanelRegistrar());
        tabbedPane.addTab("Listar usuarios", crearPanelListar());
        tabbedPane.addTab("Eliminar usuarios", crearPanelEliminar());
        tabbedPane.addTab("Gestión de inventario", crearPanelInventario());
        tabbedPane.addTab("Resumen de ventas", crearPanelVentas());

        // Evento para actualizar las tablas/listas cada vez que se cambia de pestaña
        tabbedPane.addChangeListener(e -> {
            actualizarTablaUsuarios();
            actualizarComboEliminar();
            actualizarResumenVentas();
        });

        add(tabbedPane, BorderLayout.CENTER);

        // ==========================================
        // BOTÓN CERRAR SESIÓN (Zona inferior)
        // ==========================================
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCerrarSesion = new JButton("Cerrar Sesión / Volver al Login");
        btnCerrarSesion.setBackground(new Color(231, 76, 60)); // Rojo suave
        btnCerrarSesion.setForeground(Color.WHITE);
        btnCerrarSesion.setFocusPainted(false);
        
        btnCerrarSesion.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "¿Seguro que desea cerrar sesión?", "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose(); // Cierra esta ventana
                new MenuLogin().mostrarLogin(); // Vuelve a abrir el login
            }
        });

        panelSur.add(btnCerrarSesion);
        add(panelSur, BorderLayout.SOUTH);
    }

    // ==========================================
    // PESTAÑA 1: REGISTRAR USUARIO
    // ==========================================
    private JPanel crearPanelRegistrar() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtUsuario = new JTextField(15);
        JPasswordField txtPassword = new JPasswordField(15);
        JComboBox<String> cbRol = new JComboBox<>(new String[]{"Administrador", "Almacenista", "Vendedor"});
        JButton btnRegistrar = new JButton("Registrar Usuario");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Usuario (Nombre):"), gbc);
        gbc.gridx = 1; panel.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1; panel.add(txtPassword, gbc);
        
        // Nota explicativa de la contraseña
        gbc.gridx = 1; gbc.gridy = 2;
        JLabel lblRequisitos = new JLabel("<html><small>Mín 8 caracteres, 1 mayúscula, 1 minúscula, 1 número y 1 símbolo</small></html>");
        lblRequisitos.setForeground(Color.GRAY);
        panel.add(lblRequisitos, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1; panel.add(cbRol, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        panel.add(btnRegistrar, gbc);

        btnRegistrar.addActionListener(e -> {
            String user = txtUsuario.getText().trim();
            String pass = new String(txtPassword.getPassword());
            int rolIndex = cbRol.getSelectedIndex();

            if (user.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre de usuario no puede estar vacío.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!validarContrasena(pass)) {
                JOptionPane.showMessageDialog(this, "Contraseña inválida. Revise los requisitos.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String correo = user.toLowerCase() + "@confectexctg.com";
            Usuario nuevo = switch (rolIndex) {
                case 0 -> new Administrador(user, correo, pass);
                case 1 -> new Almacenista(user, correo, pass);
                case 2 -> new Vendedor(user, correo, pass);
                default -> null;
            };

            if (usuarioController.registrarUsuario(nuevo)) {
                JOptionPane.showMessageDialog(this, " Usuario creado correctamente.\nCorreo generado: " + correo, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                txtUsuario.setText("");
                txtPassword.setText("");
            } else {
                JOptionPane.showMessageDialog(this, " El usuario o correo ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    // ==========================================
    // PESTAÑA 2: LISTAR USUARIOS
    // ==========================================
    private JPanel crearPanelListar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloTablaUsuarios = new DefaultTableModel(new String[]{"Usuario", "Rol", "Correo"}, 0);
        JTable tablaUsuarios = new JTable(modeloTablaUsuarios);
        tablaUsuarios.setEnabled(false); // Para que no sea editable
        
        panel.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);
        return panel;
    }

    private void actualizarTablaUsuarios() {
        if (modeloTablaUsuarios == null) return;
        modeloTablaUsuarios.setRowCount(0); // Limpiar tabla
        List<Usuario> lista = usuarioController.obtenerUsuarios();
        for (Usuario u : lista) {
            modeloTablaUsuarios.addRow(new Object[]{u.getUser(), u.getRol(), u.getCorreo()});
        }
    }

    // ==========================================
    // PESTAÑA 3: ELIMINAR USUARIO
    // ==========================================
    private JPanel crearPanelEliminar() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        cbUsuariosEliminar = new JComboBox<>();
        JButton btnEliminar = new JButton("Eliminar Usuario Seleccionado");
        btnEliminar.setBackground(new Color(231, 76, 60));
        btnEliminar.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Seleccione el usuario:"), gbc);
        gbc.gridx = 1; panel.add(cbUsuariosEliminar, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(btnEliminar, gbc);

        btnEliminar.addActionListener(e -> {
            if (cbUsuariosEliminar.getSelectedItem() == null) return;
            
            String seleccion = cbUsuariosEliminar.getSelectedItem().toString();
            String user = seleccion.split(" - ")[0]; // Extraer solo el nombre de usuario

            int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar a " + user + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (usuarioController.eliminarUsuario(user)) {
                    JOptionPane.showMessageDialog(this, "✅ Usuario eliminado correctamente.");
                    actualizarComboEliminar();
                    actualizarTablaUsuarios();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ No se pudo eliminar el usuario.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    private void actualizarComboEliminar() {
        if (cbUsuariosEliminar == null) return;
        cbUsuariosEliminar.removeAllItems();
        List<Usuario> lista = usuarioController.obtenerUsuarios();
        for (Usuario u : lista) {
            cbUsuariosEliminar.addItem(u.getUser() + " - " + u.getRol());
        }
    }

    // ==========================================
    // PESTAÑA 4: GESTIÓN DE INVENTARIO
    // ==========================================
    private JPanel crearPanelInventario() {
        // En lugar de devolver un panel vacío con texto, 
        // devolvemos nuestra nueva clase panel
        return new MenuInventarioAdminPanel(inventarioController);
    }

    // ==========================================
    // PESTAÑA 5: RESUMEN DE VENTAS
    // ==========================================
    private JPanel crearPanelVentas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtResumenVentas = new JTextArea();
        txtResumenVentas.setEditable(false);
        txtResumenVentas.setFont(new Font("Monospaced", Font.PLAIN, 12));

        panel.add(new JScrollPane(txtResumenVentas), BorderLayout.CENTER);
        return panel;
    }

    private void actualizarResumenVentas() {
        if (txtResumenVentas == null) return;
        
        List<Venta> todasLasVentas = ventaController.obtenerVentas();
        if (todasLasVentas.isEmpty()) {
            txtResumenVentas.setText("No hay ventas registradas en el sistema.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        Map<String, List<Venta>> ventasAgrupadas = new LinkedHashMap<>();
        for (Venta v : todasLasVentas) {
            ventasAgrupadas.computeIfAbsent(v.getNumeroVenta(), k -> new ArrayList<>()).add(v);
        }

        double granTotalSistema = 0;
        for (Map.Entry<String, List<Venta>> entry : ventasAgrupadas.entrySet()) {
            String numFactura = entry.getKey();
            List<Venta> items = entry.getValue();
            Venta primera = items.get(0);

            sb.append("FACTURA #: ").append(numFactura).append(" | Vendedor: ").append(primera.getVendedor()).append("\n");
            sb.append("Cliente  : ").append(primera.getNombreCliente()).append(" (").append(primera.getCedulaCliente()).append(")\n");
            sb.append("--------------------------------------------------------\n");
            
            double totalFactura = 0;
            for (Venta item : items) {
                sb.append(String.format("%-25s Cant: %-5d Subtotal: $%.2f\n", item.getProducto(), item.getCantidad(), item.getTotal()));
                totalFactura += item.getTotal();
            }
            sb.append("--------------------------------------------------------\n");
            sb.append("TOTAL FACTURA: $").append(String.format("%.2f", totalFactura)).append("\n\n");
            granTotalSistema += totalFactura;
        }

        sb.append("========================================================\n");
        sb.append(">>> TOTAL RECAUDADO EN EL SISTEMA: $").append(String.format("%.2f", granTotalSistema)).append(" <<<\n");
        
        txtResumenVentas.setText(sb.toString());
        txtResumenVentas.setCaretPosition(0); // Subir el scroll al inicio
    }

    // ==========================================
    // MÉTODO DE VALIDACIÓN (De tu código original)
    // ==========================================
    public static boolean validarContrasena(String contrasena) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&._-]).{8,}$";
        return Pattern.matches(regex, contrasena);
    }
}