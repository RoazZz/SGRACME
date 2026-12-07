package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * FXML Clase controlador
 *
 * @author Alejandro González Lara
 */
public class FXMLConsultaPersonalControlador implements Initializable {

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
    private ComboBox<?> cbRol;
    @FXML
    private Button btnFiltrar;
    @FXML
    private TableView<?> tblPersonal;
    @FXML
    private TableColumn<?, ?> colNumeroPersonal;
    @FXML
    private TableColumn<?, ?> colNombre;
    @FXML
    private TableColumn<?, ?> colCorreo;
    @FXML
    private TableColumn<?, ?> colRol;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
