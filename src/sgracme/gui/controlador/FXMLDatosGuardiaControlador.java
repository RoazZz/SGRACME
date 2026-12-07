package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * FXML Clase controlador
 *
 * @author Alejandro González Lara
 */
public class FXMLDatosGuardiaControlador implements Initializable {

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnEliminarGuardia;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnRegistrar;
    @FXML
    private TextField txtTipo;
    @FXML
    private DatePicker dpInicio;
    @FXML
    private DatePicker dpFin;
    @FXML
    private ComboBox<?> cbDiaSemana;
    @FXML
    private TextField txtHoraEntrada;
    @FXML
    private TextField txtHoraSalida;
    @FXML
    private Button btnAgregarHorario;
    @FXML
    private Button btnModificarHorario;
    @FXML
    private TableView<?> tblHorarios;
    @FXML
    private TableColumn<?, ?> colDiaSemana;
    @FXML
    private TableColumn<?, ?> colHoraEntrada;
    @FXML
    private TableColumn<?, ?> colHoraSalida;
    @FXML
    private Button btnQuitarHorario;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
