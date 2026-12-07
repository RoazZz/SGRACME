package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sgracme.dominio.contrato.IAreaClinicaRepositorio;
import sgracme.dominio.dto.AreaClinicaDTO;
import sgracme.dominio.enumeracion.Estado;
import sgracme.modelo.dao.AreaClinicaDAO;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla que muestra el catálogo de áreas clínicas registradas
 * y permite buscarlas por nombre.
 *
 * @author Ignacio Calixto León
 */
public class FXMLConsultaAreaClinicaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLConsultaAreaClinicaControlador.class.getName());

    private static final String TITULO_AREAS_CLINICAS = "Áreas clínicas";
    private static final String TITULO_ERROR = "Error";

    @FXML
    private TextField tfNombre;
    @FXML
    private TableView<AreaClinicaDTO> tvAreasClinicas;
    @FXML
    private TableColumn<AreaClinicaDTO, String> colNombre;
    @FXML
    private TableColumn<AreaClinicaDTO, String> colDescripcion;
    @FXML
    private TableColumn<AreaClinicaDTO, Integer> colLimiteEstudiantes;
    @FXML
    private TableColumn<AreaClinicaDTO, Integer> colCupoDisponible;
    @FXML
    private TableColumn<AreaClinicaDTO, Estado> colEstado;
    @FXML
    private Button btnRegresar;

    private final IAreaClinicaRepositorio areaClinicaDAO = new AreaClinicaDAO();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colLimiteEstudiantes.setCellValueFactory(
                new PropertyValueFactory<>("limiteEstudiantes"));
        colCupoDisponible.setCellValueFactory(new PropertyValueFactory<>("cupoDisponible"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        cargarAreasClinicas();
    }

    @FXML
    private void buscar(ActionEvent evento) {
        try {
            mostrarAreasClinicas(
                    areaClinicaDAO.buscarAreasClinicasPorNombre(tfNombre.getText().trim()));
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la búsqueda de áreas clínicas.", excepcion);
        }
    }

    @FXML
    private void asignarEstudiantes(ActionEvent evento) {
        AreaClinicaDTO seleccionada = tvAreasClinicas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS,
                    "Selecciona un área clínica de la tabla.", Alert.AlertType.WARNING);
            return;
        }
        if (seleccionada.getEstado() != Estado.ACTIVO) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS,
                    "El área clínica seleccionada está inactiva y no puede recibir estudiantes.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLAsignacionAreaClinica.fxml"));
            Parent vista = cargador.load();
            FXMLAsignacionAreaClinicaControlador controlador = cargador.getController();
            controlador.inicializarValores(seleccionada.getAreaClinica());

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle("SGRACME - Asignar estudiantes");
            escenario.showAndWait();
            cargarAreasClinicas();
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la asignación de estudiantes.",
                    excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR,
                    "No se pudo abrir la siguiente pantalla. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void regresar(ActionEvent evento) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegresar.getScene().getWindow();
        escenario.close();
    }

    private void cargarAreasClinicas() {
        try {
            mostrarAreasClinicas(areaClinicaDAO.obtenerAreasClinicas());
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta de áreas clínicas.", excepcion);
        }
    }

    private void mostrarAreasClinicas(List<AreaClinicaDTO> areasClinicas) {
        tvAreasClinicas.setItems(FXCollections.observableArrayList(areasClinicas));
        if (areasClinicas.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS,
                    "Actualmente no hay áreas clínicas registradas en el sistema.",
                    Alert.AlertType.INFORMATION);
        }
    }

    private void avisarErrorDeBaseDeDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR,
                "Error al intentar conectar con la base de datos. Por favor, inténtelo "
                + "más tarde.", Alert.AlertType.ERROR);
    }

    @FXML
    private void editarArea(ActionEvent event) {
        AreaClinicaDTO seleccionada = tvAreasClinicas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS,
                    "Selecciona un área clínica de la tabla.", Alert.AlertType.WARNING);
            return;
        }
        if (seleccionada.getEstado() != Estado.ACTIVO) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS,
                    "El área clínica seleccionada está inactiva y no puede editarse.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLEdicionAreaClinica.fxml"));
            Parent vista = cargador.load();
            FXMLEdicionAreaClinicaControlador controlador = cargador.getController();
            if (!controlador.inicializarValores(seleccionada.getAreaClinica().getIdAreaClinica())) {
                return;
            }

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle("SGRACME - Editar área clínica");
            escenario.showAndWait();
            cargarAreasClinicas();
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la edición del área clínica.",
                    excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR,
                    "No se pudo abrir la siguiente pantalla. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }
}