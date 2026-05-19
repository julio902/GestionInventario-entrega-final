package inventario;

import models.Producto;
import services.InventarioService;

import javax.swing.*;

public class EliminarController extends InventarioBaseController {
    
    public EliminarController(InventarioService service) {
        super(service);
    }

    public void eliminarProducto() {
        // 1. Seleccionar el producto usando el método de tu clase base
        Producto p = seleccionarProducto();
        
        // Si el usuario cancela la selección o no se encuentra, salimos
        if (p == null) {
            return; 
        }

        // 2. Pedir confirmación con una ventana emergente (Botones Sí / No)
        int confirmacion = JOptionPane.showConfirmDialog(
                null, 
                "¿Está seguro de que desea eliminar el producto:\n" + p.getNombre() + "?\n\n⚠️ Esta acción no se puede deshacer.", 
                "Confirmar Eliminación", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        // 3. Procesar la respuesta del usuario
        if (confirmacion == JOptionPane.YES_OPTION) {
            // Intentamos eliminar usando el servicio
            if (service.eliminarProducto(p.getCodigo())) {
                JOptionPane.showMessageDialog(
                        null, 
                        "✅ Producto eliminado correctamente.", 
                        "Eliminado", 
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        null, 
                        "❌ Error al intentar eliminar el producto.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } 
        // Si presiona "No" o cierra la ventana, simplemente no hacemos nada 
        // y la eliminación queda cancelada silenciosamente.
    }
}