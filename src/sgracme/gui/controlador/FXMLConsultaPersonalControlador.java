package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sgracme.dominio.PersonalDM;
import sgracme.dominio.dto.PersonalConsultaDTO;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.modelo.dao.PersonalDAO;
import sgracme.modelo.dao.TutorDAO;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla la consulta, búsqueda y filtrado del personal y los tutores activos.
 *
 * @author Alejandro González Lara
 */
public class FXMLConsultaPersonalControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLConsultaPersonalControlador.class.getName());
    private static final String TITULO_CONSULTA = "Consultar personal";
    private static final String TODOS = "Todos";

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnRegresar;
    @FXML
    private Button btnEditarPersonal;
    @FXML
    private Button btnAsignarEstudiantes;
    @FXML
    private TextField txtBusqueda;
    @FXML
    private Button btnBuscar;
    @FXML
    private ComboBox<String> cbRol;
    @FXML
    private Button btnFiltrar;
    @FXML
    private TableView<PersonalConsultaDTO> tblPersonal;
    @FXML
    private TableColumn<PersonalConsultaDTO, String> colNumeroPersonal;
    @FXML
    private TableColumn<PersonalConsultaDTO, String> colNombre;
    @FXML
    private TableColumn<PersonalConsultaDTO, String> colCorreo;
    @FXML
    private TableColumn<PersonalConsultaDTO, String> colRol;

    private final PersonalDM personalDM = new PersonalDM(new PersonalDAO(), new TutorDAO());

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colNumeroPersonal.setCellValueFactory(new PropertyValueFactory<>("numeroPersonal"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("nombreRol"));

        cbRol.setItems(FXCollections.observableArrayList(
                TODOS, "Personal administrativo", "Tutor", "Coordinador"));
        cbRol.getSelectionModel().selectFirst();

        btnBuscar.setOnAction(this::buscar);
        txtBusqueda.setOnAction(this::buscar);
        btnFiltrar.setOnAction(this::filtrar);
        btnRegresar.setOnAction(this::regresar);
        btnAsignarEstudiantes.setOnAction(this::asignarEstudiantes);
        btnEditarPersonal.setOnAction(this::editarPersonal);
        
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();
        boolean esCoordinador = usuario != null && usuario.isActivo()
                && Rol.NOMBRE_COORDINADOR.equals(usuario.getNombreRol());

        btnEditarPersonal.setVisible(esCoordinador);
        btnEditarPersonal.setManaged(esCoordinador);

        tblPersonal.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccion) -> actualizarAcciones(seleccion));

        actualizarAcciones(null);
        Platform.runLater(this::cargarPersonal);
    }

    private void cargarPersonal() {
        try {
            List<PersonalConsultaDTO> resultados = personalDM.consultarPersonal();
            cbRol.getSelectionModel().selectFirst();
            txtBusqueda.clear();
            mostrarResultados(resultados, "No se encontró personal registrado.");
        } catch (RuntimeException excepcion) {
            avisarErrorConsulta(excepcion);
        }
    }

    @FXML
    private void buscar(ActionEvent evento) {
        try {
            List<PersonalConsultaDTO> resultados = personalDM.buscarPersonal(txtBusqueda.getText());
            cbRol.getSelectionModel().selectFirst();

            mostrarResultados(resultados,
                    "No se encontraron registros que coincidan con los criterios seleccionados.");
        } catch (RuntimeException excepcion) {
            avisarErrorConsulta(excepcion);
        }
    }

    @FXML
    private void filtrar(ActionEvent evento) {
        try {
            String rol = cbRol.getValue();
            List<PersonalConsultaDTO> resultados = TODOS.equals(rol)
                    ? personalDM.consultarPersonal() : personalDM.filtrarPersonalPorRol(rol);

            txtBusqueda.clear();

            mostrarResultados(resultados,
                    "No se encontraron registros que coincidan con los criterios seleccionados.");
        } catch (IllegalArgumentException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (RuntimeException excepcion) {
            avisarErrorConsulta(excepcion);
        }
    }

    private void mostrarResultados(List<PersonalConsultaDTO> resultados, String mensajeVacio) {
        tblPersonal.getSelectionModel().clearSelection();
        tblPersonal.setItems(FXCollections.observableArrayList(resultados));
        actualizarAcciones(null);

        if (resultados.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA, mensajeVacio,
                    Alert.AlertType.INFORMATION);
        }
    }

    private void actualizarAcciones(PersonalConsultaDTO seleccion) {
        boolean esTutor = seleccion != null && seleccion.getIdTutor() != null
                && Rol.NOMBRE_TUTOR.equals(seleccion.getNombreRol());
        boolean esPersonal = seleccion != null && seleccion.getIdPersonal() != null;

        btnAsignarEstudiantes.setDisable(!esTutor);
        btnEditarPersonal.setDisable(!esPersonal);
    }

    @FXML
    private void asignarEstudiantes(ActionEvent evento) {
        PersonalConsultaDTO seleccionado = tblPersonal.getSelectionModel().getSelectedItem();

        if (seleccionado == null || seleccionado.getIdTutor() == null
                || !Rol.NOMBRE_TUTOR.equals(seleccionado.getNombreRol())) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA,
                    "Selecciona un tutor de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLAsignacionTutor.fxml"));

            Parent vista = cargador.load();
            FXMLAsignacionTutorControlador controlador = cargador.getController();
            if (!controlador.inicializarValores(seleccionado.getIdTutor())) {
                return;
            }

            Stage escenario = new Stage();
            escenario.initOwner(btnAsignarEstudiantes.getScene().getWindow());
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle("SGRACME - Asignar estudiantes a tutor");
            escenario.setScene(new Scene(vista));
            escenario.getScene().getStylesheets().addAll(
                    btnAsignarEstudiantes.getScene().getStylesheets());
            escenario.showAndWait();

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            cargarPersonal();

        } catch (IOException | RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló la apertura de la asignación a tutor.", excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo iniciar la asignación. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void regresar(ActionEvent evento) {
        cerrarVentana();
    }

    private void avisarErrorConsulta(RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, "Falló la consulta de personal.", excepcion);
        Utilidades.mostrarAlertaSimple("Error",
                "No se pudo completar la consulta. Por favor, inténtelo más tarde.",
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        if (btnRegresar.getScene() != null && btnRegresar.getScene().getWindow() != null) {
            Stage escenario = (Stage) btnRegresar.getScene().getWindow();
            escenario.close();
        }
    }
    
        @FXML
    private void editarPersonal(ActionEvent evento) {
        PersonalConsultaDTO seleccionado = tblPersonal.getSelectionModel().getSelectedItem();

        if (seleccionado == null || seleccionado.getIdPersonal() == null) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA,
                    "Selecciona un registro de personal de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLEdicionPersonal.fxml"));

            Parent vista = cargador.load();
            FXMLEdicionPersonalControlador controlador = cargador.getController();
            if (!controlador.inicializarValores(seleccionado.getIdPersonal())) {
                return;
            }

            Stage escenario = new Stage();
            escenario.initOwner(btnEditarPersonal.getScene().getWindow());
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.setTitle("SGRACME - Editar personal");
            escenario.setScene(new Scene(vista));
            escenario.getScene().getStylesheets().addAll(
                    btnEditarPersonal.getScene().getStylesheets());
            escenario.showAndWait();

            cargarPersonal();

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            cargarPersonal();

        } catch (IOException | RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló la apertura de la edición de personal.", excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo iniciar la edición. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
        }
    }  
}