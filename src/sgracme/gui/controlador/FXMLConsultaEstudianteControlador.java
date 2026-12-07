package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleStringProperty;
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
import javafx.util.StringConverter;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.dto.EstudianteDTO;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Rol;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

public class FXMLConsultaEstudianteControlador implements Initializable {

    private static final Logger REGISTRADOR
            = Logger.getLogger(FXMLConsultaEstudianteControlador.class.getName());
    private static final String TITULO_CONSULTA = "Estudiantes";
    private static final String TITULO_ERROR = "Error";
    private static final String MENSAJE_SIN_ESTUDIANTES = "No se encontraron estudiantes";
    private static final String MENSAJE_SIN_SELECCION = "Selecciona un estudiante de la tabla.";
    private static final String MENSAJE_ERROR_VISTA
            = "No se pudo abrir la siguiente pantalla. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_BASE_DATOS
            = "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.";

    @FXML
    private TextField tfMatricula;
    @FXML
    private ComboBox<AreaClinica> cbArea;
    @FXML
    private Button btnFiltrar;
    @FXML
    private Label lblSinFiltros;
    @FXML
    private TableView<EstudianteDTO> tvEstudiantes;
    @FXML
    private TableColumn<EstudianteDTO, String> colMatricula;
    @FXML
    private TableColumn<EstudianteDTO, String> colNombre;
    @FXML
    private TableColumn<EstudianteDTO, String> colCorreo;
    @FXML
    private TableColumn<EstudianteDTO, String> colArea;
    @FXML
    private TableColumn<EstudianteDTO, String> colTutor;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnAsistenciaExtemporanea;

