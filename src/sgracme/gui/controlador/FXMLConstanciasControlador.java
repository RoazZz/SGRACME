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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sgracme.dominio.ConstanciaDM;
import sgracme.dominio.contrato.IConstanciaRepositorio.DatosConstancia;
import sgracme.dominio.dto.DetalleConstanciaDTO;
import sgracme.modelo.dao.AsistenciaDAO;
import sgracme.modelo.dao.ConstanciaDAO;
import sgracme.modelo.dao.CursoDAO;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.modelo.dao.HorarioCursoDAO;
import sgracme.modelo.dao.InscripcionDAO;
import sgracme.utilidad.Utilidades;

/**
 * Permite consultar las constancias pendientes y seleccionar una para validarla.
 *
 * @author Alejandro González Lara
 */
public class FXMLConstanciasControlador {

    private static final String TITULO = "Validar constancia";
    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLConstanciasControlador.class.getName());

    @FXML private Button btnRegresar;
    @FXML private Button btnVerConstancia;
    @FXML private TextField txtBusqueda;
    @FXML private Button btnBuscar;
    @FXML private TableView<DatosConstancia> tblConstancias;
    @FXML private TableColumn<DatosConstancia, String> colMatricula;
    @FXML private TableColumn<DatosConstancia, String> colEstudiante;
    @FXML private TableColumn<DatosConstancia, String> colCurso;
    @FXML private TableColumn<DatosConstancia, LocalDate> colFechaFin;

    private final ConstanciaDM constanciaDM = new ConstanciaDM(
            new ConstanciaDAO(), new CursoDAO(), new InscripcionDAO(),
            new EstudianteDAO(), new HorarioCursoDAO(), new AsistenciaDAO());

    @FXML
    private void initialize() {
        colMatricula.setCellValueFactory(
                new PropertyValueFactory<>("matricula"));
        colEstudiante.setCellValueFactory(
                new PropertyValueFactory<>("nombreEstudiante"));
        colCurso.setCellValueFactory(
                new PropertyValueFactory<>("nombreCurso"));
        colFechaFin.setCellValueFactory(
                new PropertyValueFactory<>("fechaFinCurso"));

        btnVerConstancia.disableProperty().bind(
                tblConstancias.getSelectionModel()
                        .selectedItemProperty().isNull());

        btnBuscar.setOnAction(evento -> cargarConstancias());
        txtBusqueda.setOnAction(evento -> cargarConstancias());
        btnVerConstancia.setOnAction(evento -> abrirDetalle());
        btnRegresar.setOnAction(evento ->
                ((Stage) btnRegresar.getScene().getWindow()).close());

        cargarConstancias();
    }

    private void cargarConstancias() {
        tblConstancias.getSelectionModel().clearSelection();
        tblConstancias.getItems().clear();

        String criterio = txtBusqueda.getText().trim();

        try {
            tblConstancias.getItems().setAll(
                    constanciaDM.buscarConstanciasPendientes(criterio));

            String mensaje = criterio.isEmpty()
                    ? "No hay constancias pendientes de validación."
                    : "No se encontraron constancias que coincidan con la búsqueda.";

            tblConstancias.setPlaceholder(new Label(mensaje));

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            tblConstancias.setPlaceholder(
                    new Label("No se pudieron consultar las constancias."));

            Utilidades.mostrarAlertaSimple(TITULO, excepcion.getMessage(),
                    Alert.AlertType.WARNING);

        } catch (RuntimeException excepcion) {
            tblConstancias.setPlaceholder(
                    new Label("No se pudieron cargar las constancias."));

            mostrarError("No se pudieron consultar las constancias pendientes.",
                    excepcion);
        }
    }

    private void abrirDetalle() {
        DatosConstancia seleccion =
                tblConstancias.getSelectionModel().getSelectedItem();

        int idConstancia = seleccion.getConstancia().getIdConstancia();

        try {
            DetalleConstanciaDTO detalle =
                    constanciaDM.obtenerDetalleParaValidacion(idConstancia);

            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLDetalleConstancia.fxml"));

            Parent raiz = cargador.load();

            FXMLDetalleConstanciaControlador controlador =
                    cargador.getController();

            controlador.inicializarValidacion(
                    constanciaDM, detalle, idConstancia);

            Stage ventana = new Stage();
            ventana.initOwner(btnVerConstancia.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle("Detalle de constancia");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            cargarConstancias();

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO, excepcion.getMessage(),
                    Alert.AlertType.WARNING);

        } catch (IOException | RuntimeException excepcion) {
            mostrarError("No se pudo abrir el detalle de la constancia.",
                    excepcion);
        }
    }

    private void mostrarError(String mensaje, Exception excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO, mensaje, Alert.AlertType.ERROR);
    }
}