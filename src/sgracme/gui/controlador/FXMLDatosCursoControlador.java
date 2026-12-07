
package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * FXML Clase controlador
 *
 * @author Alejandro González Lara
 */
public class FXMLDatosCursoControlador implements Initializable {

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnModificar;
    @FXML
    private Button btnConcluir;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnRegistrar;
    @FXML
    private HBox filaCodigo;
    @FXML
    private Label lblCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextField txtCreditos;
    @FXML
    private TextField txtLimiteEstudiantes;
    @FXML
    private TextField txtCapacitador;
    @FXML
    private DatePicker dpInicio;
    @FXML
    private DatePicker dpFin;
    @FXML
    private GridPane gridHorario;
    @FXML
    private CheckBox chkLunes;
    @FXML
    private TextField txtInicioLunes;
    @FXML
    private TextField txtFinLunes;
    @FXML
    private CheckBox chkMartes;
    @FXML
    private TextField txtInicioMartes;
    @FXML
    private TextField txtFinMartes;
    @FXML
    private CheckBox chkMiercoles;
    @FXML
    private TextField txtInicioMiercoles;
    @FXML
    private TextField txtFinMiercoles;
    @FXML
    private CheckBox chkJueves;
    @FXML
    private TextField txtInicioJueves;
    @FXML
    private TextField txtFinJueves;
    @FXML
    private CheckBox chkViernes;
    @FXML
    private TextField txtInicioViernes;
    @FXML
    private TextField txtFinViernes;
    @FXML
    private CheckBox chkSabado;
    @FXML
    private TextField txtInicioSabado;
    @FXML
    private TextField txtFinSabado;
    @FXML
    private CheckBox chkDomingo;
    @FXML
    private TextField txtInicioDomingo;
    @FXML
    private TextField txtFinDomingo;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
