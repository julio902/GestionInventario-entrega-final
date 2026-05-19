package inventario;

import models.Producto;
import services.InventarioService;

import javax.swing.*;

public class StockController extends InventarioBaseController {
    
    public StockController(InventarioService service) {
        super(service);
    }

    public void venderProducto() {
        // 1. Seleccionar el producto de manera gráfica
        Producto p = seleccionarProducto();
        if (p == null) return;

        // 2. Pedir la cantidad a vender con una ventana emergente
        String respuesta = JOptionPane.showInputDialog(
                null,
                "Producto: " + p.getNombre() + "\nStock actual: " + p.getCantidad() + "\n\nIngrese la cantidad a vender:",
                "Vender Producto",
                JOptionPane.QUESTION_MESSAGE
        );

        // Si el usuario cancela o deja vacío, salimos
        if (respuesta == null || respuesta.trim().isEmpty()) return;

        try {
            int cantidad = Integer.parseInt(respuesta.trim());

            // Validación básica para evitar números negativos
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(null, "❌ La cantidad debe ser mayor a cero.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Ejecutar la operación a través del servicio
            if (service.venderProducto(p.getCodigo(), cantidad)) {
                JOptionPane.showMessageDialog(
                        null, 
                        "✅ Venta realizada con éxito.", 
                        "Éxito", 
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        null, 
                        "❌ Error en la venta.\nVerifique que haya stock suficiente para cumplir con la cantidad.", 
                        "Error de Venta", 
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ Error: Debe ingresar un número entero válido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean venderProducto(String codigo, int cantidad) {
        return service.venderProducto(codigo, cantidad);
    }

    public void reponerProducto() {
        // 1. Seleccionar el producto de manera gráfica
        Producto p = seleccionarProducto();
        if (p == null) return;

        // 2. Pedir la cantidad a reponer con una ventana emergente
        String respuesta = JOptionPane.showInputDialog(
                null,
                "Producto: " + p.getNombre() + "\nStock actual: " + p.getCantidad() + "\n\nIngrese la cantidad a reponer:",
                "Reponer Stock",
                JOptionPane.QUESTION_MESSAGE
        );

        // Si el usuario cancela o deja vacío, salimos
        if (respuesta == null || respuesta.trim().isEmpty()) return;

        try {
            int cantidad = Integer.parseInt(respuesta.trim());

            // Validación básica para evitar números negativos
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(null, "❌ La cantidad a reponer debe ser mayor a cero.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Ejecutar la operación a través del servicio
            if (service.reponerProducto(p.getCodigo(), cantidad)) {
                JOptionPane.showMessageDialog(
                        null, 
                        "✅ Stock actualizado correctamente.", 
                        "Éxito", 
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        null, 
                        "❌ Error al intentar actualizar el stock.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ Error: Debe ingresar un número entero válido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}