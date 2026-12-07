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
 * Controla el menú principal, mostrando las opciones disponibles
 * según el rol del usuario autenticado y permitiendo cerrar sesión.
 *
 * @author Ignacio Calixto León
 * @author Alejandro González Lara
 */
public class FXMLMenuPrincipalControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLMenuPrincipalControlador.class.getName());

    private static final String RUTA_VISTAS = "/sgracme/gui/vista/";
    private static final String FORMATO_BIENVENIDA = "Bienvenido, %s";
    private static final String FORMATO_ROL = "Rol: %s";

    @FXML
    private Label lblBienvenida;
    @FXML
    private Label lblRol;
    @FXML
    private Button btnMenuRegistros;
    @FXML
    private Button btnMenuConsultas;
    @FXML
    private Button btnMenuConstancias;
    @FXML
    private Button btnAsignarCalificaciones;
    @FXML
    private Button btnRegistrarAsistencia;
    @FXML
    private Button btnConsultarHorario;
    @FXML
    private Button btnCerrarSesion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();

        boolean esPersonalDeGestion = esPersonalDeGestion();
        boolean esEstudiante = esEstudiante();

        mostrarBoton(btnMenuRegistros, esPersonalDeGestion);
        mostrarBoton(btnMenuConsultas, esPersonalDeGestion);
        mostrarBoton(btnMenuConstancias, esPersonalDeGestion);
        mostrarBoton(btnAsignarCalificaciones, esPersonalDeGestion);

        mostrarBoton(btnRegistrarAsistencia, esEstudiante);
        mostrarBoton(btnConsultarHorario, esEstudiante);

        if (usuario != null) {
            lblBienvenida.setText(String.format(
                    FORMATO_BIENVENIDA, usuario.getNombreCompleto()));

            lblRol.setText(String.format(
                    FORMATO_ROL, usuario.getNombreRol()));
        }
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

    private boolean esEstudiante() {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();

        return usuario != null
                && usuario.isActivo()
                && Rol.NOMBRE_ESTUDIANTE.equals(usuario.getNombreRol());
    }

    @FXML
    private void abrirMenuRegistros(ActionEvent evento) {
        abrirVentana("FXMLMenuRegistros.fxml",
                "SGRACME - Menú de registros", false);
    }

    @FXML
    private void abrirMenuConsultas(ActionEvent evento) {
        abrirVentana("FXMLMenuConsultas.fxml",
                "SGRACME - Menú de consultas", false);
    }

    @FXML
    private void abrirMenuConstancias(ActionEvent evento) {
        abrirVentana("FXMLMenuConstancias.fxml",
                "SGRACME - Menú de constancias", false);
    }

    @FXML
    private void registrarAsistencia(ActionEvent evento) {
        abrirVentana("FXMLRegistroAsistencia.fxml",
                "SGRACME - Registro de asistencia", true);
    }

    @FXML
    private void consultarHorario(ActionEvent evento) {
        abrirVentana("FXMLHorarioGeneral.fxml",
                "SGRACME - Horario general", true);
    }

    private void abrirVentana(String archivoFXML, String titulo,
            boolean opcionDeEstudiante) {

        boolean tienePermiso = opcionDeEstudiante
                ? esEstudiante() : esPersonalDeGestion();

        if (!tienePermiso) {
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
            escenario.initOwner(btnCerrarSesion.getScene().getWindow());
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
    private void cerrarSesion(ActionEvent evento) {
        Sesion.cerrarSesion();

        try {
            Parent vista = FXMLLoader.load(
                    getClass().getResource(
                            RUTA_VISTAS + "FXMLInicioSesion.fxml"));

            Stage escenario = (Stage) btnCerrarSesion
                    .getScene().getWindow();

            escenario.setScene(new Scene(vista));
            escenario.setTitle("SGRACME - Inicio de sesión");

        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "No se pudo cargar el inicio de sesión.",
                    excepcion);

            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo abrir la pantalla de inicio de sesión. "
                    + "Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }
}