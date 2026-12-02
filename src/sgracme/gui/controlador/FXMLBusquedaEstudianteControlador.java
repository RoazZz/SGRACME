package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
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
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Rol;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla que busca estudiantes por matrícula y abre la edición
 * del que se seleccione.
 *
 * @author Ignacio Calixto León
 */
public class FXMLBusquedaEstudianteControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLBusquedaEstudianteControlador.class.getName());

    private static final String VISTA_MENU_PRINCIPAL = "/sgracme/gui/vista/FXMLMenuPrincipal.fxml";
    private static final String VISTA_REGISTRO_ESTUDIANTE =
            "/sgracme/gui/vista/FXMLRegistroEstudiante.fxml";
    private static final String TITULO_MENU_PRINCIPAL = "SGRACME - Menú principal";
    private static final String TITULO_EDICION = "SGRACME - Edición de estudiante";
    private static final String VISTA_ASISTENCIA_EXTEMPORANEA =
            "/sgracme/gui/vista/FXMLRegistroAsistenciaExtemporanea.fxml";
    private static final String TITULO_ASISTENCIA_EXTEMPORANEA =
            "SGRACME - Asistencia extemporánea";
    private static final String TITULO_BUSQUEDA = "Buscar estudiante";
    private static final String TITULO_ERROR = "Error";

    private static final String MENSAJE_ERROR_BASE_DATOS =
            "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la siguiente pantalla. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_SIN_RESULTADOS = "No se encontraron estudiantes.";
    private static final String MENSAJE_SIN_SELECCION =
            "Selecciona un estudiante de la tabla para editarlo.";

    @FXML
    private TextField tfMatricula;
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
    private TableColumn<Estudiante, Estado> colEstado;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnAsistenciaExtemporanea;

    private final IEstudianteRepositorio estudianteDAO = new EstudianteDAO();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellidoPaterno.setCellValueFactory(new PropertyValueFactory<>("apellidoPaterno"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        btnAsistenciaExtemporanea.setVisible(esCoordinador());
    }

    private boolean esCoordinador() {
        return Sesion.hayUsuarioAutenticado()
                && Rol.NOMBRE_COORDINADOR.equals(
                        Sesion.getUsuarioAutenticado().getNombreRol());
    }

    @FXML
    private void buscar(ActionEvent evento) {
        try {
            List<Estudiante> estudiantes =
                    estudianteDAO.buscarEstudiantesPorMatricula(tfMatricula.getText().trim());
            tvEstudiantes.setItems(FXCollections.observableArrayList(estudiantes));
            if (estudiantes.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_BUSQUEDA, MENSAJE_SIN_RESULTADOS,
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló la búsqueda de estudiantes.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void editar(ActionEvent evento) {
        Estudiante seleccionado = tvEstudiantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Utilidades.mostrarAlertaSimple(TITULO_BUSQUEDA, MENSAJE_SIN_SELECCION,
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(VISTA_REGISTRO_ESTUDIANTE));
            Parent vista = cargador.load();
            FXMLRegistroEstudianteControlador controlador = cargador.getController();
            controlador.inicializarValores(seleccionado);

            Stage escenario = (Stage) btnEditar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_EDICION);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la edición de estudiante.",
                    excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void registrarAsistenciaExtemporanea(ActionEvent evento) {
        Estudiante seleccionado = tvEstudiantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Utilidades.mostrarAlertaSimple(TITULO_BUSQUEDA, MENSAJE_SIN_SELECCION,
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader cargador =
                    new FXMLLoader(getClass().getResource(VISTA_ASISTENCIA_EXTEMPORANEA));
            Parent vista = cargador.load();
            FXMLRegistroAsistenciaExtemporaneaControlador controlador = cargador.getController();
            controlador.inicializarValores(seleccionado);

            Stage escenario = (Stage) btnEditar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_ASISTENCIA_EXTEMPORANEA);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la asistencia extemporánea.",
                    excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void regresar(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_MENU_PRINCIPAL));
            Stage escenario = (Stage) btnEditar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_MENU_PRINCIPAL);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar el menú principal.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }
}
