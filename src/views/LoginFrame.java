package views;

import controllers.InventarioController;
import controllers.UsuarioController;
import models.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final UsuarioController usuarioController;
    private final InventarioController inventarioController;

    // Componentes del formulario
    private JComboBox<String> cbRoles;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnSalir;

    public LoginFrame(UsuarioController usuarioController, InventarioController inventarioController) {
        this.usuarioController = usuarioController;
        this.inventarioController = inventarioController;

        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Sistema de Inventario - CONFECTEX");
        setSize(850, 500); // Tamaño similar a la proporción de tu imagen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en la pantalla
        setLayout(new GridLayout(1, 2)); // Divide la pantalla en 2 columnas exactas
        setResizable(false);
    }

    private void inicializarComponentes() {
        // ==========================================
        // PANEL IZQUIERDO (Diseño Azul - Bienvenida)
        // ==========================================
        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setBackground(new Color(59, 178, 246)); // Color celeste/azul
        panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));
        panelIzquierdo.setBorder(new EmptyBorder(50, 40, 50, 40));

        JLabel lblLogo = new JLabel("CONFECTEX");
        lblLogo.setFont(new Font("Arial", Font.BOLD, 18));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblBienvenido = new JLabel("Bienvenido a...");
        lblBienvenido.setFont(new Font("Arial", Font.BOLD, 40));
        lblBienvenido.setForeground(Color.WHITE);

        JLabel lblTexto = new JLabel("<html><br>Sistema de gestión de inventario<br>Cartagena, Bolívar.<br><br>Ingresa tus credenciales para acceder a tu área de trabajo.</html>");
        lblTexto.setFont(new Font("Arial", Font.PLAIN, 14));
        lblTexto.setForeground(Color.WHITE);

        panelIzquierdo.add(lblLogo);
        panelIzquierdo.add(Box.createRigidArea(new Dimension(0, 80))); // Espaciador
        panelIzquierdo.add(lblBienvenido);
        panelIzquierdo.add(lblTexto);

        // ==========================================
        // PANEL DERECHO (Diseño Blanco - Formulario)
        // ==========================================
        JPanel panelDerecho = new JPanel();
        panelDerecho.setBackground(Color.WHITE);
        panelDerecho.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título del formulario
        JLabel lblTituloLogin = new JLabel("Iniciar Sesión");
        lblTituloLogin.setFont(new Font("Arial", Font.BOLD, 30));
        lblTituloLogin.setForeground(new Color(41, 128, 185));
        
        JLabel lblSubtitulo = new JLabel("¡Bienvenido! Inicia sesión para continuar.");
        lblSubtitulo.setForeground(Color.GRAY);

        // Campos del formulario
        cbRoles = new JComboBox<>(new String[]{"Administrador", "Vendedor", "Almacenista"});
        cbRoles.setBackground(Color.WHITE);

        txtUsuario = new JTextField(20);
        txtPassword = new JPasswordField(20);

        // Botones
        btnLogin = new JButton("INGRESAR");
        btnLogin.setBackground(new Color(59, 178, 246));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(0, 40));

        btnSalir = new JButton("CERRAR SISTEMA");
        btnSalir.setBackground(new Color(231, 76, 60)); // Color rojo
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setFocusPainted(false);
        btnSalir.setFont(new Font("Arial", Font.BOLD, 12));
        btnSalir.setPreferredSize(new Dimension(0, 35));

        // Eventos de los botones
        btnLogin.addActionListener(e -> iniciarSesion());
        btnSalir.addActionListener(e -> System.exit(0));

        // Añadir elementos al GridBagLayout del panel derecho
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panelDerecho.add(lblTituloLogin, gbc);
        
        gbc.gridy = 1; 
        panelDerecho.add(lblSubtitulo, gbc);

        gbc.gridy = 2; gbc.gridwidth = 1;
        panelDerecho.add(new JLabel("Perfil:"), gbc);
        gbc.gridx = 1;
        panelDerecho.add(cbRoles, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panelDerecho.add(new JLabel("Usuario (Correo):"), gbc);
        gbc.gridx = 1;
        panelDerecho.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panelDerecho.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        panelDerecho.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 10, 5, 10);
        panelDerecho.add(btnLogin, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(5, 10, 10, 10);
        panelDerecho.add(btnSalir, gbc);

        // ==========================================
        // AÑADIR PANELES A LA VENTANA PRINCIPAL
        // ==========================================
        add(panelIzquierdo);
        add(panelDerecho);
    }

    private void iniciarSesion() {
        String rolSeleccionado = cbRoles.getSelectedItem().toString().toLowerCase();
        String user = txtUsuario.getText();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, llene todos los campos.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario u = usuarioController.validarCredenciales(user, pass, rolSeleccionado);

        if (u != null) {
            JOptionPane.showMessageDialog(this, "¡Bienvenido " + u.getUser() + "!", "Login Exitoso", JOptionPane.INFORMATION_MESSAGE);
            
            // Cerrar la ventana de login
            this.dispose();

            // Abrir el menú correspondiente (AQUÍ DEBES LLAMAR A TUS MENÚS)
            // Nota: Si tus menús (MenuAdministrador, etc) siguen estando en consola, 
            // la ejecución pasará a la consola del IDE. Lo ideal será migrarlos a Swing también.
            switch (rolSeleccionado) {
                case "administrador" -> {
                    MenuAdministradorFrame adminFrame = new MenuAdministradorFrame(inventarioController);
                    adminFrame.setVisible(true);
                }
                case "vendedor" -> {
                    // 🔥 ACTUALIZADO: Pasamos el controlador, la ventana actual (this), y el usuario logueado (u)
                    MenuVendedorFrame vendedorFrame = new MenuVendedorFrame(inventarioController, this, u);
                    vendedorFrame.setVisible(true);
                }
                case "almacenista" -> {
                    MenuAlmacenistaFrame almacenistaFrame = new MenuAlmacenistaFrame(inventarioController, this);
                    almacenistaFrame.setVisible(true);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas o el rol no coincide.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText(""); // Limpiar solo la contraseña por comodidad
        }
    }
}