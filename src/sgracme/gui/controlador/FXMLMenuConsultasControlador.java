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
 * Controla el acceso a las pantallas de consulta
 * del Coordinador y Personal administrativo.
 *
 * @author Alejandro González Lara
 */
public class FXMLMenuConsultasControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLMenuConsultasControlador.class.getName());

    private static final String RUTA_VISTAS = "/sgracme/gui/vista/";

    @FXML
    private Button btnConsultarEstudiantes;
    @FXML
    private Button btnConsultarCursos;
    @FXML
    private Button btnConsultarPersonal;
    @FXML
    private Button btnConsultarGuardias;
    @FXML
    private Button btnConsultarAreasClinicas;
    @FXML
    private Button btnRegresar;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        boolean esPersonalDeGestion = esPersonalDeGestion();

        mostrarBoton(btnConsultarEstudiantes, esPersonalDeGestion);
        mostrarBoton(btnConsultarCursos, esPersonalDeGestion);
        mostrarBoton(btnConsultarPersonal, esPersonalDeGestion);
        mostrarBoton(btnConsultarGuardias, esPersonalDeGestion);
        mostrarBoton(btnConsultarAreasClinicas, esPersonalDeGestion);
    }

    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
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
    private void consultarEstudiantes(ActionEvent evento) {
        abrirVentana("FXMLConsultaEstudiante.fxml",
                "SGRACME - Consultar estudiantes");
    }

    @FXML
    private void consultarPersonal(ActionEvent evento) {
        abrirVentana("FXMLConsultaPersonal.fxml",
                "SGRACME - Consultar personal");
    }

    @FXML
    private void consultarAreasClinicas(ActionEvent evento) {
        abrirVentana("FXMLConsultaAreaClinica.fxml",
                "SGRACME - Consultar áreas clínicas");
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
    private void consultarCursos(ActionEvent event) {
        abrirVentana("FXMLCursos.fxml",
                "SGRACME - Consultar cursos");
    }
}