package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * FXML Clase controlador
 *
 * @author Alejandro González Lara
 */
public class FXMLDatosAreaClinicaControlador implements Initializable {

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

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
