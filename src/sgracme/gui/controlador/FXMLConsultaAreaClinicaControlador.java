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
import javafx.stage.Stage;
import sgracme.dominio.contrato.IAreaClinicaRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.AreaClinica;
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

    private static final String VISTA_MENU_PRINCIPAL = "/sgracme/gui/vista/FXMLMenuPrincipal.fxml";
    private static final String TITULO_MENU_PRINCIPAL = "SGRACME - Menú principal";
    private static final String VISTA_ASIGNACION_AREA_CLINICA =
            "/sgracme/gui/vista/FXMLAsignacionAreaClinica.fxml";
    private static final String TITULO_ASIGNACION = "SGRACME - Asignar estudiantes";
    private static final String TITULO_AREAS_CLINICAS = "Áreas clínicas";
    private static final String TITULO_ERROR = "Error";

    private static final String MENSAJE_ERROR_BASE_DATOS =
            "No se pudo completar la acción. Error al intentar conectar con la base de datos. "
            + "Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la siguiente pantalla. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_SIN_AREAS_CLINICAS =
            "Actualmente no hay áreas clínicas registradas en el sistema.";
    private static final String MENSAJE_SIN_SELECCION =
            "Selecciona un área clínica de la tabla.";
    private static final String MENSAJE_AREA_INACTIVA =
            "El área clínica seleccionada está inactiva. Selecciona un área activa.";

    @FXML
    private TextField tfNombre;
    @FXML
    private TableView<AreaClinica> tvAreasClinicas;
    @FXML
    private TableColumn<AreaClinica, String> colNombre;
    @FXML
    private TableColumn<AreaClinica, String> colDescripcion;
    @FXML
    private TableColumn<AreaClinica, Estado> colEstado;
    @FXML
    private Button btnRegresar;

    private final IAreaClinicaRepositorio areaClinicaDAO = new AreaClinicaDAO();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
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
        AreaClinica seleccionada = tvAreasClinicas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS, MENSAJE_SIN_SELECCION,
                    Alert.AlertType.WARNING);
            return;
        }
        if (seleccionada.getEstado() != Estado.ACTIVO) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS, MENSAJE_AREA_INACTIVA,
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(VISTA_ASIGNACION_AREA_CLINICA));
            Parent vista = cargador.load();
            FXMLAsignacionAreaClinicaControlador controlador = cargador.getController();
            controlador.inicializarValores(seleccionada);

            Stage escenario = (Stage) btnRegresar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_ASIGNACION);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la asignación de estudiantes.",
                    excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void regresar(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_MENU_PRINCIPAL));
            Stage escenario = (Stage) btnRegresar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_MENU_PRINCIPAL);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar el menú principal.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarAreasClinicas() {
        try {
            mostrarAreasClinicas(areaClinicaDAO.obtenerAreasClinicas());
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta de áreas clínicas.", excepcion);
        }
    }

    private void mostrarAreasClinicas(List<AreaClinica> areasClinicas) {
        tvAreasClinicas.setItems(FXCollections.observableArrayList(areasClinicas));
        if (areasClinicas.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_AREAS_CLINICAS, MENSAJE_SIN_AREAS_CLINICAS,
                    Alert.AlertType.INFORMATION);
        }
    }

    private void avisarErrorDeBaseDeDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}