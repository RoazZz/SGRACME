package sgracme.gui.controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.contrato.IResidenciaRepositorio;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Residencia;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.modelo.dao.ResidenciaDAO;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla que asigna varios estudiantes a un área clínica y da de
 * alta su residencia en una sola operación.
 *
 * @author Ignacio Calixto León
 */
public class FXMLAsignacionAreaClinicaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLAsignacionAreaClinicaControlador.class.getName());

    private static final String VISTA_CONSULTA_AREA_CLINICA =
            "/sgracme/gui/vista/FXMLConsultaAreaClinica.fxml";
    private static final String TITULO_AREAS_CLINICAS = "SGRACME - Áreas clínicas";
    private static final String TITULO_ASIGNACION = "Asignar estudiantes";
    private static final String TITULO_ERROR = "Error";

    private static final String MENSAJE_ERROR_BASE_DATOS =
            "No se pudo completar la acción. Error al intentar conectar con la base de datos. "
            + "Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la pantalla de áreas clínicas. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_SIN_ESTUDIANTES =
            "Actualmente no hay estudiantes sin área asignada disponibles.";
    private static final String MENSAJE_SIN_SELECCION =
            "Selecciona al menos un estudiante de la tabla.";
    private static final String MENSAJE_FECHAS_REQUERIDAS =
            "Faltan campos por llenar. Indica la fecha de inicio y la fecha de fin.";
    private static final String MENSAJE_FECHAS_INVALIDAS =
            "La fecha de fin debe ser posterior a la fecha de inicio. Por favor, corrobora la "
            + "información.";
    private static final String MENSAJE_CALIFICACION_INVALIDA =
            "La calificación debe ser un número entre 0 y 10. Déjala vacía si la residencia "
            + "aún no concluye.";
    private static final String MENSAJE_CUPO_INSUFICIENTE =
            "La cantidad de estudiantes seleccionados excede el cupo disponible del área. "
            + "Por favor, reduzca su selección.";
    private static final String MENSAJE_CONFIRMAR_CANCELAR =
            "¿Está seguro que desea cancelar la asignación?";
    private static final String MENSAJE_EXITO =
            "Los estudiantes han sido asignados al área exitosamente.";
    private static final String FORMATO_AREA_CLINICA = "Área clínica: %s";
    private static final String FORMATO_CUPO_DISPONIBLE = "Cupo disponible: %d";

    @FXML
    private Label lblAreaClinica;
    @FXML
    private Label lblCupoDisponible;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private DatePicker dpFechaFin;
    @FXML
    private TextField tfCalificacion;
    @FXML
    private TableView<Estudiante> tvEstudiantes;
    @FXML
    private TableColumn<Estudiante, String> colMatricula;
    @FXML
    private TableColumn<Estudiante, String> colNombre;
    @FXML
    private TableColumn<Estudiante, String> colApellidoPaterno;
    @FXML
    private TableColumn<Estudiante, String> colCorreo;
    @FXML
    private Button btnAsignar;

    private static final BigDecimal CALIFICACION_MINIMA = BigDecimal.ZERO;
    private static final BigDecimal CALIFICACION_MAXIMA = BigDecimal.TEN;

    private final IEstudianteRepositorio estudianteDAO = new EstudianteDAO();
    private final IResidenciaRepositorio residenciaDAO = new ResidenciaDAO();

    private AreaClinica areaClinica;
    private int cupoDisponible;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellidoPaterno.setCellValueFactory(new PropertyValueFactory<>("apellidoPaterno"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        tvEstudiantes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    public void inicializarValores(AreaClinica areaClinicaSeleccionada) {
        areaClinica = areaClinicaSeleccionada;
        lblAreaClinica.setText(String.format(FORMATO_AREA_CLINICA, areaClinica.getNombre()));
        cargarCupoDisponible();
        cargarEstudiantesDisponibles();
    }

    @FXML
    private void asignar(ActionEvent evento) {
        List<Estudiante> seleccionados = tvEstudiantes.getSelectionModel().getSelectedItems();
        if (seleccionados == null || seleccionados.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_SIN_SELECCION,
                    Alert.AlertType.WARNING);
            return;
        }
        if (dpFechaInicio.getValue() == null || dpFechaFin.getValue() == null) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_FECHAS_REQUERIDAS,
                    Alert.AlertType.WARNING);
            return;
        }
        if (!dpFechaFin.getValue().isAfter(dpFechaInicio.getValue())) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_FECHAS_INVALIDAS,
                    Alert.AlertType.WARNING);
            return;
        }
        if (seleccionados.size() > cupoDisponible) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_CUPO_INSUFICIENTE,
                    Alert.AlertType.WARNING);
            return;
        }

        Residencia residencia = armarResidencia();
        if (residencia == null) {
            return;
        }
        registrarResidencias(seleccionados, residencia);
    }

    private Residencia armarResidencia() {
        BigDecimal calificacion;
        try {
            calificacion = leerCalificacion();
        } catch (NumberFormatException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_CALIFICACION_INVALIDA,
                    Alert.AlertType.WARNING);
            return null;
        }

        Residencia residencia = new Residencia();
        residencia.setIdAreaClinica(areaClinica.getIdAreaClinica());
        residencia.setFechaInicio(dpFechaInicio.getValue());
        residencia.setFechaFin(dpFechaFin.getValue());
        residencia.setCalificacion(calificacion);
        return residencia;
    }

    private BigDecimal leerCalificacion() {
        String capturada = tfCalificacion.getText().trim();
        if (capturada.isEmpty()) {
            return null;
        }

        BigDecimal calificacion = new BigDecimal(capturada);
        if (calificacion.compareTo(CALIFICACION_MINIMA) < 0
                || calificacion.compareTo(CALIFICACION_MAXIMA) > 0) {
            throw new NumberFormatException("La calificación está fuera del rango permitido.");
        }
        return calificacion;
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_ASIGNACION, MENSAJE_CONFIRMAR_CANCELAR)) {
            regresar();
        }
    }

    private void registrarResidencias(List<Estudiante> seleccionados, Residencia residencia) {
        List<Integer> idsEstudiantes = new ArrayList<>();
        for (Estudiante estudiante : seleccionados) {
            idsEstudiantes.add(estudiante.getIdEstudiante());
        }

        try {
            residenciaDAO.registrarResidencias(idsEstudiantes, residencia);
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_EXITO,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la asignación de estudiantes.", excepcion);
        }
    }

    private void cargarCupoDisponible() {
        try {
            int asignados =
                    residenciaDAO.contarEstudiantesPorAreaClinica(areaClinica.getIdAreaClinica());
            cupoDisponible = areaClinica.getLimiteEstudiantes() - asignados;
            lblCupoDisponible.setText(String.format(FORMATO_CUPO_DISPONIBLE, cupoDisponible));
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló el cálculo del cupo disponible.", excepcion);
        }
    }

    private void cargarEstudiantesDisponibles() {
        try {
            List<Estudiante> disponibles =
                    estudianteDAO.obtenerEstudiantesDisponiblesParaAreaClinica();
            tvEstudiantes.setItems(FXCollections.observableArrayList(disponibles));
            if (disponibles.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, MENSAJE_SIN_ESTUDIANTES,
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta de estudiantes disponibles.", excepcion);
        }
    }

    private void regresar() {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_CONSULTA_AREA_CLINICA));
            Stage escenario = (Stage) btnAsignar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_AREAS_CLINICAS);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar las áreas clínicas.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    private void avisarErrorDeBaseDeDatos(String detalle, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}
