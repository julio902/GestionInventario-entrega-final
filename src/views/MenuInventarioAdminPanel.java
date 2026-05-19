package views;

import controllers.InventarioController;

import javax.swing.*;
import java.awt.*;

public class MenuInventarioAdminPanel extends JPanel {

    private final InventarioController inventarioController;

    public MenuInventarioAdminPanel(InventarioController inventarioController) {
        this.inventarioController = inventarioController;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // Configuramos el panel principal con márgenes
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título del panel
        JLabel lblTitulo = new JLabel("Panel de Gestión de Inventario", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(41, 128, 185)); // Azul
        add(lblTitulo, BorderLayout.NORTH);

        // Cuadrícula para los botones (4 filas, 2 columnas, con espacios de 15px)
        JPanel panelBotones = new JPanel(new GridLayout(4, 2, 15, 15));

        // Creación de botones
        JButton btnAgregar = crearBoton("Agregar Producto");
        JButton btnListar = crearBoton("Listar Productos");
        JButton btnBuscar = crearBoton("Buscar Producto");
        JButton btnModificar = crearBoton("Modificar Producto");
        JButton btnEliminar = crearBoton("Eliminar Producto");
        JButton btnReponer = crearBoton("Reponer Stock");
        JButton btnValorTotal = crearBoton("Ver Valor Total del Inventario");

        // Agregar los botones a la cuadrícula
        panelBotones.add(btnAgregar);
        panelBotones.add(btnListar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnReponer);
        panelBotones.add(btnValorTotal);

        add(panelBotones, BorderLayout.CENTER);

        // ==========================================
        // EVENTOS DE LOS BOTONES
        // ==========================================
        btnAgregar.addActionListener(e -> inventarioController.agregarProducto());
        
        btnListar.addActionListener(e -> inventarioController.listarProductos());
        
        btnBuscar.addActionListener(e -> inventarioController.buscarProducto());
        
        btnModificar.addActionListener(e -> inventarioController.modificarProducto());
        
        btnEliminar.addActionListener(e -> inventarioController.eliminarProducto());
        
        btnReponer.addActionListener(e -> inventarioController.reponerProducto());
        
        btnValorTotal.addActionListener(e -> {
            double total = inventarioController.calcularValorTotalInventario();
            JOptionPane.showMessageDialog(this, 
                    " El valor total del inventario es:\n$" + String.format("%.2f", total), 
                    "Valor del Inventario", 
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    // Método auxiliar para mantener el mismo diseño en todos los botones
    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 14));
        boton.setBackground(new Color(236, 240, 241)); // Gris claro
        boton.setForeground(new Color(44, 62, 80)); // Texto oscuro
        boton.setFocusPainted(false);
        return boton;
    }
}