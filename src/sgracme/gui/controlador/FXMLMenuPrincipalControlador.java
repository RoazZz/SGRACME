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
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla el menú principal: saluda al usuario que inició sesión, muestra su rol
 * y le permite cerrar la sesión.
 *
 * @author Ignacio Calixto León
 */
public class FXMLMenuPrincipalControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLMenuPrincipalControlador.class.getName());

    private static final String FORMATO_BIENVENIDA = "Bienvenido, %s";
    private static final String FORMATO_ROL = "Rol: %s";

    @FXML
    private Label lblBienvenida;
    @FXML
    private Label lblRol;
    @FXML
    private Button btnRegistrarEstudiante;
    @FXML
    private Button btnEditarEstudiante;
    @FXML
    private Button btnConsultarAreasClinicas;
    @FXML
    private Button btnRegistrarAsistencia;
    @FXML
    private Button btnConsultarHorario;
    @FXML
    private Button btnCerrarSesion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        btnRegistrarEstudiante.setVisible(false);
        btnEditarEstudiante.setVisible(false);
        btnConsultarAreasClinicas.setVisible(false);
        btnRegistrarAsistencia.setVisible(false);
        btnConsultarHorario.setVisible(false);
        if (!Sesion.hayUsuarioAutenticado()) {
            return;
        }

        SesionUsuario usuario = Sesion.getUsuarioAutenticado();
        lblBienvenida.setText(String.format(FORMATO_BIENVENIDA, usuario.getNombreCompleto()));
        lblRol.setText(String.format(FORMATO_ROL, usuario.getNombreRol()));
        boolean esPersonalDeGestion = esCoordinadorOAdministrativo(usuario.getNombreRol());
        btnRegistrarEstudiante.setVisible(esPersonalDeGestion);
        btnEditarEstudiante.setVisible(esPersonalDeGestion);
        btnConsultarAreasClinicas.setVisible(esPersonalDeGestion);
        boolean esEstudiante = Rol.NOMBRE_ESTUDIANTE.equals(usuario.getNombreRol());
        btnRegistrarAsistencia.setVisible(esEstudiante);
        btnConsultarHorario.setVisible(esEstudiante);
    }

    @FXML
    private void registrarEstudiante(ActionEvent evento) {
        abrirVentana("/sgracme/gui/vista/FXMLRegistroEstudiante.fxml",
                "SGRACME - Registro de estudiante");
    }

    @FXML
    private void editarEstudiante(ActionEvent evento) {
        abrirVentana("/sgracme/gui/vista/FXMLBusquedaEstudiante.fxml",
                "SGRACME - Buscar estudiante");
    }

    @FXML
    private void consultarAreasClinicas(ActionEvent evento) {
        abrirVentana("/sgracme/gui/vista/FXMLConsultaAreaClinica.fxml",
                "SGRACME - Áreas clínicas");
    }

    @FXML
    private void registrarAsistencia(ActionEvent evento) {
        abrirVentana("/sgracme/gui/vista/FXMLRegistroAsistencia.fxml",
                "SGRACME - Registro de asistencia");
    }

    @FXML
    private void consultarHorario(ActionEvent evento) {
        abrirVentana("/sgracme/gui/vista/FXMLHorarioGeneral.fxml",
                "SGRACME - Horario general");
    }

    private void abrirVentana(String rutaDeLaVista, String titulo) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(rutaDeLaVista));
            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle(titulo);
            escenario.showAndWait();
        } catch (IOException excepcionEntradaSalida) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo abrir la pantalla " + titulo,
                    excepcionEntradaSalida);
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo abrir la pantalla. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }

    private boolean esCoordinadorOAdministrativo(String nombreRol) {
        return Rol.NOMBRE_COORDINADOR.equals(nombreRol)
                || Rol.NOMBRE_PERSONAL_ADMINISTRATIVO.equals(nombreRol);
    }

    @FXML
    private void cerrarSesion(ActionEvent evento) {
        Sesion.cerrarSesion();
        try {
            Parent vista = FXMLLoader.load(
                    getClass().getResource("/sgracme/gui/vista/FXMLInicioSesion.fxml"));
            Stage escenario = (Stage) btnCerrarSesion.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("SGRACME - Inicio de sesión");
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar el inicio de sesión.", excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo abrir la pantalla de inicio de sesión. Por favor, inténtelo "
                    + "más tarde.", Alert.AlertType.ERROR);
        }
    }
}