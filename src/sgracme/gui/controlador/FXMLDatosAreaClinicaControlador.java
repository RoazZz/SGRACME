package sgracme.gui.controlador;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sgracme.dominio.AreaClinicaDM;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.modelo.dao.AreaClinicaDAO;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla de registro de áreas clínicas, la captura de sus datos
 * y la confirmación del registro mediante el dominio.
 *
 * @author Alejandro González Lara
 */
public class FXMLDatosAreaClinicaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLDatosAreaClinicaControlador.class.getName());
    private static final String TITULO_REGISTRO = "Registrar área clínica";

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnEliminarArea;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnRegistrar;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextField txtLimiteEstudiantes;

    private final AreaClinicaDM areaClinicaDM = new AreaClinicaDM(new AreaClinicaDAO());

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        btnRegistrar.setOnAction(this::registrar);
        btnCancelar.setOnAction(this::cancelar);
    }

    @FXML
    private void registrar(ActionEvent evento) {
        try {
            AreaClinica areaClinica = armarAreaClinica();
            areaClinicaDM.validarDatosAreaClinica(areaClinica);

            if (!confirmarRegistro()) {
                return;
            }

            areaClinicaDM.registrarAreaClinica(areaClinica);
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO,
                    "El área clínica se registró con éxito.", Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO,
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló el registro del área clínica.", excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo completar el registro. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private AreaClinica armarAreaClinica() {
        int limite;
        try {
            limite = Integer.parseInt(txtLimiteEstudiantes.getText().trim());
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException("Ingresa un límite de estudiantes entero.");
        }

        AreaClinica areaClinica = new AreaClinica();
        areaClinica.setNombre(txtNombre.getText());
        areaClinica.setDescripcion(txtDescripcion.getText());
        areaClinica.setLimiteEstudiantes(limite);
        return areaClinica;
    }

    private boolean confirmarRegistro() {
        ButtonType confirmar = new ButtonType("Confirmar registro", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea registrar el área clínica?", confirmar, cancelar);
        alerta.initOwner(btnRegistrar.getScene().getWindow());
        alerta.setTitle(TITULO_REGISTRO);
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == confirmar;
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_REGISTRO,
                "¿Está seguro de que desea cancelar la operación?")) {
            cerrarVentana();
        }
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegistrar.getScene().getWindow();
        escenario.close();
    }
}