    private final IEstudianteRepositorio estudianteDAO = new EstudianteDAO();
    private final List<EstudianteDTO> estudiantes = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(dato
                -> new SimpleStringProperty(formarNombreCompleto(dato.getValue())));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colArea.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().getAreaClinica() == null
                ? "Sin asignar" : dato.getValue().getAreaClinica()));
        colTutor.setCellValueFactory(dato
                -> new SimpleStringProperty(formarNombreTutor(dato.getValue())));

        btnAsistenciaExtemporanea.setVisible(esCoordinador());
        configurarFiltro();
        cargarEstudiantes();
    }

    private void configurarFiltro() {
        cbArea.setConverter(new StringConverter<AreaClinica>() {
            @Override
            public String toString(AreaClinica area) {
                return area == null ? "" : area.getNombre();
            }

            @Override
            public AreaClinica fromString(String texto) {
                return null;
            }
        });

        try {
            List<AreaClinica> areas = estudianteDAO.obtenerAreasClinicasDisponiblesParaFiltro();
            if (areas.isEmpty()) {
                cbArea.setDisable(true);
                btnFiltrar.setDisable(true);
                lblSinFiltros.setVisible(true);
            } else {
                cbArea.setItems(FXCollections.observableArrayList(areas));
            }
        } catch (RuntimeException excepcion) {
            avisarErrorBaseDatos("Falló la consulta de áreas para el filtro.", excepcion);
        }
    }

    @FXML
    private void buscar(ActionEvent evento) {
        String criterio = tfMatricula.getText() == null ? "" : tfMatricula.getText().trim();
        List<EstudianteDTO> resultados = new ArrayList<>();
        for (EstudianteDTO estudiante : estudiantes) {
            if (estudiante.getMatricula().contains(criterio)) {
                resultados.add(estudiante);
            }
        }
        mostrarResultados(resultados);
    }

    @FXML
    private void filtrar(ActionEvent evento) {
        AreaClinica area = cbArea.getValue();
        if (area == null) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA,
                    "Selecciona un área clínica para filtrar.", Alert.AlertType.WARNING);
            return;
        }
        try {
            tfMatricula.clear();
            mostrarResultados(
                    estudianteDAO.consultarEstudiantesPorAreaClinica(area.getIdAreaClinica()));
        } catch (RuntimeException excepcion) {
            avisarErrorBaseDatos("Falló el filtrado de estudiantes.", excepcion);
        }
    }

    private void cargarEstudiantes() {
        try {
            estudiantes.clear();
            estudiantes.addAll(estudianteDAO.consultarEstudiantes());
            tfMatricula.clear();
            mostrarResultados(estudiantes);
        } catch (RuntimeException excepcion) {
            avisarErrorBaseDatos("Falló la consulta de estudiantes.", excepcion);
        }
    }

    private void mostrarResultados(List<EstudianteDTO> resultados) {
        tvEstudiantes.setItems(FXCollections.observableArrayList(resultados));
        if (resultados.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA, MENSAJE_SIN_ESTUDIANTES,
                    Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void editar(ActionEvent evento) {
        Estudiante seleccionado = obtenerEstudianteSeleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLRegistroEstudiante.fxml"));
            Parent vista = cargador.load();
            FXMLRegistroEstudianteControlador controlador = cargador.getController();
            controlador.inicializarValores(seleccionado);
            abrirVentana(vista, "SGRACME - Edición de estudiante");
            cargarEstudiantes();
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la edición de estudiante.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void registrarAsistenciaExtemporanea(ActionEvent evento) {
        Estudiante seleccionado = obtenerEstudianteSeleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/sgracme/gui/vista/FXMLRegistroAsistenciaExtemporanea.fxml"));
            Parent vista = cargador.load();
            FXMLRegistroAsistenciaExtemporaneaControlador controlador = cargador.getController();
            controlador.inicializarValores(seleccionado);
            abrirVentana(vista, "SGRACME - Asistencia extemporánea");
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la asistencia extemporánea.",
                    excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    private Estudiante obtenerEstudianteSeleccionado() {
        EstudianteDTO seleccionado = tvEstudiantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA, MENSAJE_SIN_SELECCION,
                    Alert.AlertType.WARNING);
            return null;
        }
        try {
            for (Estudiante estudiante
                    : estudianteDAO.buscarEstudiantesPorMatricula(seleccionado.getMatricula())) {
                if (estudiante.getMatricula().equals(seleccionado.getMatricula())) {
                    return estudiante;
                }
            }
            Utilidades.mostrarAlertaSimple(TITULO_CONSULTA,
                    "No se encontró el estudiante seleccionado.", Alert.AlertType.WARNING);
            return null;
        } catch (RuntimeException excepcion) {
            avisarErrorBaseDatos("Falló la consulta del estudiante seleccionado.", excepcion);
            return null;
        }
    }

    private String formarNombreCompleto(EstudianteDTO estudiante) {
        StringBuilder nombre = new StringBuilder(estudiante.getNombre())
                .append(" ").append(estudiante.getApellidoPaterno());
        if (estudiante.getApellidoMaterno() != null
                && !estudiante.getApellidoMaterno().trim().isEmpty()) {
            nombre.append(" ").append(estudiante.getApellidoMaterno());
        }
        return nombre.toString();
    }

    private String formarNombreTutor(EstudianteDTO estudiante) {
        if (estudiante.getNombreTutor() == null
                || estudiante.getNombreTutor().trim().isEmpty()) {
            return "Sin tutor";
        }
        StringBuilder tutor = new StringBuilder(estudiante.getNombreTutor())
                .append(" ").append(estudiante.getApellidoPaternoTutor());
        if (estudiante.getApellidoMaternoTutor() != null
                && !estudiante.getApellidoMaternoTutor().trim().isEmpty()) {
            tutor.append(" ").append(estudiante.getApellidoMaternoTutor());
        }
        return tutor.toString();
    }

    private boolean esCoordinador() {
        return Sesion.hayUsuarioAutenticado()
                && Rol.NOMBRE_COORDINADOR.equals(
                        Sesion.getUsuarioAutenticado().getNombreRol());
    }

    private void abrirVentana(Parent vista, String titulo) {
        Stage escenario = new Stage();
        escenario.setScene(new Scene(vista));
        escenario.initModality(Modality.APPLICATION_MODAL);
        escenario.setTitle(titulo);
        escenario.showAndWait();
    }

    @FXML
    private void regresar(ActionEvent evento) {
        Stage escenario = (Stage) btnEditar.getScene().getWindow();
        escenario.close();
    }

    private void avisarErrorBaseDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}
