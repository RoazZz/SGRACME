package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;
import sgracme.dominio.AreaClinicaDM;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.modelo.dao.AreaClinicaDAO;
import sgracme.utilidad.Utilidades;

/**
 * Muestra los datos en la interfaz FXMLEdicionAreaClinica
 *
 * @author Alejandro González Lara
 */

public class FXMLEdicionAreaClinicaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLEdicionAreaClinicaControlador.class.getName());
    private static final String TITULO_EDICION = "Editar área clínica";
    private static final String MENSAJE_CAMPOS_VACIOS = "faltan campos por llenar";
    private static final String MENSAJE_LIMITE_INVALIDO =
            "El límite de estudiantes debe ser un número entero.";
    private static final String MENSAJE_EXITO = "El área clínica se actualizó con éxito";
    private static final String MENSAJE_DUPLICADA =
            "El nombre del Area clínica ya existe, ingrese otro nombre por favor";
    private static final String MENSAJE_CANCELAR = "¿Está seguro que desea cancelar? "
            + "Si sale, los datos no se actualizarán.";
    private static final String MENSAJE_INACTIVAR = "Advertencia: está a punto de eliminar el "
            + "área clínica seleccionada, si lo hace, el área ya no aparecerá en el sistema, "
            + "sin embargo sus datos se conservarán. ¿Está seguro de continuar?";
    private static final String MENSAJE_AREA_ELIMINADA = "El área clínica ha sido eliminado";
    private static final String MENSAJE_ESTUDIANTES_ASIGNADOS =
            "El área no se puede eliminar porque tiene estudiantes asignados";
    private static final String MENSAJE_ERROR_BASE_DATOS = "Error al intentar conectar con la "
            + "base de datos. Por favor, inténtelo más tarde.";

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextField txtLimiteEstudiantes;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnEliminarArea;

    private final AreaClinicaDM areaClinicaDM = new AreaClinicaDM(new AreaClinicaDAO());
    private AreaClinica areaEnEdicion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        txtLimiteEstudiantes.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().matches("[0-9]{0,9}") ? cambio : null));
        btnGuardar.setOnAction(this::guardar);
        btnCancelar.setOnAction(this::cancelar);
        btnEliminarArea.setOnAction(this::eliminarArea);
    }

    public boolean inicializarValores(int idAreaClinica) {
        try {
            areaEnEdicion = areaClinicaDM.consultarAreaClinicaPorId(idAreaClinica);
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            return false;
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la consulta del área clínica.", excepcion);
            return false;
        }

        txtNombre.setText(areaEnEdicion.getNombre());
        txtDescripcion.setText(areaEnEdicion.getDescripcion());
        txtLimiteEstudiantes.setText(String.valueOf(areaEnEdicion.getLimiteEstudiantes()));
        return true;
    }

    @FXML
    private void guardar(ActionEvent evento) {
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        String limiteTexto = txtLimiteEstudiantes.getText() == null
                ? "" : txtLimiteEstudiantes.getText().trim();

        if (nombre.isEmpty() || descripcion.isEmpty() || limiteTexto.isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_CAMPOS_VACIOS,
                    Alert.AlertType.WARNING);
            return;
        }

        int limite;
        try {
            limite = Integer.parseInt(limiteTexto);
        } catch (NumberFormatException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_LIMITE_INVALIDO,
                    Alert.AlertType.WARNING);
            return;
        }

        AreaClinica datos = new AreaClinica(areaEnEdicion.getIdAreaClinica(),
                nombre, descripcion, limite, areaEnEdicion.getEstado());

        try {
            if (areaClinicaDM.editarAreaClinica(datos, areaEnEdicion.getLimiteEstudiantes()) == 0) {
                Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_DUPLICADA,
                        Alert.AlertType.WARNING);
                return;
            }
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_EXITO,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la actualización del área clínica.", excepcion);
            regresar();
        }
    }

    @FXML
    private void eliminarArea(ActionEvent evento) {
        if (!Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION, MENSAJE_INACTIVAR)) {
            return;
        }

        try {
            if (areaClinicaDM.inactivarAreaClinica(areaEnEdicion.getIdAreaClinica()) == 0) {
                Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_ESTUDIANTES_ASIGNADOS,
                        Alert.AlertType.WARNING);
                return;
            }
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_AREA_ELIMINADA,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la inactivación del área clínica.", excepcion);
            regresar();
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION, MENSAJE_CANCELAR)) {
            regresar();
        }
    }

    private void regresar() {
        Stage escenario = (Stage) btnGuardar.getScene().getWindow();
        escenario.close();
    }

    private void avisarErrorDeBaseDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}