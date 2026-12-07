package sgracme.gui.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;
import sgracme.dominio.AsistenciaDM;
import sgracme.dominio.ResidenciaDM;
import sgracme.dominio.pojo.Asistencia;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.utilidad.FechaHoraSistema;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla con la que el estudiante registra su entrada y su salida,
 * validando que la hora actual caiga dentro del horario de su residencia.
 *
 * @author Ignacio Calixto León
 */
public class FXMLRegistroAsistenciaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLRegistroAsistenciaControlador.class.getName());

    private static final String TITULO_ASISTENCIA = "Registro de asistencia";

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int SEGUNDOS_ENTRE_ACTUALIZACIONES = 1;

    @FXML
    private Label lblNombreEstudiante;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHora;
    @FXML
    private Label lblResidencia;
    @FXML
    private Button btnRegistrar;

    private final AsistenciaDM asistenciaDM = new AsistenciaDM();
    private final ResidenciaDM residenciaDM = new ResidenciaDM();

    private int idEstudiante;
    private String estadoPorRegistrar;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();
        if (usuario == null || usuario.getIdEstudiante() == null) {
            REGISTRADOR.log(Level.SEVERE,
                    "Se abrió el registro de asistencia sin un estudiante en la sesión.");
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo cargar su registro. Por favor, inicie sesión nuevamente.",
                    Alert.AlertType.ERROR);
            btnRegistrar.setDisable(true);
            return;
        }

        idEstudiante = usuario.getIdEstudiante();
        lblNombreEstudiante.setText(usuario.getNombreCompleto());
        lblFecha.setText(FechaHoraSistema.hoy().format(FORMATO_FECHA));
        lblHora.setText(FechaHoraSistema.horaActual().format(FORMATO_HORA));
        iniciarReloj();
        if (!mostrarResidenciaDeHoy()) {
            return;
        }
        actualizarBotonDeRegistro();
    }

    @FXML
    private void registrar(ActionEvent evento) {
        LocalTime horaActual = FechaHoraSistema.horaActual();
        try {
            asistenciaDM.validarRegistroNormal(idEstudiante, horaActual, estadoPorRegistrar);
            asistenciaDM.registrarAsistenciaNormal(idEstudiante, horaActual, estadoPorRegistrar);

            String mensaje = Asistencia.ESTADO_ENTRADA.equals(estadoPorRegistrar)
                    ? "Se ha registrado su entrada. No olvide registrar su salida"
                    : "Se ha registrado su salida";
            Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, mensaje,
                    Alert.AlertType.INFORMATION);
            actualizarBotonDeRegistro();
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló el registro de la asistencia.", excepcion);
        }
    }

    @FXML
    private void regresar(ActionEvent evento) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegistrar.getScene().getWindow();
        escenario.close();
    }

    private void iniciarReloj() {
        Timeline reloj = new Timeline(
                new KeyFrame(Duration.seconds(SEGUNDOS_ENTRE_ACTUALIZACIONES),
                        eventoDelReloj -> lblHora.setText(
                                FechaHoraSistema.horaActual().format(FORMATO_HORA))));
        reloj.setCycleCount(Timeline.INDEFINITE);
        reloj.play();
    }

    private boolean mostrarResidenciaDeHoy() {
        try {
            LocalDate hoy = FechaHoraSistema.hoy();
            List<HorarioResidencia> horarios
                    = residenciaDM.obtenerHorariosDeResidenciaVigente(idEstudiante, hoy);
            HorarioResidencia horarioDeHoy = residenciaDM.buscarHorarioDelDia(horarios, hoy);

            if (horarioDeHoy == null) {
                lblResidencia.setText("Hoy no tienes residencia programada");
                btnRegistrar.setDisable(true);
                Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA,
                        "No tiene un horario de residencia asignado para el día de hoy. "
                        + "Acuda con el personal administrativo", Alert.AlertType.WARNING);
                return false;
            }

            lblResidencia.setText(String.format("Residencia de hoy: de %s a %s",
                    horarioDeHoy.getHoraEntrada(), horarioDeHoy.getHoraSalida()));
            return true;
        } catch (RuntimeException excepcion) {
            btnRegistrar.setDisable(true);
            avisarErrorDeBaseDeDatos("Falló la consulta del horario de residencia.", excepcion);
            return false;
        }
    }

    private void actualizarBotonDeRegistro() {
        try {
            List<Asistencia> asistenciasDeHoy =
                    asistenciaDM.obtenerAsistenciasDelDia(idEstudiante, FechaHoraSistema.hoy());
            estadoPorRegistrar = asistenciaDM.determinarRegistroPendiente(asistenciasDeHoy);

            if (estadoPorRegistrar == null) {
                btnRegistrar.setDisable(true);
                Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA,
                        "Su asistencia ya fue registrada", Alert.AlertType.INFORMATION);
                return;
            }

            btnRegistrar.setText(Asistencia.ESTADO_ENTRADA.equals(estadoPorRegistrar)
                    ? "Registrar entrada"
                    : "Registrar salida");
            btnRegistrar.setDisable(false);
        } catch (RuntimeException excepcion) {
            btnRegistrar.setDisable(true);
            avisarErrorDeBaseDeDatos("Falló la consulta de las asistencias del día.", excepcion);
        }
    }

    private void avisarErrorDeBaseDeDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple("Error",
                "Error al intentar conectar con la base de datos. Por favor, inténtelo "
                + "más tarde.", Alert.AlertType.ERROR);
    }
}