package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sgracme.dominio.AutenticacionDM;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla de inicio de sesión: recoge las credenciales, muestra los
 * mensajes de error correspondientes y lleva al usuario al menú principal.
 *
 * @author Ignacio Calixto León
 */
public class FXMLInicioSesionControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLInicioSesionControlador.class.getName());

    private static final String VISTA_MENU_PRINCIPAL = "/sgracme/gui/vista/FXMLMenuPrincipal.fxml";
    private static final String TITULO_MENU_PRINCIPAL = "SGRACME - Menú principal";
    private static final String TITULO_ACCESO_DENEGADO = "Acceso denegado";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_ERROR_BASE_DATOS =
            "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir el menú principal. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_CREDENCIALES_INVALIDAS =
            "Usuario o contraseña incorrectos. Te quedan %d intentos.";

    @FXML
    private TextField tfNombreUsuario;
    @FXML
    private PasswordField pfContrasenia;
    @FXML
    private Label lblErrorNombreUsuario;
    @FXML
    private Label lblErrorContrasenia;
    @FXML
    private Button btnIniciarSesion;

    private final AutenticacionDM autenticacionDM = new AutenticacionDM();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        ocultarMensajesDeError();
    }

    @FXML
    private void iniciarSesion(ActionEvent evento) {
        ocultarMensajesDeError();
        String nombreUsuario = tfNombreUsuario.getText().trim();
        String contrasenia = pfContrasenia.getText();

        try {
            Optional<SesionUsuario> sesion =
                    autenticacionDM.iniciarSesion(nombreUsuario, contrasenia);
            if (sesion.isPresent()) {
                Sesion.iniciarSesion(sesion.get());
                irAlMenuPrincipal();
                return;
            }
            mostrarCredencialesInvalidas();
        } catch (IllegalArgumentException excepcion) {
            mostrarCamposVacios(nombreUsuario, contrasenia);
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ACCESO_DENEGADO, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló la consulta de autenticación.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                    Alert.AlertType.ERROR);
        }
    }

    private void irAlMenuPrincipal() {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_MENU_PRINCIPAL));
            Stage escenario = (Stage) btnIniciarSesion.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_MENU_PRINCIPAL);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar el menú principal.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    private void mostrarCamposVacios(String nombreUsuario, String contrasenia) {
        lblErrorNombreUsuario.setVisible(nombreUsuario.isEmpty());
        lblErrorContrasenia.setVisible(contrasenia.isEmpty());
    }

    private void mostrarCredencialesInvalidas() {
        pfContrasenia.clear();
        String mensaje = String.format(MENSAJE_CREDENCIALES_INVALIDAS,
                autenticacionDM.getIntentosRestantes());
        Utilidades.mostrarAlertaSimple(TITULO_ACCESO_DENEGADO, mensaje,
                Alert.AlertType.WARNING);
    }

    private void ocultarMensajesDeError() {
        lblErrorNombreUsuario.setVisible(false);
        lblErrorContrasenia.setVisible(false);
    }
}
