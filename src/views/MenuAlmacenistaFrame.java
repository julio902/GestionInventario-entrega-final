package views;

import controllers.InventarioController;

import javax.swing.*;
import java.awt.*;

public class MenuAlmacenistaFrame extends JFrame {

    private final InventarioController inventarioController;
    private final JFrame loginFrame; // 🔥 Guardamos la ventana de login para regresar a ella

    // 🔥 ACTUALIZADO: Ahora recibe también el loginFrame
    public MenuAlmacenistaFrame(InventarioController inventarioController, JFrame loginFrame) {
        this.inventarioController = inventarioController;
        this.loginFrame = loginFrame;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // 1. Configuración básica de la ventana
        setTitle("Panel de Almacenista");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar la ventana en la pantalla
        setLayout(new BorderLayout());

        // 2. Panel principal con márgenes
        JPanel panelCentral = new JPanel(new BorderLayout(20, 20));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // 3. Título
        JLabel lblTitulo = new JLabel(" MENÚ ALMACENISTA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(41, 128, 185)); // Azul
        panelCentral.add(lblTitulo, BorderLayout.NORTH);

        // 4. Cuadrícula para los botones (4 filas, 1 columna, con espacios)
        JPanel panelBotones = new JPanel(new GridLayout(4, 1, 15, 15));

        JButton btnVerProductos = crearBoton("Ver Productos");
        JButton btnBuscarProducto = crearBoton("Buscar Producto");
        JButton btnReponerStock = crearBoton("Reponer Stock ");
        JButton btnSalir = crearBotonSalir("Cerrar Sesión");

        panelBotones.add(btnVerProductos);
        panelBotones.add(btnBuscarProducto);
        panelBotones.add(btnReponerStock);
        panelBotones.add(btnSalir);

        panelCentral.add(panelBotones, BorderLayout.CENTER);
        add(panelCentral);

        // ==========================================
        // EVENTOS DE LOS BOTONES
        // ==========================================
        
        btnVerProductos.addActionListener(e -> inventarioController.listarProductos());
        
        btnBuscarProducto.addActionListener(e -> inventarioController.buscarProducto());
        
        btnReponerStock.addActionListener(e -> inventarioController.reponerProducto());

        // 🔥 Botón salir: Cierra esta ventana y REGRESA al Login
        btnSalir.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(
                    this, 
                    "¿Estás seguro de que deseas cerrar sesión?", 
                    "Cerrar Sesión", 
                    JOptionPane.YES_NO_OPTION
            );
            if (confirmacion == JOptionPane.YES_OPTION) {
                this.dispose(); // Cierra el menú del almacenista
                if (loginFrame != null) {
                    loginFrame.setVisible(true); // 🔥 Vuelve a mostrar la ventana de login oculta
                }
            }
        });
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 14));
        boton.setBackground(new Color(236, 240, 241));
        boton.setForeground(new Color(44, 62, 80));
        boton.setFocusPainted(false);
        return boton;
    }

    private JButton crearBotonSalir(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 14));
        boton.setBackground(new Color(231, 76, 60)); // Rojo
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        return boton;
    }
}