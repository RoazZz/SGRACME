package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * FXML Clase controlador
 *
 * @author Alejandro González Lara
 */
public class FXMLAsignacionTutorControlador implements Initializable {

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnAsignar;
    @FXML
    private Label lblTutor;
    @FXML
    private TableView<?> tblEstudiantes;
    @FXML
    private TableColumn<?, ?> colSeleccion;
    @FXML
    private TableColumn<?, ?> colMatricula;
    @FXML
    private TableColumn<?, ?> colNombre;
    @FXML
    private Label lblSeleccionados;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
