package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import sgracme.dominio.EstudianteDM;
import sgracme.dominio.pojo.Tutor;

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

    private final EstudianteDM estudianteDM = new EstudianteDM();
    private Tutor tutorSeleccionado;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        btnCancelar.setOnAction(this::cancelar);
        btnAsignar.setDisable(true);
    }

    public void inicializarValores(int idTutor) {
        tutorSeleccionado = estudianteDM.obtenerTutorParaAsignacion(idTutor);

        String nombreCompleto = tutorSeleccionado.getNombre() + " "
                + tutorSeleccionado.getApellidoPaterno();

        String apellidoMaterno = tutorSeleccionado.getApellidoMaterno();

        if (apellidoMaterno != null && !apellidoMaterno.trim().isEmpty()) {
            nombreCompleto += " " + apellidoMaterno;
        }

        lblTutor.setText(nombreCompleto);
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}