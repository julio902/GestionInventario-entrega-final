package inventario;

import java.util.List;
import models.Producto;
import services.InventarioService;

import javax.swing.*;

public abstract class InventarioBaseController {
    protected final InventarioService service;

    public InventarioBaseController(InventarioService service) {
        this.service = service;
    }

    protected Producto seleccionarProducto() {
        // 1. Pedir el texto de búsqueda con una ventana emergente
        String busqueda = JOptionPane.showInputDialog(
                null, 
                "Ingrese el nombre, código o descripción del producto:", 
                "Seleccionar Producto", 
                JOptionPane.QUESTION_MESSAGE
        );

        // Si el usuario da a Cancelar o lo deja en blanco, abortamos
        if (busqueda == null || busqueda.trim().isEmpty()) {
            return null;
        }

        // 2. Buscar resultados usando el servicio
        List<Producto> resultados = service.buscarCoincidencias(busqueda.trim());

        // 3. Caso A: No hay coincidencias
        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, 
                    "❌ No se encontraron productos para: " + busqueda, 
                    "Sin resultados", 
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        // 4. Caso B: Solo hay una coincidencia exacta (la retornamos directamente sin molestar al usuario)
        if (resultados.size() == 1) {
            return resultados.get(0);
        }

        // 5. Caso C: Hay múltiples coincidencias (Mostramos un menú desplegable)
        // Convertimos la lista a un arreglo porque JOptionPane lo requiere así
        Object[] opciones = resultados.toArray();

        Producto seleccionado = (Producto) JOptionPane.showInputDialog(
                null,
                "Se encontraron múltiples coincidencias.\nSeleccione el producto correcto en la lista:",
                "Múltiples Resultados",
                JOptionPane.QUESTION_MESSAGE,
                null,         // Sin icono personalizado
                opciones,     // Arreglo de opciones (usa el toString() de tu modelo Producto)
                opciones[0]   // Opción seleccionada por defecto
        );

        // Si el usuario selecciona uno en el desplegable y da Aceptar, retorna el producto.
        // Si da a Cancelar en el desplegable, retorna null.
        return seleccionado;
    }
}