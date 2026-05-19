package inventario;

import models.Producto;
import services.InventarioService;

import javax.swing.*;

public class ModificarController extends InventarioBaseController {
    
    public ModificarController(InventarioService service) {
        super(service);
    }

    public void modificarProducto() {
        // 1. Seleccionar el producto (esto llamará a la ventana de búsqueda que ya arreglamos)
        Producto p = seleccionarProducto();
        
        // Si el usuario cancela o no encuentra nada, salimos
        if (p == null) {
            return; 
        }

        // 2. Crear los campos de texto y PRE-LLENARLOS con los datos actuales
        // Usamos String.valueOf() para convertir los números a texto
        JTextField txtNombre = new JTextField(p.getNombre());
        JTextField txtDesc = new JTextField(p.getDescripcion());
        JTextField txtCantidad = new JTextField(String.valueOf(p.getCantidad()));
        JTextField txtValorCompra = new JTextField(String.valueOf(p.getValorCompra()));
        JTextField txtValorVenta = new JTextField(String.valueOf(p.getValorVenta()));

        // 3. Agrupar todo en un arreglo para que JOptionPane lo dibuje
        Object[] formulario = {
            "Modificando producto: " + p.getCodigo(),
            "---------------------------------------------------",
            "Nombre:", txtNombre,
            "Descripción:", txtDesc,
            "Cantidad:", txtCantidad,
            "Valor de compra ($):", txtValorCompra,
            "Valor de venta ($):", txtValorVenta
        };

        // 4. Mostrar la ventana emergente
        int opcion = JOptionPane.showConfirmDialog(
                null, 
                formulario, 
                "=== MODIFICAR PRODUCTO ===", 
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        // 5. Si el usuario presiona "OK" (Aceptar)
        if (opcion == JOptionPane.OK_OPTION) {
            try {
                // Obtenemos los textos de los campos
                String nombre = txtNombre.getText().trim();
                String desc = txtDesc.getText().trim();

                // Validamos que no hayan borrado todo y dejado campos vacíos
                if (nombre.isEmpty() || desc.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "❌ El nombre y la descripción no pueden estar vacíos.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Convertimos los números (si escribieron letras, salta al catch)
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                double valorCompra = Double.parseDouble(txtValorCompra.getText().trim());
                double valorVenta = Double.parseDouble(txtValorVenta.getText().trim());

                // 6. Enviamos los datos al servicio para modificarlos
                boolean ok = service.modificarProducto(p.getCodigo(), nombre, desc, cantidad, valorCompra, valorVenta);

                if (ok) {
                    JOptionPane.showMessageDialog(
                            null, 
                            "✅ Producto modificado correctamente.", 
                            "Éxito", 
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                            null, 
                            "❌ Error al intentar modificar el producto.", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE
                    );
                }

            } catch (NumberFormatException ex) {
                // Atrapamos el error si intentan meter letras en campos numéricos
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