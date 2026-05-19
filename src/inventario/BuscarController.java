package inventario;

import java.util.List;
import models.Producto;
import services.InventarioService;

import javax.swing.*;
import java.awt.*;

public class BuscarController extends InventarioBaseController {
    
    public BuscarController(InventarioService service) {
        super(service);
    }

    public void buscarProducto() {
        // 1. Pedir el término de búsqueda con una ventana emergente
        String busqueda = JOptionPane.showInputDialog(
                null, 
                "Buscar producto (nombre, código o desc):", 
                "Buscar Producto", 
                JOptionPane.QUESTION_MESSAGE
        );

        // 2. Si el usuario cierra la ventana, da en cancelar o lo deja vacío, salimos
        if (busqueda == null || busqueda.trim().isEmpty()) {
            return; 
        }

        // 3. Buscar en el servicio
        List<Producto> encontrados = service.buscarCoincidencias(busqueda.trim());

        // 4. Mostrar mensaje si no hay resultados
        if (encontrados.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, 
                    "❌ No se encontraron productos para: " + busqueda, 
                    "Sin resultados", 
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // 5. Preparar la lista de resultados para mostrar
        StringBuilder sb = new StringBuilder();
        sb.append("Resultados encontrados:\n\n");
        for (Producto p : encontrados) {
            // Utilizamos el toString() que ya tienes definido en tu modelo Producto
            sb.append(p.toString()).append("\n");
            sb.append("---------------------------------------------------\n");
        }

        // 6. Meter el texto en un área con scroll por si son muchos productos
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 300));

        // 7. Mostrar la ventana final con los resultados
        JOptionPane.showMessageDialog(
                null, 
                scrollPane, 
                "Resultados de Búsqueda", 
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Exponemos seleccionarProducto si es necesario externamente (a través de InventarioController)
    public Producto ejecutarSeleccion() {
        return seleccionarProducto();
    }
}