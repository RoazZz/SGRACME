package sgracme.gui.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sgracme.dominio.AsistenciaDM;
import sgracme.dominio.ResidenciaDM;
import sgracme.dominio.pojo.Asistencia;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.utilidad.FechaHoraSistema;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla con la que el coordinador registra la entrada o la
 * salida de un estudiante fuera del horario de su residencia.
 *
 * @author Ignacio Calixto León
 */
public class FXMLRegistroAsistenciaExtemporaneaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLRegistroAsistenciaExtemporaneaControlador.class.getName());

    private static final String OPCION_ENTRADA = "Entrada";
    private static final String OPCION_SALIDA = "Salida";

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private Label lblNombreEstudiante;
    @FXML
    private Label lblMatricula;
    @FXML
    private Label lblResidencia;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private Label lblErrorFecha;
    @FXML
    private TextField tfHora;
    @FXML
    private Label lblErrorHora;
    @FXML
    private ComboBox<String> cbRegistro;
    @FXML
    private Label lblErrorRegistro;
    @FXML
    private Button btnRegistrar;

    private final ResidenciaDM residenciaDM = new ResidenciaDM();
    private final AsistenciaDM asistenciaDM = new AsistenciaDM();

    private Estudiante estudiante;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cbRegistro.setItems(
                FXCollections.observableArrayList(Arrays.asList(OPCION_ENTRADA, OPCION_SALIDA)));
    }

    public void inicializarValores(Estudiante estudianteSeleccionado) {
        if (estudianteSeleccionado == null) {
            throw new IllegalArgumentException("No se recibió el estudiante seleccionado.");
        }

        estudiante = estudianteSeleccionado;
        lblNombreEstudiante.setText(armarNombreCompleto());
        lblMatricula.setText("Matrícula: " + estudiante.getMatricula());
        cargarResidencia();
    }

    private void cargarResidencia() {
        try {
            List<HorarioResidencia> horarios = residenciaDM.obtenerHorariosDeResidenciaVigente(
                    estudiante.getIdEstudiante(), FechaHoraSistema.hoy());
            if (horarios.isEmpty()) {
                lblResidencia.setText("El estudiante no tiene una residencia vigente con "
                        + "horario registrado.");
                btnRegistrar.setDisable(true);
                Utilidades.mostrarAlertaSimple("Asistencia extemporánea",
                        "El estudiante no tiene una residencia vigente con horario registrado. "
                        + "Acuda con el personal administrativo.",
                        Alert.AlertType.WARNING);
                return;
            }

            lblResidencia.setText("Residencia: " + armarHorarios(horarios));
        } catch (RuntimeException excepcion) {
            btnRegistrar.setDisable(true);
            avisarErrorDeBaseDeDatos("Falló la consulta del horario de residencia del estudiante.",
                    excepcion);
        }
    }

    @FXML
    private void registrar(ActionEvent evento) {
        limpiarMensajesDeError();

        LocalDate fecha = dpFecha.getValue();
        String horaCapturada = tfHora.getText().trim();
        String opcion = cbRegistro.getValue();

        if (!sonCamposValidos(fecha, horaCapturada, opcion)) {
            return;
        }

        LocalTime hora = leerHora(horaCapturada);
        if (hora == null) {
            lblErrorHora.setText("Capture la hora completa con el formato HH:mm, "
                    + "por ejemplo 07:00");
            return;
        }

        if (LocalDateTime.of(fecha, hora).isAfter(FechaHoraSistema.momentoActual())) {
            lblErrorFecha.setText("No es posible registrar una asistencia con fecha u hora "
                    + "posterior a la actual");
            lblErrorHora.setText("No es posible registrar una asistencia con fecha u hora "
                    + "posterior a la actual");
            return;
        }

        String estado = OPCION_ENTRADA.equals(opcion)
                ? Asistencia.ESTADO_ENTRADA
                : Asistencia.ESTADO_SALIDA;

        try {
            asistenciaDM.validarRegistroExtemporaneo(
                    estudiante.getIdEstudiante(), fecha, hora, estado);
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple("Asistencia extemporánea", excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            return;
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la validación de la asistencia extemporánea.",
                    excepcion);
            return;
        }

        if (!confirmarRegistro(fecha, hora, opcion)) {
            return;
        }

        guardarAsistencia(fecha, hora, estado, opcion);
    }

    private boolean sonCamposValidos(LocalDate fecha, String horaCapturada, String opcion) {
        boolean sonValidos = true;

        if (fecha == null) {
            lblErrorFecha.setText("Este campo es obligatorio");
            sonValidos = false;
        }
        if (horaCapturada.isEmpty()) {
            lblErrorHora.setText("Este campo es obligatorio");
            sonValidos = false;
        }
        if (opcion == null) {
            lblErrorRegistro.setText("Este campo es obligatorio");
            sonValidos = false;
        }
        return sonValidos;
    }

    private boolean confirmarRegistro(LocalDate fecha, LocalTime hora, String opcion) {
        return Utilidades.mostrarAlertaConfirmacion("Asistencia extemporánea",
                String.format("¿Desea registrar la %s extemporánea del estudiante %s el día %s "
                        + "a las %s?",
                        opcion.toLowerCase(), armarNombreCompleto(),
                        fecha.format(FORMATO_FECHA), hora.format(FORMATO_HORA)));
    }

    private void guardarAsistencia(LocalDate fecha, LocalTime hora, String estado,
            String opcion) {
        try {
            asistenciaDM.registrarAsistenciaExtemporanea(
                    estudiante.getIdEstudiante(), fecha, hora, estado);

            Utilidades.mostrarAlertaSimple("Asistencia extemporánea",
                    String.format("Se ha registrado la %s extemporánea del estudiante "
                            + "exitosamente", opcion.toLowerCase()),
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló el registro de la asistencia extemporánea.",
                    excepcion);
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        boolean confirmado = Utilidades.mostrarAlertaConfirmacion("Asistencia extemporánea",
                "¿Está seguro de que desea cancelar el registro? Los datos ingresados "
                + "se perderán");
        if (confirmado) {
            cerrarVentana();
        }
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegistrar.getScene().getWindow();
        escenario.close();
    }

    private LocalTime leerHora(String horaCapturada) {
        try {
            return LocalTime.parse(horaCapturada, FORMATO_HORA);
        } catch (DateTimeParseException excepcion) {
            return null;
        }
    }

    private void limpiarMensajesDeError() {
        lblErrorFecha.setText("");
        lblErrorHora.setText("");
        lblErrorRegistro.setText("");
    }

    private String armarNombreCompleto() {
        StringBuilder nombreCompleto = new StringBuilder(estudiante.getNombre());
        nombreCompleto.append(" ").append(estudiante.getApellidoPaterno());
        if (estudiante.getApellidoMaterno() != null) {
            nombreCompleto.append(" ").append(estudiante.getApellidoMaterno());
        }
        return nombreCompleto.toString();
    }

    private String armarHorarios(List<HorarioResidencia> horarios) {
        StringBuilder descripcion = new StringBuilder();
        for (HorarioResidencia horario : horarios) {
            if (descripcion.length() > 0) {
                descripcion.append(", ");
            }
            descripcion.append(String.format("%s de %s a %s",
                    horario.getDiaSemana().getValorBaseDatos(),
                    horario.getHoraEntrada().format(FORMATO_HORA),
                    horario.getHoraSalida().format(FORMATO_HORA)));
        }
        return descripcion.toString();
    }

    private void avisarErrorDeBaseDeDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple("Error",
                "Error al intentar conectar con la base de datos. Por favor, inténtelo "
                + "más tarde.",
                Alert.AlertType.ERROR);
    }
}