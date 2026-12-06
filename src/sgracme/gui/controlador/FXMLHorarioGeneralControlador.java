package sgracme.gui.controlador;

import java.net.URL;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import sgracme.dominio.HorarioDM;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.pojo.BloqueHorario;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla que muestra al estudiante su horario general, armado con los
 * bloques de sus guardias y de los cursos que está cursando.
 *
 * @author Ignacio Calixto León
 */
public class FXMLHorarioGeneralControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLHorarioGeneralControlador.class.getName());

    private static final String TITULO_HORARIO = "Horario general";
    private static final String TITULO_ERROR = "Error";

    private static final String FORMATO_ESTUDIANTE = "Estudiante: %s";
    private static final String FORMATO_MATRICULA = "Matrícula: %s";

    @FXML
    private Label lblEstudiante;
    @FXML
    private Label lblMatricula;
    @FXML
    private TableView<BloqueHorario> tvHorario;
    @FXML
    private TableColumn<BloqueHorario, BloqueHorario.Dia> colDia;
    @FXML
    private TableColumn<BloqueHorario, LocalTime> colHoraInicio;
    @FXML
    private TableColumn<BloqueHorario, LocalTime> colHoraFin;
    @FXML
    private TableColumn<BloqueHorario, BloqueHorario.Tipo> colTipo;
    @FXML
    private TableColumn<BloqueHorario, String> colActividad;
    @FXML
    private Button btnRegresar;

    private final IEstudianteRepositorio estudianteDAO = new EstudianteDAO();
    private final HorarioDM horarioDM = new HorarioDM();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colDia.setCellValueFactory(new PropertyValueFactory<>("dia"));
        colHoraInicio.setCellValueFactory(new PropertyValueFactory<>("horaInicio"));
        colHoraFin.setCellValueFactory(new PropertyValueFactory<>("horaFin"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colActividad.setCellValueFactory(new PropertyValueFactory<>("actividad"));
        
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();
        if (usuario == null || usuario.getIdEstudiante() == null) {
            REGISTRADOR.log(Level.SEVERE,
                    "Se abrió el horario general sin un estudiante en la sesión.");
            Utilidades.mostrarAlertaSimple(TITULO_ERROR,
                    "No se pudo cargar su horario. Por favor, inicie sesión nuevamente.",
                    Alert.AlertType.ERROR);
            return;
        }
        mostrarDatosDelEstudiante(usuario);
        cargarHorario(usuario.getIdEstudiante());
    }

    @FXML
    private void regresar(ActionEvent evento) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegresar.getScene().getWindow();
        escenario.close();
    }

    private void mostrarDatosDelEstudiante(SesionUsuario usuario) {
        lblEstudiante.setText(String.format(FORMATO_ESTUDIANTE, usuario.getNombreCompleto()));
        try {
            Optional<Estudiante> estudiante =
                    estudianteDAO.obtenerEstudiantePorId(usuario.getIdEstudiante());
            if (estudiante.isPresent()) {
                lblMatricula.setText(
                        String.format(FORMATO_MATRICULA, estudiante.get().getMatricula()));
            }
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta de la matrícula del estudiante.",
                    excepcion);
        }
    }

    private void cargarHorario(int idEstudiante) {
        try {
            List<BloqueHorario> bloques = horarioDM.obtenerHorarioGeneral(idEstudiante);
            tvHorario.setItems(FXCollections.observableArrayList(bloques));

            if (bloques.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_HORARIO,
                        "No se cuenta con un horario general asignado.",
                        Alert.AlertType.INFORMATION);
            } else if (!tieneBloquesDeCursos(bloques)) {
                Utilidades.mostrarAlertaSimple(TITULO_HORARIO, "No tiene cursos asignados.",
                        Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta del horario general.", excepcion);
        }
    }

    private boolean tieneBloquesDeCursos(List<BloqueHorario> bloques) {
        for (BloqueHorario bloque : bloques) {
            if (bloque.getTipo() == BloqueHorario.Tipo.CURSO) {
                return true;
            }
        }
        return false;
    }

    private void avisarErrorDeBaseDeDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR,
                "No se pudo completar la acción. Error al intentar conectar con la base de "
                + "datos. Por favor, inténtelo más tarde.",
                Alert.AlertType.ERROR);
    }
}