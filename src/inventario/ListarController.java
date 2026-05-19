package inventario;

import java.util.List;
import models.Producto;
import services.InventarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ListarController extends InventarioBaseController {
    
    public ListarController(InventarioService service) {
        super(service);
    }

    public void listarProductos() {
        List<Producto> lista = service.listarProductos();

        // 1. Comprobar si hay productos
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, 
                    "No hay productos registrados en el inventario.", 
                    "Inventario Vacío", 
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        // 2. Definir las columnas de nuestra tabla
        String[] columnas = {"Código", "Nombre", "Descripción", "Cantidad", "Valor Compra", "Valor Venta"};
        
        // 3. Crear el modelo de la tabla (para que no sea editable directamente por el usuario)
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Evita que modifiquen los datos dando doble clic
            }
        };

        // 4. Llenar la tabla con los productos
        for (Producto p : lista) {
            Object[] fila = {
                p.getCodigo(),
                p.getNombre(),
                p.getDescripcion(),
                p.getCantidad(),
                "$" + p.getValorCompra(),
                "$" + p.getValorVenta()
            };
            modelo.addRow(fila);
        }

        // 5. Crear la tabla visual y agregarla a un ScrollPane
        JTable tabla = new JTable(modelo);
        tabla.getTableHeader().setReorderingAllowed(false); // Evita que muevan las columnas
        
        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setPreferredSize(new Dimension(700, 300)); // Tamaño de la tabla

        // 6. Preparar un mensaje con el valor total para ponerlo encima de la tabla
        double valorTotal = service.calcularValorTotalInventario();
        JLabel lblTotal = new JLabel("💰 Valor total del inventario: $" + String.format("%.2f", valorTotal));
        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0)); // Margen inferior

        // 7. Agrupar el texto y la tabla en un panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.add(lblTotal, BorderLayout.NORTH);
        panelPrincipal.add(scrollPane, BorderLayout.CENTER);

        // 8. Mostrar la ventana emergente con la tabla
        JOptionPane.showMessageDialog(
                null, 
                panelPrincipal, 
                "Lista de Productos", 
                JOptionPane.PLAIN_MESSAGE
        );
    }

    // Mantenemos estos métodos intactos por si otras clases los necesitan
    public double calcularValorTotalInventario() {
        return service.calcularValorTotalInventario();
    }

    public List<Producto> obtenerProductos() {
        return service.listarProductos();
    }
}