package inventario;

import models.Producto;
import services.InventarioService;

import javax.swing.*;

public class AgregarController extends InventarioBaseController {
    
    public AgregarController(InventarioService service) {
        super(service);
    }

    public void agregarProducto() {
        // 1. Creamos los campos de texto para el formulario
        JTextField txtNombre = new JTextField();
        JTextField txtDescripcion = new JTextField();
        JTextField txtCantidad = new JTextField();
        JTextField txtValorCompra = new JTextField();
        JTextField txtValorVenta = new JTextField();

        // 2. Agrupamos todo en un arreglo para que JOptionPane lo dibuje
        Object[] formulario = {
            "Nombre:", txtNombre,
            "Descripción:", txtDescripcion,
            "Cantidad:", txtCantidad,
            "Valor de compra ($):", txtValorCompra,
            "Valor de venta ($):", txtValorVenta
        };

        // 3. Mostramos la ventana emergente
        int opcion = JOptionPane.showConfirmDialog(
                null, 
                formulario, 
                "=== AGREGAR PRODUCTO ===", 
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        // 4. Si el usuario presiona "OK" (Aceptar)
        if (opcion == JOptionPane.OK_OPTION) {
            try {
                // Obtenemos y limpiamos los textos
                String nombre = txtNombre.getText().trim();
                String descripcion = txtDescripcion.getText().trim();

                // Validaciones de campos de texto
                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "❌ El nombre no puede estar vacío.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (descripcion.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "❌ La descripción no puede estar vacía.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Convertimos los textos numéricos a su tipo correspondiente
                // (Si el usuario escribe letras aquí, saltará al catch)
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                double valorCompra = Double.parseDouble(txtValorCompra.getText().trim());
                double valorVenta = Double.parseDouble(txtValorVenta.getText().trim());

                // Generamos el código y creamos el producto
                String codigo = service.generarCodigo();
                Producto producto = new Producto(codigo, nombre, descripcion, cantidad, valorCompra, valorVenta);

                // Guardamos usando el servicio
                if (service.agregarProducto(producto)) {
                    JOptionPane.showMessageDialog(
                            null, 
                            "✅ Producto agregado correctamente.\nCódigo asignado: " + codigo, 
                            "Éxito", 
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(null, "❌ Error al agregar producto.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException e) {
                // Atrapamos el error si intentan meter texto en un campo de número
                JOptionPane.showMessageDialog(
                        null, 
                        "❌ Error: La cantidad y los valores deben ser números válidos.", 
                        "Error de formato", 
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}