package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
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
import javafx.stage.Modality;
import javafx.stage.Stage;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla el acceso a las pantallas de registro
 * de acuerdo con el rol del usuario autenticado.
 *
 * @author Alejandro González Lara
 */
public class FXMLMenuRegistrosControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLMenuRegistrosControlador.class.getName());

    private static final String RUTA_VISTAS = "/sgracme/gui/vista/";

    @FXML
    private Button btnRegistrarEstudiante;
    @FXML
    private Button btnRegistrarCurso;
    @FXML
    private Button btnRegistrarGuardia;
    @FXML
    private Button btnRegistrarAreaClinica;
    @FXML
    private Button btnRegistrarPersonal;
    @FXML
    private Button btnRegistrarTutor;
    @FXML
    private Button btnRegresar;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();

        boolean esCoordinador = usuario != null
                && usuario.isActivo()
                && Rol.NOMBRE_COORDINADOR.equals(usuario.getNombreRol());

        boolean esPersonalDeGestion = esPersonalDeGestion();

        mostrarBoton(btnRegistrarEstudiante, esPersonalDeGestion);
        mostrarBoton(btnRegistrarCurso, esPersonalDeGestion);
        mostrarBoton(btnRegistrarGuardia, esPersonalDeGestion);
        mostrarBoton(btnRegistrarAreaClinica, esPersonalDeGestion);

        mostrarBoton(btnRegistrarPersonal, esCoordinador);
        mostrarBoton(btnRegistrarTutor, esCoordinador);
    }

    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    private boolean esCoordinador() {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();

        return usuario != null
                && usuario.isActivo()
                && Rol.NOMBRE_COORDINADOR.equals(usuario.getNombreRol());
    }
    
    private boolean esPersonalDeGestion() {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();

        return usuario != null
                && usuario.isActivo()
                && (Rol.NOMBRE_COORDINADOR.equals(usuario.getNombreRol())
                || Rol.NOMBRE_PERSONAL_ADMINISTRATIVO.equals(
                        usuario.getNombreRol()));
    }

    @FXML
    private void registrarEstudiante(ActionEvent evento) {
        abrirVentana("FXMLRegistroEstudiante.fxml",
                "SGRACME - Registrar estudiante");
    }

    @FXML
    private void registrarCurso(ActionEvent evento) {
        abrirVentana("FXMLDatosCurso.fxml",
                "SGRACME - Registrar curso");
    }

    @FXML
    private void registrarGuardia(ActionEvent evento) {
        abrirVentana("FXMLDatosGuardia.fxml",
                "SGRACME - Registrar guardia");
    }

    @FXML
    private void registrarAreaClinica(ActionEvent evento) {
        abrirVentana("FXMLDatosAreaClinica.fxml",
                "SGRACME - Registrar área clínica");
    }

    private void abrirVentana(String archivoFXML, String titulo) {
        if (!esPersonalDeGestion()) {
            Utilidades.mostrarAlertaSimple("Acceso denegado",
                    "No tienes permiso para realizar esta operación.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            URL recurso = getClass().getResource(
                    RUTA_VISTAS + archivoFXML);

            if (recurso == null) {
                throw new IOException(
                        "No se encontró la pantalla " + archivoFXML);
            }

            Parent vista = FXMLLoader.load(recurso);

            Stage escenario = new Stage();
            escenario.initOwner(btnRegresar.getScene().getWindow());
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle(titulo);
            escenario.setScene(new Scene(vista));
            escenario.showAndWait();

        } catch (IOException | RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "No se pudo abrir la pantalla " + titulo,
                    excepcion);

            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo abrir la pantalla. "
                    + "Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void regresar(ActionEvent evento) {
        Stage escenario = (Stage) btnRegresar.getScene().getWindow();
        escenario.close();
    }

    @FXML
    private void registrarPersonal(ActionEvent event) {
        if (!esCoordinador()) {
            Utilidades.mostrarAlertaSimple("Acceso denegado",
                    "No tienes permiso para realizar esta operación.",
                    Alert.AlertType.WARNING);
            return;
        }

        abrirVentana("FXMLRegistroPersonal.fxml",
                "SGRACME - Registrar personal");
    }
}