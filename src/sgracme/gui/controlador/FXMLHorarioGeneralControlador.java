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
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import sgracme.dominio.HorarioDM;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.dto.HorarioGeneralDTO;
import sgracme.dominio.pojo.BloqueHorario;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla que muestra al estudiante su horario general en una
 * cuadrícula semanal, con los bloques de sus guardias y de sus cursos y el
 * horario de su residencia en el encabezado de cada día.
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
    private static final String FORMATO_HORA_DE_LA_FILA = "%02d:00";
    private static final String FORMATO_RANGO_DE_RESIDENCIA = "%s%n%s - %s";
    private static final String FORMATO_ACTIVIDAD = "%s: %s%n%s - %s";

    private static final int COLUMNA_DE_LAS_HORAS = 0;
    private static final int FILA_DE_LOS_ENCABEZADOS = 0;
    private static final double ALTURA_DE_LA_FILA = 46.0;

    @FXML
    private Label lblEstudiante;
    @FXML
    private Label lblMatricula;
    @FXML
    private GridPane gpHorario;
    @FXML
    private Button btnRegresar;

    private final IEstudianteRepositorio estudianteDAO = new EstudianteDAO();
    private final HorarioDM horarioDM = new HorarioDM();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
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
            HorarioGeneralDTO horario = horarioDM.obtenerHorarioGeneral(idEstudiante);

            if (horario.getBloques().isEmpty() && horario.getHorariosDeResidencia().isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_HORARIO,
                        "No se cuenta con un horario general asignado",
                        Alert.AlertType.INFORMATION);
                return;
            }

            avisarLoQueNoTieneAsignado(horario);
            dibujarCuadricula(horario);
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta del horario general.", excepcion);
        }
    }

    private void avisarLoQueNoTieneAsignado(HorarioGeneralDTO horario) {
        if (!tieneBloquesDeTipo(horario, BloqueHorario.Tipo.CURSO)) {
            Utilidades.mostrarAlertaSimple(TITULO_HORARIO, "No tiene cursos asignados",
                    Alert.AlertType.INFORMATION);
        }
        if (!tieneBloquesDeTipo(horario, BloqueHorario.Tipo.GUARDIA)) {
            Utilidades.mostrarAlertaSimple(TITULO_HORARIO, "No tiene una guardia asignada",
                    Alert.AlertType.INFORMATION);
        }
        if (horario.getHorariosDeResidencia().isEmpty()) {
            Utilidades.mostrarAlertaSimple(TITULO_HORARIO, "No tiene una residencia asignada",
                    Alert.AlertType.INFORMATION);
        }
    }

    private boolean tieneBloquesDeTipo(HorarioGeneralDTO horario, BloqueHorario.Tipo tipo) {
        for (BloqueHorario bloque : horario.getBloques()) {
            if (bloque.getTipo() == tipo) {
                return true;
            }
        }
        return false;
    }

    private void dibujarCuadricula(HorarioGeneralDTO horario) {
        gpHorario.getChildren().clear();
        gpHorario.add(crearCelda("Hora"), COLUMNA_DE_LAS_HORAS, FILA_DE_LOS_ENCABEZADOS);

        for (BloqueHorario.Dia dia : BloqueHorario.Dia.values()) {
            gpHorario.add(crearCelda(describirEncabezadoDelDia(horario, dia)),
                    dia.ordinal() + 1, FILA_DE_LOS_ENCABEZADOS);
        }

        int fila = 1;
        for (int hora = horario.getHoraInicial(); hora < horario.getHoraFinal(); hora++) {
            gpHorario.add(crearCelda(String.format(FORMATO_HORA_DE_LA_FILA, hora)),
                    COLUMNA_DE_LAS_HORAS, fila);
            for (BloqueHorario.Dia dia : BloqueHorario.Dia.values()) {
                gpHorario.add(crearCelda(describirActividades(horario, dia, hora)),
                        dia.ordinal() + 1, fila);
            }
            fila++;
        }
    }

    private Label crearCelda(String texto) {
        Label celda = new Label(texto);
        celda.setWrapText(true);
        celda.setMaxWidth(Double.MAX_VALUE);
        celda.setMinHeight(ALTURA_DE_LA_FILA);
        return celda;
    }

    private String describirEncabezadoDelDia(HorarioGeneralDTO horario, BloqueHorario.Dia dia) {
        HorarioResidencia residencia = buscarResidenciaDelDia(horario, dia);
        if (residencia == null) {
            return dia.toString();
        }
        return String.format(FORMATO_RANGO_DE_RESIDENCIA, dia, residencia.getHoraEntrada(),
                residencia.getHoraSalida());
    }

    private HorarioResidencia buscarResidenciaDelDia(HorarioGeneralDTO horario,
            BloqueHorario.Dia dia) {
        for (HorarioResidencia residencia : horario.getHorariosDeResidencia()) {
            if (residencia.getDiaSemana().name().equals(dia.name())) {
                return residencia;
            }
        }
        return null;
    }

    private String describirActividades(HorarioGeneralDTO horario, BloqueHorario.Dia dia,
            int hora) {
        StringBuilder descripcion = new StringBuilder();
        for (BloqueHorario bloque : horario.getBloques()) {
            if (bloque.getDia() != dia || !bloque.ocupaLaHora(hora)) {
                continue;
            }
            if (descripcion.length() > 0) {
                descripcion.append(System.lineSeparator());
            }
            descripcion.append(String.format(FORMATO_ACTIVIDAD, bloque.getTipo(),
                    bloque.getActividad(), bloque.getHoraInicio(), bloque.getHoraFin()));
        }
        return descripcion.toString();
    }

    private void avisarErrorDeBaseDeDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR,
                "No se pudo completar la acción. Error al intentar conectar con la base de "
                + "datos. Por favor, inténtelo más tarde.",
                Alert.AlertType.ERROR);
    }
}