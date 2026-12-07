package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author Angel
 */
public class FXMLRegistroPersonalControlador implements Initializable {

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField tfNombre;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private TextField tfApellidoPaterno;
    @FXML
    private Label lblErrorApellidoPaterno;
    @FXML
    private TextField tfApellidoMaterno;
    @FXML
    private Label lblErrorApellidoMaterno;
    @FXML
    private TextField tfNumeroPersonal;
    @FXML
    private Label lblErrorNumeroPersonal;
    @FXML
    private TextField tfCorreo;
    @FXML
    private Label lblErrorCorreo;
    @FXML
    private TextField tfTelefono;
    @FXML
    private Label lblErrorTelefono;
    @FXML
    private TextField tfNombreUsuario;
    @FXML
    private Label lblErrorNombreUsuario;
    @FXML
    private ComboBox<?> cbRol;
    @FXML
    private Label lblErrorRol;
    @FXML
    private Label lblContrasenia;
    @FXML
    private PasswordField pfContrasenia;
    @FXML
    private Label lblErrorContrasenia;
    @FXML
    private Button btnRegistrar;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void cancelar(ActionEvent event) {
    }

    @FXML
    private void registrar(ActionEvent event) {
    }
    
}
