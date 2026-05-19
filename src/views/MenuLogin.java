package views;

import controllers.InventarioController;
import controllers.UsuarioController;
import services.InventarioService;

import javax.swing.SwingUtilities;

public class MenuLogin {

    private final UsuarioController usuarioController = new UsuarioController();
    private final InventarioService inventarioService = new InventarioService();
    private final InventarioController inventarioController = new InventarioController(inventarioService);

    public void mostrarLogin() {
        // En Java Swing es buena práctica ejecutar la interfaz en este hilo (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            LoginFrame ventanaLogin = new LoginFrame(usuarioController, inventarioController);
            ventanaLogin.setVisible(true);
        });
    }
}