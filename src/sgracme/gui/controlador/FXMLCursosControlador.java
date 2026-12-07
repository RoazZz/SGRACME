package sgracme.gui.controlador;

import static javafx.collections.FXCollections.observableArrayList;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.utilidad.Utilidades;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import sgracme.dominio.CursoDM;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.pojo.Curso;
import sgracme.modelo.dao.CursoDAO;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controla la consulta y búsqueda de cursos a travaés de filtros por nombre.
 * 
 * @author Angel de Jesús Rodríguez Espinosa
 */
public class FXMLCursosControlador implements Initializable {
    private static final Logger REGISTRADOR =
        Logger.getLogger(FXMLCursosControlador.class.getName());

    @FXML
    private TableView<Curso> tblCursos;
    @FXML
    private TableColumn<Curso, String> colCodigo;
    @FXML
    private TableColumn<Curso, String> colNombre;
    @FXML
    private TableColumn<Curso, Integer> colCreditos;
    @FXML
    private TableColumn<Curso, Integer> colLimiteEstudiantes;
    @FXML
    private TableColumn<Curso, String> colCapacitador;
    @FXML
    private TableColumn<Curso, LocalDate> colFechaInicio;
    @FXML
    private TableColumn<Curso, LocalDate> colFechaFin;
    
    private final ICursoRepositorio cursoRepositorio = new CursoDAO();
    private final CursoDM cursoDM = new CursoDM(cursoRepositorio);
    @FXML
    private Button btnRegresar;
    @FXML
    private Button btnEditarCurso;
    @FXML
    private Button btnAsignarEstudiantes;
    @FXML
    private TextField txtBusqueda;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarColumnas();
        btnEditarCurso.disableProperty().bind(
                tblCursos.getSelectionModel().selectedItemProperty().isNull());

        btnAsignarEstudiantes.disableProperty().bind(
                tblCursos.getSelectionModel().selectedItemProperty().isNull());

        cargarCursos();
    }
    
    private void configurarColumnas() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCreditos.setCellValueFactory(new PropertyValueFactory<>("creditos"));
        colLimiteEstudiantes.setCellValueFactory(
                new PropertyValueFactory<>("limiteEstudiantes"));
        colCapacitador.setCellValueFactory(new PropertyValueFactory<>("capacitador"));
        colFechaInicio.setCellValueFactory(new PropertyValueFactory<>("fechaInicio"));
        colFechaFin.setCellValueFactory(new PropertyValueFactory<>("fechaFin"));
    }
    
    private void cargarCursos() {
        try {
            List<Curso> cursos = cursoDM.obtenerCursosActivos();

            tblCursos.setItems(observableArrayList(cursos));

            if (cursos.isEmpty()) {
                Utilidades.mostrarAlertaSimple("Consultar cursos",
                        "No se encontraron cursos",
                        Alert.AlertType.INFORMATION);
            }

        } catch (RuntimeException excepcionRun) {
            REGISTRADOR.log(
                    Level.SEVERE,
                    "Falló la consulta de cursos.",
                    excepcionRun);

            Utilidades.mostrarAlertaSimple(
                    "Consultar cursos",
                    "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void buscarCursos(ActionEvent event) {
        try {
            String criterio = txtBusqueda.getText();

            List<Curso> cursos = cursoDM.buscarCursosActivosPorNombre(criterio);

            tblCursos.setItems(observableArrayList(cursos));

            if (cursos.isEmpty()) {
                Utilidades.mostrarAlertaSimple(
                        "Consultar cursos",
                        "No se encontraron cursos",
                        Alert.AlertType.INFORMATION);
            }

        } catch (RuntimeException excepcionRun) {
            REGISTRADOR.log(
                    Level.SEVERE,
                    "Falló la búsqueda de cursos.",
                    excepcionRun);

            Utilidades.mostrarAlertaSimple(
                    "Consultar cursos",
                    "Error al intentar conectar con la base de datos. "
                    + "Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void editarCurso(ActionEvent event) {
        Curso cursoSeleccionado
                = tblCursos.getSelectionModel().getSelectedItem();

        if (cursoSeleccionado == null) {
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLDatosCurso.fxml"));

            Parent vista = cargador.load();

            FXMLDatosCursoControlador controlador = cargador.getController();

            if (!controlador.inicializarValores(cursoSeleccionado)) {
                return;
            }

            Stage escenario = new Stage();
            escenario.initOwner(btnEditarCurso.getScene().getWindow());
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle("SGRACME - Editar curso");
            escenario.setScene(new Scene(vista));

            escenario.getScene().getStylesheets().addAll(
                    btnEditarCurso.getScene().getStylesheets());

            escenario.showAndWait();

            cargarCursos();

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(
                    "Consultar cursos",
                    excepcion.getMessage(),
                    Alert.AlertType.WARNING);

        } catch (IOException | RuntimeException excepcion) {
            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error al cargar la vista de la edición del curso.",
                    excepcion);

            Utilidades.mostrarAlertaSimple(
                    "Consultar cursos",
                    "No se pudo abrir la edición del curso. "
                    + "Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }

    }

    @FXML
    private void asignarEstudiantes(ActionEvent event) {
        Curso cursoSeleccionado = tblCursos.getSelectionModel().getSelectedItem();

        if (cursoSeleccionado == null) {
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLAsignacionEstudiantes.fxml"));

            Parent vista = cargador.load();

            FXMLAsignacionEstudiantesControlador controlador
                    = cargador.getController();

            if (!controlador.inicializarValores(cursoSeleccionado.getIdCurso())) {
                return;
            }

            Stage escenario = new Stage();
            escenario.initOwner(btnAsignarEstudiantes.getScene().getWindow());
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle("SGRACME - Asignar estudiantes a curso");
            escenario.setScene(new Scene(vista));

            escenario.getScene().getStylesheets().addAll(
                    btnAsignarEstudiantes.getScene().getStylesheets());

            escenario.showAndWait();

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(
                    "Consultar cursos",
                    excepcion.getMessage(),
                    Alert.AlertType.WARNING);

        } catch (IOException | RuntimeException excepcion) {
            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error al cargar la vista de la asignación de estudiantes al curso.",
                    excepcion);

            Utilidades.mostrarAlertaSimple(
                    "Consultar cursos",
                    "No se pudo abrir la asignación de estudiantes. "
                    + "Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelar(ActionEvent event) {
        boolean confirmar = Utilidades.mostrarAlertaConfirmacion(
                "Consultar cursos",
                "¿Está seguro de que desea cancelar y regresar al menú de consultas?");

        if (confirmar) {
            cerrarVentana();
        }
    }
    
    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegresar.getScene().getWindow();
        escenario.close();
    }
}

