package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.contrato.IHorarioCursoRepositorio;
import sgracme.dominio.contrato.IInscripcionRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.BloqueHorario;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.dominio.pojo.Inscripcion;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.modelo.dao.CursoDAO;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.modelo.dao.GuardiaDAO;
import sgracme.modelo.dao.HorarioCursoDAO;
import sgracme.modelo.dao.InscripcionDAO;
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

    private static final String VISTA_MENU_PRINCIPAL = "/sgracme/gui/vista/FXMLMenuPrincipal.fxml";
    private static final String TITULO_MENU_PRINCIPAL = "SGRACME - Menú principal";
    private static final String TITULO_HORARIO = "Horario general";
    private static final String TITULO_ERROR = "Error";

    private static final String ESTADO_CURSANDO = "cursando";

    private static final String FORMATO_ESTUDIANTE = "Estudiante: %s";
    private static final String FORMATO_MATRICULA = "Matrícula: %s";

    private static final String MENSAJE_ERROR_BASE_DATOS =
            "No se pudo completar la acción. Error al intentar conectar con la base de datos. "
            + "Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la siguiente pantalla. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_SIN_HORARIO =
            "No se cuenta con un horario general asignado.";
    private static final String MENSAJE_SIN_CURSOS = "No tiene cursos asignados.";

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
    private final IGuardiaRepositorio guardiaDAO = new GuardiaDAO();
    private final IInscripcionRepositorio inscripcionDAO = new InscripcionDAO();
    private final ICursoRepositorio cursoDAO = new CursoDAO();
    private final IHorarioCursoRepositorio horarioCursoDAO = new HorarioCursoDAO();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colDia.setCellValueFactory(new PropertyValueFactory<>("dia"));
        colHoraInicio.setCellValueFactory(new PropertyValueFactory<>("horaInicio"));
        colHoraFin.setCellValueFactory(new PropertyValueFactory<>("horaFin"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colActividad.setCellValueFactory(new PropertyValueFactory<>("actividad"));

        SesionUsuario usuario = Sesion.getUsuarioAutenticado();
        if (usuario == null || usuario.getIdEstudiante() == null) {
            return;
        }
        mostrarDatosDelEstudiante(usuario);
        cargarHorario(usuario.getIdEstudiante());
    }

    @FXML
    private void regresar(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_MENU_PRINCIPAL));
            Stage escenario = (Stage) btnRegresar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_MENU_PRINCIPAL);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar el menú principal.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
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
            List<BloqueHorario> bloquesDeCursos = armarBloquesDeCursos(idEstudiante);
            List<BloqueHorario> bloques = new ArrayList<>(armarBloquesDeGuardias(idEstudiante));
            bloques.addAll(bloquesDeCursos);
            bloques.sort(Comparator.comparing(BloqueHorario::getDia)
                    .thenComparing(BloqueHorario::getHoraInicio));
            tvHorario.setItems(FXCollections.observableArrayList(bloques));

            if (bloques.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_HORARIO, MENSAJE_SIN_HORARIO,
                        Alert.AlertType.INFORMATION);
            } else if (bloquesDeCursos.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_HORARIO, MENSAJE_SIN_CURSOS,
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta de los cursos del horario.", excepcion);
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta del horario general.", excepcion);
        }
    }

    private List<BloqueHorario> armarBloquesDeGuardias(int idEstudiante) {
        Map<Integer, String> tiposPorGuardia = new HashMap<>();
        for (Guardia guardia : guardiaDAO.obtenerGuardiasPorEstudiante(idEstudiante)) {
            tiposPorGuardia.put(guardia.getIdGuardia(), guardia.getTipo());
        }

        List<BloqueHorario> bloques = new ArrayList<>();
        for (HorarioGuardia horario : guardiaDAO.obtenerHorariosPorEstudiante(idEstudiante)) {
            bloques.add(new BloqueHorario(
                    BloqueHorario.Dia.valueOf(horario.getDiaSemana().name()),
                    horario.getHoraInicio(),
                    horario.getHoraFin(),
                    BloqueHorario.Tipo.GUARDIA,
                    tiposPorGuardia.get(horario.getIdGuardia())));
        }
        return bloques;
    }

    private List<BloqueHorario> armarBloquesDeCursos(int idEstudiante) throws SQLException {
        List<BloqueHorario> bloques = new ArrayList<>();
        List<Inscripcion> inscripciones =
                inscripcionDAO.obtenerInscripcionesPorEstudiante(idEstudiante);

        for (Inscripcion inscripcion : inscripciones) {
            // Una inscripción concluida o un curso inactivo siguen registrados, pero ya no
            // obligan al estudiante a presentarse, así que no forman parte de su horario.
            if (!ESTADO_CURSANDO.equals(inscripcion.getEstado())) {
                continue;
            }
            Optional<Curso> curso = cursoDAO.obtenerCursoPorId(inscripcion.getIdCurso());
            if (!curso.isPresent() || curso.get().getEstado() != Estado.ACTIVO) {
                continue;
            }
            bloques.addAll(armarBloquesDelCurso(curso.get()));
        }
        return bloques;
    }

    private List<BloqueHorario> armarBloquesDelCurso(Curso curso) throws SQLException {
        List<BloqueHorario> bloques = new ArrayList<>();
        for (HorarioCurso horario : horarioCursoDAO.obtenerHorariosPorCurso(curso.getIdCurso())) {
            bloques.add(new BloqueHorario(
                    BloqueHorario.Dia.valueOf(horario.getDiaSemana().name()),
                    horario.getHoraInicio(),
                    horario.getHoraFin(),
                    BloqueHorario.Tipo.CURSO,
                    curso.getNombre()));
        }
        return bloques;
    }

    private void avisarErrorDeBaseDeDatos(String detalle, Exception excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}