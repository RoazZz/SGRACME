package sgracme;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal del sistema. Arranca la aplicación mostrando la pantalla
 * de inicio de sesión.
 *
 * @author Ignacio Calixto León
 */
public class SGRACME extends Application {

    private static final Logger REGISTRADOR = Logger.getLogger(SGRACME.class.getName());

    private static final String VISTA_INICIO_SESION = "/sgracme/gui/vista/FXMLInicioSesion.fxml";
    private static final String TITULO_INICIO_SESION = "SGRACME - Inicio de sesión";

    @Override
    public void start(Stage escenarioPrincipal) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_INICIO_SESION));
            escenarioPrincipal.setScene(new Scene(vista));
            escenarioPrincipal.setTitle(TITULO_INICIO_SESION);
            escenarioPrincipal.setResizable(false);
            escenarioPrincipal.show();
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar el inicio de sesión.", excepcion);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
