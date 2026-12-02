package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sgracme.dominio.contrato.IAsistenciaRepositorio;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.pojo.Asistencia;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.modelo.dao.AsistenciaDAO;
import sgracme.modelo.dao.GuardiaDAO;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla con la que el coordinador registra la entrada o la salida
 * de un estudiante fuera del horario de su guardia.
 *
 * @author Ignacio Calixto León
 */
public class FXMLRegistroAsistenciaExtemporaneaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLRegistroAsistenciaExtemporaneaControlador.class.getName());

    private static final String VISTA_BUSQUEDA_ESTUDIANTE =
            "/sgracme/gui/vista/FXMLBusquedaEstudiante.fxml";
    private static final String TITULO_BUSQUEDA_ESTUDIANTE = "SGRACME - Buscar estudiante";
    private static final String TITULO_EXTEMPORANEA = "Asistencia extemporánea";
    private static final String TITULO_ERROR = "Error";

    private static final String TIPO_ENTRADA = "Entrada";
    private static final String TIPO_SALIDA = "Salida";

    private static final String MENSAJE_ERROR_BASE_DATOS =
            "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la pantalla anterior. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_CAMPOS_VACIOS =
            "Todos los campos son obligatorios. Por favor, complete la información faltante.";
    private static final String MENSAJE_HORA_INVALIDA =
            "La hora debe escribirse con el formato HH:mm, por ejemplo 14:30.";
    private static final String MENSAJE_POSTERIOR_A_LA_ACTUAL =
            "No es posible registrar una asistencia con fecha u hora posterior a la actual.";
    private static final String MENSAJE_FUERA_DE_GUARDIA =
            "La fecha ingresada no corresponde a un día de guardia del estudiante.";
    private static final String MENSAJE_SIN_GUARDIA =
            "El estudiante no tiene una guardia activa asignada. Acude con el personal "
            + "administrativo.";
    private static final String MENSAJE_CONFIRMAR_CANCELAR =
            "¿Está seguro de que desea cancelar el registro? Los datos ingresados se perderán.";
    private static final String MENSAJE_SALIDA_SIN_ENTRADA =
            "No es posible registrar la salida porque el estudiante no tiene una entrada "
            + "registrada en la fecha ingresada. Registre primero la entrada.";

    private static final String FORMATO_DUPLICADA =
            "El estudiante ya cuenta con un registro de %s en la fecha ingresada.";
    private static final String FORMATO_SALIDA_ANTERIOR =
            "La hora de salida debe ser posterior a la hora de entrada registrada (%s).";
    private static final String FORMATO_CONFIRMACION =
            "¿Desea registrar la %s extemporánea del estudiante %s el día %s a las %s?";
    private static final String FORMATO_EXITO =
            "Se ha registrado la %s extemporánea del estudiante exitosamente.";
    private static final String FORMATO_MATRICULA = "Matrícula: %s";
    private static final String FORMATO_GUARDIAS = "Guardias: %s";
    private static final String FORMATO_BLOQUE_DE_GUARDIA = "%s (%s)";
    private static final String FORMATO_DIA_DE_GUARDIA = "%s de %s a %s";
    private static final String SEPARADOR_DE_DIAS = ", ";
    private static final String SEPARADOR_DE_GUARDIAS = " | ";

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private Label lblNombreEstudiante;
    @FXML
    private Label lblMatricula;
    @FXML
    private Label lblGuardia;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextField tfHora;
    @FXML
    private ComboBox<String> cbTipoRegistro;
    @FXML
    private Button btnRegistrar;

    private final IGuardiaRepositorio guardiaDAO = new GuardiaDAO();
    private final IAsistenciaRepositorio asistenciaDAO = new AsistenciaDAO();

    private Estudiante estudiante;
    private List<HorarioGuardia> horariosDeGuardia = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cbTipoRegistro.setItems(
                FXCollections.observableArrayList(Arrays.asList(TIPO_ENTRADA, TIPO_SALIDA)));
    }

    public void inicializarValores(Estudiante estudianteSeleccionado) {
        estudiante = estudianteSeleccionado;
        lblNombreEstudiante.setText(armarNombreCompleto());
        lblMatricula.setText(String.format(FORMATO_MATRICULA, estudiante.getMatricula()));
        cargarGuardia();
    }

    @FXML
    private void registrar(ActionEvent evento) {
        if (dpFecha.getValue() == null || tfHora.getText().trim().isEmpty()
                || cbTipoRegistro.getValue() == null) {
            avisar(MENSAJE_CAMPOS_VACIOS);
            return;
        }

        LocalTime hora = leerHora();
        if (hora == null) {
            avisar(MENSAJE_HORA_INVALIDA);
            return;
        }
        LocalDate fecha = dpFecha.getValue();
        if (LocalDateTime.of(fecha, hora).isAfter(LocalDateTime.now())) {
            avisar(MENSAJE_POSTERIOR_A_LA_ACTUAL);
            return;
        }
        if (!esDiaDeGuardia(fecha)) {
            avisar(MENSAJE_FUERA_DE_GUARDIA);
            return;
        }

        validarYRegistrar(fecha, hora);
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_EXTEMPORANEA,
                MENSAJE_CONFIRMAR_CANCELAR)) {
            regresar();
        }
    }

    private void validarYRegistrar(LocalDate fecha, LocalTime hora) {
        boolean esEntrada = TIPO_ENTRADA.equals(cbTipoRegistro.getValue());
        try {
            List<Asistencia> asistencias = asistenciaDAO.obtenerAsistenciasPorEstudianteYFecha(
                    estudiante.getIdEstudiante(), fecha);
            if (!esRegistroPermitido(asistencias, esEntrada, hora)) {
                return;
            }
            if (!confirmarRegistro(esEntrada, fecha, hora)) {
                return;
            }
            guardarAsistencia(esEntrada, fecha, hora);
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta de las asistencias del estudiante.",
                    excepcion);
        }
    }

    private boolean esRegistroPermitido(List<Asistencia> asistencias, boolean esEntrada,
            LocalTime hora) {
        Asistencia entrada = buscarEntrada(asistencias);
        boolean haySalida = tieneSalida(asistencias);

        if (esEntrada) {
            if (entrada != null) {
                avisar(String.format(FORMATO_DUPLICADA, TIPO_ENTRADA.toLowerCase()));
                return false;
            }
            return true;
        }

        if (entrada == null) {
            avisar(MENSAJE_SALIDA_SIN_ENTRADA);
            return false;
        }
        if (haySalida) {
            avisar(String.format(FORMATO_DUPLICADA, TIPO_SALIDA.toLowerCase()));
            return false;
        }
        if (!hora.isAfter(entrada.getHora())) {
            avisar(String.format(FORMATO_SALIDA_ANTERIOR, entrada.getHora().format(FORMATO_HORA)));
            return false;
        }
        return true;
    }

    private boolean confirmarRegistro(boolean esEntrada, LocalDate fecha, LocalTime hora) {
        String mensaje = String.format(FORMATO_CONFIRMACION,
                esEntrada ? TIPO_ENTRADA.toLowerCase() : TIPO_SALIDA.toLowerCase(),
                armarNombreCompleto(),
                fecha.format(FORMATO_FECHA),
                hora.format(FORMATO_HORA));
        return Utilidades.mostrarAlertaConfirmacion(TITULO_EXTEMPORANEA, mensaje);
    }

    private void guardarAsistencia(boolean esEntrada, LocalDate fecha, LocalTime hora) {
        Asistencia asistencia = new Asistencia();
        asistencia.setFecha(fecha);
        asistencia.setHora(hora);
        asistencia.setTipo(esEntrada
                ? Asistencia.TIPO_ENTRADA_EXTEMPORANEA
                : Asistencia.TIPO_SALIDA_EXTEMPORANEA);
        asistencia.setIdEstudiante(estudiante.getIdEstudiante());

        try {
            asistenciaDAO.registrarAsistencia(asistencia);
            Utilidades.mostrarAlertaSimple(TITULO_EXTEMPORANEA,
                    String.format(FORMATO_EXITO,
                            esEntrada ? TIPO_ENTRADA.toLowerCase() : TIPO_SALIDA.toLowerCase()),
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló el registro de la asistencia extemporánea.",
                    excepcion);
        }
    }

    private Asistencia buscarEntrada(List<Asistencia> asistencias) {
        for (Asistencia asistencia : asistencias) {
            if (asistencia.isEntrada()) {
                return asistencia;
            }
        }
        return null;
    }

    private boolean tieneSalida(List<Asistencia> asistencias) {
        for (Asistencia asistencia : asistencias) {
            if (asistencia.isSalida()) {
                return true;
            }
        }
        return false;
    }

    private LocalTime leerHora() {
        try {
            return LocalTime.parse(tfHora.getText().trim(), FORMATO_HORA);
        } catch (DateTimeParseException excepcion) {
            return null;
        }
    }

    private boolean esDiaDeGuardia(LocalDate fecha) {
        // DayOfWeek numera de 1 a 7 empezando en lunes, el mismo orden que DiaSemana.
        DiaSemana dia = DiaSemana.values()[fecha.getDayOfWeek().getValue() - 1];
        for (HorarioGuardia horario : horariosDeGuardia) {
            if (horario.getDiaSemana() == dia) {
                return true;
            }
        }
        return false;
    }

    private void cargarGuardia() {
        try {
            List<Guardia> guardias =
                    guardiaDAO.obtenerGuardiasPorEstudiante(estudiante.getIdEstudiante());
            if (guardias.isEmpty()) {
                lblGuardia.setText(MENSAJE_SIN_GUARDIA);
                btnRegistrar.setDisable(true);
                avisar(MENSAJE_SIN_GUARDIA);
                return;
            }

            horariosDeGuardia =
                    guardiaDAO.obtenerHorariosPorEstudiante(estudiante.getIdEstudiante());
            lblGuardia.setText(String.format(FORMATO_GUARDIAS, armarGuardias(guardias)));
        } catch (SQLException excepcion) {
            btnRegistrar.setDisable(true);
            avisarErrorDeBaseDeDatos("Falló la consulta de las guardias del estudiante.",
                    excepcion);
        }
    }

    private String armarGuardias(List<Guardia> guardias) {
        List<String> bloques = new ArrayList<>();
        for (Guardia guardia : guardias) {
            String dias = armarDiasDeGuardia(guardia.getIdGuardia());
            if (!dias.isEmpty()) {
                bloques.add(String.format(FORMATO_BLOQUE_DE_GUARDIA, guardia.getTipo(), dias));
            }
        }
        return String.join(SEPARADOR_DE_GUARDIAS, bloques);
    }

    private String armarDiasDeGuardia(int idGuardia) {
        List<String> dias = new ArrayList<>();
        for (HorarioGuardia horario : horariosDeGuardia) {
            if (horario.getIdGuardia() != idGuardia) {
                continue;
            }
            dias.add(String.format(FORMATO_DIA_DE_GUARDIA,
                    horario.getDiaSemana().name().toLowerCase(),
                    horario.getHoraInicio().format(FORMATO_HORA),
                    horario.getHoraFin().format(FORMATO_HORA)));
        }
        return String.join(SEPARADOR_DE_DIAS, dias);
    }

    private String armarNombreCompleto() {
        StringBuilder nombreCompleto = new StringBuilder(estudiante.getNombre());
        nombreCompleto.append(" ").append(estudiante.getApellidoPaterno());
        if (estudiante.getApellidoMaterno() != null
                && !estudiante.getApellidoMaterno().isEmpty()) {
            nombreCompleto.append(" ").append(estudiante.getApellidoMaterno());
        }
        return nombreCompleto.toString();
    }

    private void regresar() {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_BUSQUEDA_ESTUDIANTE));
            Stage escenario = (Stage) btnRegistrar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_BUSQUEDA_ESTUDIANTE);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la búsqueda de estudiantes.",
                    excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    private void avisar(String mensaje) {
        Utilidades.mostrarAlertaSimple(TITULO_EXTEMPORANEA, mensaje, Alert.AlertType.WARNING);
    }

    private void avisarErrorDeBaseDeDatos(String detalle, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}
