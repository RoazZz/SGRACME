package sgracme.gui.controlador;

import java.io.IOException;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sgracme.dominio.ConstanciaDM;
import sgracme.dominio.dto.DetalleConstanciaDTO;
import sgracme.dominio.dto.InscripcionEstudianteDTO;
import sgracme.dominio.pojo.Curso;
import sgracme.modelo.dao.AsistenciaDAO;
import sgracme.modelo.dao.ConstanciaDAO;
import sgracme.modelo.dao.CursoDAO;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.modelo.dao.HorarioCursoDAO;
import sgracme.modelo.dao.InscripcionDAO;
import sgracme.utilidad.Utilidades;

/**
 * Permite elegir una inscripción concluida y revisar su detalle para generar la constancia.
 *
 * @author Alejandro González Lara
 */
public class FXMLGenerarConstanciaControlador {

    private static final String TITULO = "Generar constancia";
    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLGenerarConstanciaControlador.class.getName());

    @FXML private Button btnCancelar;
    @FXML private Button btnVerDetalle;
    @FXML private TableView<Curso> tblCursos;
    @FXML private TableColumn<Curso, String> colCodigo;
    @FXML private TableColumn<Curso, String> colCurso;
    @FXML private TableColumn<Curso, LocalDate> colFechaFin;
    @FXML private TableView<InscripcionEstudianteDTO> tblInscripciones;
    @FXML private TableColumn<InscripcionEstudianteDTO, String> colMatricula;
    @FXML private TableColumn<InscripcionEstudianteDTO, String> colNombre;

    private final ConstanciaDM constanciaDM = new ConstanciaDM(new ConstanciaDAO(),
            new CursoDAO(), new InscripcionDAO(), new EstudianteDAO(),
            new HorarioCursoDAO(), new AsistenciaDAO());

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCurso.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colFechaFin.setCellValueFactory(new PropertyValueFactory<>("fechaFin"));
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));

        tblCursos.setPlaceholder(new Label("No hay cursos concluidos."));
        cargarInscripciones(null);
        tblCursos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> cargarInscripciones(actual));
        btnVerDetalle.disableProperty().bind(
                tblInscripciones.getSelectionModel().selectedItemProperty().isNull());
        btnVerDetalle.setOnAction(evento -> abrirDetalle());
        btnCancelar.setOnAction(evento -> ((Stage) btnCancelar.getScene().getWindow()).close());

        try {
            tblCursos.getItems().setAll(constanciaDM.obtenerCursosConcluidos());
        } catch (RuntimeException excepcion) {
            tblCursos.setPlaceholder(new Label("No se pudieron cargar los cursos."));
            mostrarError("No se pudieron consultar los cursos concluidos.", excepcion);
        }
    }

    private void cargarInscripciones(Curso curso) {
        tblInscripciones.getSelectionModel().clearSelection();
        tblInscripciones.getItems().clear();
        if (curso == null) {
            tblInscripciones.setPlaceholder(new Label("Seleccione un curso."));
            return;
        }
        try {
            tblInscripciones.setPlaceholder(new Label("El curso no tiene inscripciones concluidas."));
            tblInscripciones.getItems().setAll(
                    constanciaDM.obtenerInscripcionesParaConstancia(curso.getIdCurso()));
        } catch (RuntimeException excepcion) {
            tblInscripciones.setPlaceholder(new Label("No se pudieron cargar las inscripciones."));
            mostrarError("No se pudieron consultar las inscripciones del curso.", excepcion);
        }
    }

    private void abrirDetalle() {
        InscripcionEstudianteDTO seleccion = tblInscripciones.getSelectionModel().getSelectedItem();
        try {
            DetalleConstanciaDTO detalle =
                    constanciaDM.obtenerDetalleParaGeneracion(seleccion.getIdInscripcion());
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLDetalleConstancia.fxml"));
            Parent raiz = cargador.load();
            FXMLDetalleConstanciaControlador controlador = cargador.getController();
            controlador.inicializarGeneracion(constanciaDM, detalle);

            Stage ventana = new Stage();
            ventana.initOwner(btnVerDetalle.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle("Detalle de constancia");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO, excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (IOException | RuntimeException excepcion) {
            mostrarError("No se pudo abrir el detalle de la inscripción.", excepcion);
        }
    }

    private void mostrarError(String mensaje, Exception excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO, mensaje, Alert.AlertType.ERROR);
    }
}