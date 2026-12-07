package sgracme.gui.controlador;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import sgracme.dominio.ConstanciaDM;
import sgracme.dominio.dto.AsistenciaSesionDTO;
import sgracme.dominio.dto.DetalleConstanciaDTO;
import sgracme.dominio.dto.InscripcionEstudianteDTO;
import sgracme.dominio.pojo.Curso;
import sgracme.utilidad.Utilidades;

/**
 * Muestra los datos del curso y el cruce de asistencias de la inscripción seleccionada.
 *
 * @author Alejandro González Lara
 */
public class FXMLDetalleConstanciaControlador {

    private static final String TITULO = "Generar constancia";
    private static final String TITULO_VALIDACION = "Validar constancia";

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLDetalleConstanciaControlador.class.getName());

    @FXML private Button btnCancelar;
    @FXML private Button btnGenerar;
    @FXML private Button btnValidar;
    @FXML private Button btnNoValidar;
    @FXML private Label lblEtiquetaEstado;
    @FXML private Label lblEstado;
    @FXML private Label lblEstudiante;
    @FXML private Label lblMatricula;
    @FXML private Label lblCodigo;
    @FXML private Label lblCurso;
    @FXML private Label lblCreditos;
    @FXML private Label lblCapacitador;
    @FXML private Label lblPeriodo;
    @FXML private TableView<AsistenciaSesionDTO> tblSesiones;
    @FXML private TableColumn<AsistenciaSesionDTO, LocalDate> colFecha;
    @FXML private TableColumn<AsistenciaSesionDTO, LocalTime> colInicio;
    @FXML private TableColumn<AsistenciaSesionDTO, LocalTime> colFin;
    @FXML private TableColumn<AsistenciaSesionDTO, LocalTime> colEntrada;
    @FXML private TableColumn<AsistenciaSesionDTO, LocalTime> colSalida;
    @FXML private TableColumn<AsistenciaSesionDTO, String> colResultado;

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(
                new PropertyValueFactory<>("fecha"));
        colInicio.setCellValueFactory(
                new PropertyValueFactory<>("horaInicio"));
        colFin.setCellValueFactory(
                new PropertyValueFactory<>("horaFin"));
        colEntrada.setCellValueFactory(
                new PropertyValueFactory<>("horaEntrada"));
        colSalida.setCellValueFactory(
                new PropertyValueFactory<>("horaSalida"));
        colResultado.setCellValueFactory(
                new PropertyValueFactory<>("resultado"));

        tblSesiones.setPlaceholder(
                new Label("No hay sesiones programadas en el periodo."));

        btnGenerar.setDisable(true);
        btnCancelar.setOnAction(evento -> cerrarVentana());
    }

    public void inicializarGeneracion(ConstanciaDM constanciaDM,
            DetalleConstanciaDTO detalle) {

        mostrarDetalle(detalle);

        btnGenerar.setOnAction(evento -> generar(constanciaDM,
                detalle.getDatosInscripcion(), detalle.getCurso()));

        btnGenerar.setDisable(false);
    }

    public void inicializarValidacion(ConstanciaDM constanciaDM,
            DetalleConstanciaDTO detalle, int idConstancia) {

        mostrarDetalle(detalle);

        btnGenerar.setVisible(false);
        btnGenerar.setManaged(false);

        lblEtiquetaEstado.setVisible(true);
        lblEtiquetaEstado.setManaged(true);

        lblEstado.setVisible(true);
        lblEstado.setManaged(true);
        lblEstado.setText("Pendiente");

        btnValidar.setVisible(true);
        btnValidar.setManaged(true);

        btnNoValidar.setVisible(true);
        btnNoValidar.setManaged(true);

        btnValidar.setOnAction(evento ->
                validar(constanciaDM, idConstancia, true));

        btnNoValidar.setOnAction(evento ->
                validar(constanciaDM, idConstancia, false));
    }

    private void mostrarDetalle(DetalleConstanciaDTO detalle) {
        InscripcionEstudianteDTO datos = detalle.getDatosInscripcion();
        Curso curso = detalle.getCurso();

        lblEstudiante.setText(datos.getNombreCompleto());
        lblMatricula.setText(datos.getMatricula());
        lblCodigo.setText(curso.getCodigo());
        lblCurso.setText(curso.getNombre());
        lblCreditos.setText(String.valueOf(curso.getCreditos()));
        lblCapacitador.setText(curso.getCapacitador());
        lblPeriodo.setText(curso.getFechaInicio() + " al " + curso.getFechaFin());

        tblSesiones.getItems().setAll(detalle.getSesiones());
    }

    private void generar(ConstanciaDM constanciaDM,
            InscripcionEstudianteDTO datos, Curso curso) {

        String pregunta = "¿Desea generar la constancia de "
                + datos.getNombreCompleto()
                + " para el curso " + curso.getNombre() + "?";

        if (!Utilidades.mostrarAlertaConfirmacion(TITULO, pregunta)) {
            return;
        }

        try {
            if (!constanciaDM.generarConstancia(datos.getIdInscripcion())) {
                Utilidades.mostrarAlertaSimple(TITULO,
                        "No se pudo registrar la constancia.",
                        Alert.AlertType.ERROR);
                return;
            }

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            return;

        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al registrar la constancia.", excepcion);

            Utilidades.mostrarAlertaSimple(TITULO,
                    "No se pudo registrar la constancia.",
                    Alert.AlertType.ERROR);
            return;
        }

        Utilidades.mostrarAlertaSimple(TITULO,
                "La constancia se generó y quedó pendiente de validación.",
                Alert.AlertType.INFORMATION);

        cerrarVentana();
    }

    private void validar(ConstanciaDM constanciaDM,
            int idConstancia, boolean validada) {

        String estado = validada ? "validada" : "no validada";

        String pregunta = "¿Desea registrar como " + estado
                + " la constancia de " + lblEstudiante.getText()
                + " para el curso " + lblCurso.getText() + "?";

        if (!Utilidades.mostrarAlertaConfirmacion(
                TITULO_VALIDACION, pregunta)) {
            return;
        }

        try {
            if (!constanciaDM.validarConstancia(idConstancia, validada)) {
                Utilidades.mostrarAlertaSimple(TITULO_VALIDACION,
                        "No se pudo actualizar el estado de la constancia.",
                        Alert.AlertType.ERROR);
                return;
            }

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_VALIDACION,
                    excepcion.getMessage(), Alert.AlertType.WARNING);
            return;

        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al registrar la validación.", excepcion);

            Utilidades.mostrarAlertaSimple(TITULO_VALIDACION,
                    "No se pudo actualizar el estado de la constancia.",
                    Alert.AlertType.ERROR);
            return;
        }

        Utilidades.mostrarAlertaSimple(TITULO_VALIDACION,
                "La constancia quedó registrada como " + estado + ".",
                Alert.AlertType.INFORMATION);

        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}