package sgracme.gui.controlador;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import sgracme.dominio.InscripcionDM;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.Estudiante;
import sgracme.modelo.dao.CursoDAO;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.modelo.dao.InscripcionDAO;
import sgracme.utilidad.Utilidades;

/**
 * Controla la asignación de estudiantes a un curso.
 *
 * @author Alejandro González Lara
 */
public class FXMLAsignacionEstudiantesControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLAsignacionEstudiantesControlador.class.getName());

    private static final String TITULO_ASIGNACION = "Asignar estudiantes a curso";

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnAsignar;
    @FXML
    private Label lblCurso;
    @FXML
    private Label lblCupos;
    @FXML
    private TextField txtBusqueda;
    @FXML
    private Button btnBuscar;
    @FXML
    private TableView<Estudiante> tblEstudiantes;
    @FXML
    private TableColumn<Estudiante, Boolean> colSeleccion;
    @FXML
    private TableColumn<Estudiante, String> colMatricula;
    @FXML
    private TableColumn<Estudiante, String> colNombre;
    @FXML
    private Label lblSeleccionados;

    private final InscripcionDM inscripcionDM = new InscripcionDM(
            new CursoDAO(), new EstudianteDAO(), new InscripcionDAO());

    private final Map<Integer, BooleanProperty> selecciones = new HashMap<>();

    private final Map<Integer, Estudiante> estudiantesSeleccionados =
            new LinkedHashMap<>();

    private Curso cursoSeleccionado;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        configurarTabla();
        actualizarCantidadSeleccionados();

        btnBuscar.setOnAction(this::buscar);
        txtBusqueda.setOnAction(this::buscar);
        btnAsignar.setOnAction(this::asignar);
        btnCancelar.setOnAction(this::cancelar);

        btnAsignar.setDisable(true);
        btnBuscar.setDisable(true);
        txtBusqueda.setDisable(true);
    }

    private void configurarTabla() {
        tblEstudiantes.setEditable(true);
        colSeleccion.setEditable(true);
        colSeleccion.setSortable(false);
        colMatricula.setEditable(false);
        colNombre.setEditable(false);

        colSeleccion.setCellValueFactory(datos ->
                selecciones.get(datos.getValue().getIdEstudiante()));

        colSeleccion.setCellFactory(
                CheckBoxTableCell.forTableColumn(colSeleccion));

        colMatricula.setCellValueFactory(
                new PropertyValueFactory<>("matricula"));

        colNombre.setCellValueFactory(datos -> new ReadOnlyStringWrapper(
                formarNombreCompleto(datos.getValue())));
    }

    public boolean inicializarValores(int idCurso) {
        try {
            cursoSeleccionado = inscripcionDM.obtenerCursoParaAsignacion(idCurso);

            int cupos = inscripcionDM.obtenerCuposDisponibles(idCurso);

            List<Estudiante> disponibles =
                    inscripcionDM.obtenerEstudiantesDisponiblesParaCurso(idCurso);

            if (disponibles.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                        "No hay estudiantes disponibles para asignar al curso",
                        Alert.AlertType.INFORMATION);
                return false;
            }

            lblCurso.setText(cursoSeleccionado.getNombre());
            lblCupos.setText(String.valueOf(cupos));

            estudiantesSeleccionados.clear();
            txtBusqueda.clear();

            mostrarEstudiantes(disponibles);

            btnAsignar.setDisable(false);
            btnBuscar.setDisable(false);
            txtBusqueda.setDisable(false);

            return true;

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                    excepcion.getMessage(), Alert.AlertType.WARNING);
            return false;

        } catch (RuntimeException excepcion) {
            mostrarError(excepcion);
            return false;
        }
    }

    private void mostrarEstudiantes(List<Estudiante> estudiantes) {
        selecciones.clear();

        for (Estudiante estudiante : estudiantes) {
            int idEstudiante = estudiante.getIdEstudiante();

            boolean estabaSeleccionado =
                    estudiantesSeleccionados.containsKey(idEstudiante);

            if (estabaSeleccionado) {
                estudiantesSeleccionados.put(idEstudiante, estudiante);
            }

            BooleanProperty seleccionado =
                    new SimpleBooleanProperty(estabaSeleccionado);

            seleccionado.addListener((observable, anterior, actual) -> {
                if (actual) {
                    estudiantesSeleccionados.put(idEstudiante, estudiante);
                } else {
                    estudiantesSeleccionados.remove(idEstudiante);
                }

                actualizarCantidadSeleccionados();
            });

            selecciones.put(idEstudiante, seleccionado);
        }

        tblEstudiantes.setItems(FXCollections.observableArrayList(estudiantes));
        actualizarCantidadSeleccionados();
    }

    private void actualizarCantidadSeleccionados() {
        int cantidad = estudiantesSeleccionados.size();
        int visibles = 0;

        for (Estudiante estudiante : tblEstudiantes.getItems()) {
            if (estudiantesSeleccionados.containsKey(estudiante.getIdEstudiante())) {
                visibles++;
            }
        }

        String mensaje = cantidad == 1
                ? "1 estudiante seleccionado"
                : cantidad + " estudiantes seleccionados";

        if (cantidad > visibles) {
            mensaje += " (" + (cantidad - visibles) + " fuera de la búsqueda)";
        }

        lblSeleccionados.setText(mensaje);
    }

    @FXML
    private void buscar(ActionEvent evento) {
        try {
            List<Estudiante> resultados =
                    inscripcionDM.buscarEstudiantesDisponiblesParaCurso(
                            cursoSeleccionado.getIdCurso(), txtBusqueda.getText());

            mostrarEstudiantes(resultados);

            if (resultados.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                        "No hay resultados que coincidan con la búsqueda",
                        Alert.AlertType.INFORMATION);
            }

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                    excepcion.getMessage(), Alert.AlertType.WARNING);

            cerrarVentana();

        } catch (RuntimeException excepcion) {
            mostrarError(excepcion);
            cerrarVentana();
        }
    }

    @FXML
    private void asignar(ActionEvent evento) {
        List<Integer> idsEstudiantes =
                new ArrayList<>(estudiantesSeleccionados.keySet());

        if (idsEstudiantes.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                    "Selecciona al menos un estudiante.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            int idCurso = cursoSeleccionado.getIdCurso();

            inscripcionDM.validarAsignacion(idCurso, idsEstudiantes);

            if (!confirmarAsignacion()) {
                confirmarCancelacion();
                return;
            }

            inscripcionDM.asignarEstudiantesACurso(idCurso, idsEstudiantes);

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                    excepcion.getMessage(), Alert.AlertType.WARNING);
            return;

        } catch (RuntimeException excepcion) {
            mostrarError(excepcion);
            cerrarVentana();
            return;
        }

        Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                "Los estudiantes se asignaron correctamente al curso.",
                Alert.AlertType.INFORMATION);

        cerrarVentana();
    }

    private boolean confirmarAsignacion() {
        StringBuilder detalle = new StringBuilder();

        for (Estudiante estudiante : estudiantesSeleccionados.values()) {
            detalle.append(estudiante.getMatricula())
                    .append(" - ")
                    .append(formarNombreCompleto(estudiante))
                    .append("\n");
        }

        TextArea listado = new TextArea(detalle.toString().trim());
        listado.setEditable(false);
        listado.setWrapText(true);
        listado.setPrefRowCount(8);

        ButtonType confirmar = new ButtonType("Confirmar",
                ButtonBar.ButtonData.OK_DONE);

        ButtonType cancelar = new ButtonType("Cancelar",
                ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.initOwner(btnAsignar.getScene().getWindow());
        alerta.setTitle("Confirmar asignación");
        alerta.setHeaderText("Curso: " + cursoSeleccionado.getNombre()
                + "\nEstudiantes que serán asignados:");

        alerta.getDialogPane().setContent(listado);
        alerta.getButtonTypes().setAll(confirmar, cancelar);

        return alerta.showAndWait()
                .filter(respuesta -> respuesta == confirmar).isPresent();
    }

    private String formarNombreCompleto(Estudiante estudiante) {
        String nombreCompleto = estudiante.getNombre() + " "
                + estudiante.getApellidoPaterno();

        String apellidoMaterno = estudiante.getApellidoMaterno();

        if (apellidoMaterno != null && !apellidoMaterno.trim().isEmpty()) {
            nombreCompleto += " " + apellidoMaterno;
        }

        return nombreCompleto;
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        confirmarCancelacion();
    }

    private void confirmarCancelacion() {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_ASIGNACION,
                "¿Está seguro de que desea cancelar la operación?")) {
            cerrarVentana();
        }
    }

    private void mostrarError(RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE,
                "Falló la asignación de estudiantes al curso.", excepcion);

        Utilidades.mostrarAlertaSimple("Error",
                "No se pudo completar la operación. Por favor, inténtelo más tarde.",
                Alert.AlertType.ERROR);
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}