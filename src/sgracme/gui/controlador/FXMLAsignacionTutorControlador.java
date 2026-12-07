package sgracme.gui.controlador;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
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
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import sgracme.dominio.EstudianteDM;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Tutor;
import sgracme.utilidad.Utilidades;

/**
 * Controla la asignación y reasignación de estudiantes a un tutor.
 *
 * @author Alejandro González Lara
 */
public class FXMLAsignacionTutorControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLAsignacionTutorControlador.class.getName());

    private static final String TITULO_ASIGNACION = "Asignar estudiantes a tutor";

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnAsignar;
    @FXML
    private Label lblTutor;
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

    private final EstudianteDM estudianteDM = new EstudianteDM();
    private final Map<Integer, BooleanProperty> selecciones = new HashMap<>();
    private Tutor tutorSeleccionado;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        configurarTabla();
        actualizarCantidadSeleccionados();

        btnCancelar.setOnAction(this::cancelar);
        btnAsignar.setOnAction(this::asignar);
        btnAsignar.setDisable(true);
    }

    private void configurarTabla() {
        tblEstudiantes.setEditable(true);
        colSeleccion.setEditable(true);
        colSeleccion.setSortable(false);
        colMatricula.setEditable(false);
        colNombre.setEditable(false);

        colSeleccion.setCellValueFactory(datos ->
                selecciones.get(datos.getValue().getIdEstudiante()));
        colSeleccion.setCellFactory(CheckBoxTableCell.forTableColumn(colSeleccion));

        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(datos -> {
            Estudiante estudiante = datos.getValue();
            return new ReadOnlyStringWrapper(formarNombreCompleto(
                    estudiante.getNombre(), estudiante.getApellidoPaterno(),
                    estudiante.getApellidoMaterno()));
        });
    }

    public boolean inicializarValores(int idTutor) {
        tutorSeleccionado = estudianteDM.obtenerTutorParaAsignacion(idTutor);
        lblTutor.setText(formarNombreCompleto(tutorSeleccionado.getNombre(),
                tutorSeleccionado.getApellidoPaterno(),
                tutorSeleccionado.getApellidoMaterno()));

        List<Estudiante> disponibles =
                estudianteDM.obtenerEstudiantesDisponiblesParaTutor(idTutor);

        if (disponibles.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                    "No hay estudiantes disponibles para asignar al tutor.",
                    Alert.AlertType.INFORMATION);
            return false;
        }

        selecciones.clear();

        for (Estudiante estudiante : disponibles) {
            BooleanProperty seleccionado = new SimpleBooleanProperty(false);
            seleccionado.addListener((observable, anterior, actual) ->
                    actualizarCantidadSeleccionados());
            selecciones.put(estudiante.getIdEstudiante(), seleccionado);
        }

        tblEstudiantes.setItems(FXCollections.observableArrayList(disponibles));
        actualizarCantidadSeleccionados();
        btnAsignar.setDisable(false);

        return true;
    }

    private List<Estudiante> obtenerEstudiantesSeleccionados() {
        List<Estudiante> seleccionados = new ArrayList<>();

        for (Estudiante estudiante : tblEstudiantes.getItems()) {
            if (selecciones.get(estudiante.getIdEstudiante()).get()) {
                seleccionados.add(estudiante);
            }
        }

        return seleccionados;
    }

    private void actualizarCantidadSeleccionados() {
        int cantidad = obtenerEstudiantesSeleccionados().size();

        lblSeleccionados.setText(cantidad == 1
                ? "1 estudiante seleccionado"
                : cantidad + " estudiantes seleccionados");
    }

    @FXML
    private void asignar(ActionEvent evento) {
        List<Estudiante> seleccionados = obtenerEstudiantesSeleccionados();

        if (seleccionados.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                    "Selecciona al menos un estudiante.", Alert.AlertType.WARNING);
            return;
        }

        try {
            int idTutor = tutorSeleccionado.getIdTutor();

            Map<Integer, Tutor> reasignaciones =
                    estudianteDM.validarAsignacionTutor(idTutor, seleccionados);

            if (!reasignaciones.isEmpty()
                    && !confirmarReasignaciones(seleccionados, reasignaciones)) {
                return;
            }

            if (!confirmarAsignacion(seleccionados)) {
                cancelarOperacion();
                return;
            }

            estudianteDM.asignarEstudiantesATutor(idTutor, seleccionados);

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            cerrarVentana();
            return;

        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Falló la asignación de estudiantes al tutor.", excepcion);

            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo completar la asignación. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);

            cerrarVentana();
            return;
        }

        Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                "Los estudiantes se asignaron correctamente al tutor.",
                Alert.AlertType.INFORMATION);

        cerrarVentana();
    }

    private boolean confirmarReasignaciones(List<Estudiante> seleccionados,
            Map<Integer, Tutor> reasignaciones) {
        StringBuilder detalle = new StringBuilder();

        for (Estudiante estudiante : seleccionados) {
            Tutor tutorAnterior = reasignaciones.get(estudiante.getIdEstudiante());

            if (tutorAnterior != null) {
                detalle.append(formarDetalleEstudiante(estudiante))
                        .append("\nTutor anterior: ")
                        .append(formarNombreCompleto(tutorAnterior.getNombre(),
                                tutorAnterior.getApellidoPaterno(),
                                tutorAnterior.getApellidoMaterno()))
                        .append("\nNuevo tutor: ")
                        .append(lblTutor.getText())
                        .append("\n\n");
            }
        }

        return mostrarConfirmacion("Confirmar reasignación",
                "Los siguientes estudiantes cambiarán de tutor:",
                detalle.toString().trim(), "Aceptar");
    }

    private boolean confirmarAsignacion(List<Estudiante> seleccionados) {
        StringBuilder detalle = new StringBuilder();

        for (Estudiante estudiante : seleccionados) {
            detalle.append(formarDetalleEstudiante(estudiante)).append("\n");
        }

        return mostrarConfirmacion("Confirmar asignación",
                "Tutor: " + lblTutor.getText() + "\nEstudiantes que serán asignados:",
                detalle.toString().trim(), "Confirmar asignación");
    }

    private boolean mostrarConfirmacion(String titulo, String encabezado,
            String detalle, String textoConfirmar) {

        ButtonType confirmar = new ButtonType(textoConfirmar,
                ButtonBar.ButtonData.OK_DONE);

        ButtonType cancelar = new ButtonType("Cancelar",
                ButtonBar.ButtonData.CANCEL_CLOSE);

        TextArea listado = new TextArea(detalle);
        listado.setEditable(false);
        listado.setWrapText(true);
        listado.setPrefRowCount(8);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.initOwner(btnAsignar.getScene().getWindow());
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.getDialogPane().setContent(listado);
        alerta.getButtonTypes().setAll(confirmar, cancelar);

        return alerta.showAndWait()
                .filter(respuesta -> respuesta == confirmar).isPresent();
    }

    private String formarDetalleEstudiante(Estudiante estudiante) {
        return estudiante.getMatricula() + " - "
                + formarNombreCompleto(estudiante.getNombre(),
                        estudiante.getApellidoPaterno(),
                        estudiante.getApellidoMaterno());
    }

    private String formarNombreCompleto(String nombre, String apellidoPaterno,
            String apellidoMaterno) {
        String nombreCompleto = nombre + " " + apellidoPaterno;

        if (apellidoMaterno != null && !apellidoMaterno.trim().isEmpty()) {
            nombreCompleto += " " + apellidoMaterno;
        }

        return nombreCompleto;
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        cancelarOperacion();
    }

    private void cancelarOperacion() {
        Utilidades.mostrarAlertaSimple(TITULO_ASIGNACION,
                "La operación fue cancelada.", Alert.AlertType.INFORMATION);

        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}