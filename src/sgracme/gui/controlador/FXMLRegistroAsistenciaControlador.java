package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;
import sgracme.dominio.contrato.IAsistenciaRepositorio;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.pojo.Asistencia;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.modelo.dao.AsistenciaDAO;
import sgracme.modelo.dao.GuardiaDAO;
import sgracme.utilidad.Sesion;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla con la que el estudiante registra su entrada y su salida,
 * validando que la hora actual caiga dentro del horario de su guardia.
 *
 * @author Ignacio Calixto León
 */
public class FXMLRegistroAsistenciaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLRegistroAsistenciaControlador.class.getName());

    private static final String VISTA_MENU_PRINCIPAL = "/sgracme/gui/vista/FXMLMenuPrincipal.fxml";
    private static final String TITULO_MENU_PRINCIPAL = "SGRACME - Menú principal";
    private static final String TITULO_ASISTENCIA = "Registro de asistencia";
    private static final String TITULO_ERROR = "Error";

    private static final String MENSAJE_ERROR_BASE_DATOS =
            "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir el menú principal. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_SIN_GUARDIA =
            "No tienes una guardia activa asignada. Acude con el personal administrativo.";
    private static final String MENSAJE_ASISTENCIA_COMPLETA = "Su asistencia ya fue registrada.";
    private static final String MENSAJE_ANTES_DE_HORA =
            "Aún no puede realizar su registro, por favor espere a la hora permitida.";
    private static final String MENSAJE_FUERA_DE_HORA =
            "Registro fuera del horario permitido. Debe solicitar al personal administrativo "
            + "registrar su asistencia de forma extemporánea.";
    private static final String MENSAJE_ENTRADA_REGISTRADA =
            "Se ha registrado su entrada. No olvide registrar su salida.";
    private static final String MENSAJE_SALIDA_REGISTRADA = "Se ha registrado su salida.";

    private static final String TEXTO_REGISTRAR_ENTRADA = "Registrar entrada";
    private static final String TEXTO_REGISTRAR_SALIDA = "Registrar salida";
    private static final String FORMATO_GUARDIA = "Guardia de hoy: %s";
    private static final String FORMATO_HORARIO = "de %s a %s";
    private static final String SEPARADOR_DE_HORARIOS = ", ";
    private static final String FORMATO_SIN_GUARDIA_HOY = "Hoy no tienes guardia programada.";

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int SEGUNDOS_ENTRE_ACTUALIZACIONES = 1;

    @FXML
    private Label lblNombreEstudiante;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHora;
    @FXML
    private Label lblGuardia;
    @FXML
    private Button btnRegistrar;

    private final IGuardiaRepositorio guardiaDAO = new GuardiaDAO();
    private final IAsistenciaRepositorio asistenciaDAO = new AsistenciaDAO();

    private final List<HorarioGuardia> horariosDeHoy = new ArrayList<>();
    private String tipoPorRegistrar;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        mostrarDatosDelEstudiante();
        iniciarReloj();
        cargarGuardiaDeHoy();
        actualizarBotonDeRegistro();
    }

    @FXML
    private void registrar(ActionEvent evento) {
        LocalTime horaActual = LocalTime.now();
        if (estaDentroDeAlgunHorario(horaActual)) {
            guardarAsistencia(horaActual);
            return;
        }

        // Si todavia no empieza ninguna guardia del dia puede volver luego; si ya
        // terminaron todas, solo le queda pedir el registro extemporaneo.
        String mensaje = faltaParaLaPrimeraGuardia(horaActual)
                ? MENSAJE_ANTES_DE_HORA
                : MENSAJE_FUERA_DE_HORA;
        Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, mensaje, Alert.AlertType.WARNING);
    }

    @FXML
    private void regresar(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_MENU_PRINCIPAL));
            Stage escenario = (Stage) btnRegistrar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(TITULO_MENU_PRINCIPAL);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar el menú principal.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    private void guardarAsistencia(LocalTime horaActual) {
        Asistencia asistencia = new Asistencia();
        asistencia.setFecha(LocalDate.now());
        asistencia.setHora(horaActual);
        asistencia.setTipo(tipoPorRegistrar);
        asistencia.setIdEstudiante(Sesion.getUsuarioAutenticado().getIdEstudiante());

        try {
            asistenciaDAO.registrarAsistencia(asistencia);
            String mensaje = Asistencia.TIPO_ENTRADA.equals(tipoPorRegistrar)
                    ? MENSAJE_ENTRADA_REGISTRADA
                    : MENSAJE_SALIDA_REGISTRADA;
            Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, mensaje,
                    Alert.AlertType.INFORMATION);
            actualizarBotonDeRegistro();
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló el registro de la asistencia.", excepcion);
        }
    }

    private void mostrarDatosDelEstudiante() {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();
        if (usuario != null) {
            lblNombreEstudiante.setText(usuario.getNombreCompleto());
        }
        lblFecha.setText(LocalDate.now().format(FORMATO_FECHA));
        lblHora.setText(LocalTime.now().format(FORMATO_HORA));
    }

    private void iniciarReloj() {
        Timeline reloj = new Timeline(
                new KeyFrame(Duration.seconds(SEGUNDOS_ENTRE_ACTUALIZACIONES),
                        eventoDelReloj -> lblHora.setText(LocalTime.now().format(FORMATO_HORA))));
        reloj.setCycleCount(Timeline.INDEFINITE);
        reloj.play();
    }

    private void cargarGuardiaDeHoy() {
        lblGuardia.setText(FORMATO_SIN_GUARDIA_HOY);
        try {
            List<HorarioGuardia> horarios = guardiaDAO.obtenerHorariosPorEstudiante(
                    Sesion.getUsuarioAutenticado().getIdEstudiante());
            if (horarios.isEmpty()) {
                Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, MENSAJE_SIN_GUARDIA,
                        Alert.AlertType.WARNING);
                return;
            }

            DiaSemana diaDeHoy = obtenerDiaDeHoy();
            for (HorarioGuardia horario : horarios) {
                if (horario.getDiaSemana() == diaDeHoy) {
                    horariosDeHoy.add(horario);
                }
            }
            if (!horariosDeHoy.isEmpty()) {
                lblGuardia.setText(String.format(FORMATO_GUARDIA, armarHorariosDeHoy()));
            }
        } catch (SQLException excepcion) {
            avisarErrorDeBaseDeDatos("Falló la consulta de la guardia del estudiante.", excepcion);
        }
    }

    private String armarHorariosDeHoy() {
        List<String> rangos = new ArrayList<>();
        for (HorarioGuardia horario : horariosDeHoy) {
            rangos.add(String.format(FORMATO_HORARIO,
                    horario.getHoraInicio(), horario.getHoraFin()));
        }
        return String.join(SEPARADOR_DE_HORARIOS, rangos);
    }

    private boolean estaDentroDeAlgunHorario(LocalTime horaActual) {
        for (HorarioGuardia horario : horariosDeHoy) {
            if (!horaActual.isBefore(horario.getHoraInicio())
                    && !horaActual.isAfter(horario.getHoraFin())) {
                return true;
            }
        }
        return false;
    }

    private boolean faltaParaLaPrimeraGuardia(LocalTime horaActual) {
        for (HorarioGuardia horario : horariosDeHoy) {
            if (horaActual.isBefore(horario.getHoraInicio())) {
                return true;
            }
        }
        return false;
    }

    private DiaSemana obtenerDiaDeHoy() {
        // DayOfWeek numera de 1 a 7 empezando en lunes, el mismo orden que DiaSemana.
        int numeroDelDia = LocalDate.now().getDayOfWeek().getValue();
        return DiaSemana.values()[numeroDelDia - 1];
    }
    
    private void actualizarBotonDeRegistro() {
        try {
            List<Asistencia> asistenciasDeHoy =
                    asistenciaDAO.obtenerAsistenciasPorEstudianteYFecha(
                            Sesion.getUsuarioAutenticado().getIdEstudiante(), LocalDate.now());
            boolean hayEntrada = false;
            boolean haySalida = false;
            for (Asistencia asistencia : asistenciasDeHoy) {
                hayEntrada = hayEntrada || asistencia.isEntrada();
                haySalida = haySalida || asistencia.isSalida();
            }

            if (!hayEntrada) {
                tipoPorRegistrar = Asistencia.TIPO_ENTRADA;
                btnRegistrar.setText(TEXTO_REGISTRAR_ENTRADA);
                btnRegistrar.setDisable(false);
                return;
            }
            if (!haySalida) {
                tipoPorRegistrar = Asistencia.TIPO_SALIDA;
                btnRegistrar.setText(TEXTO_REGISTRAR_SALIDA);
                btnRegistrar.setDisable(false);
                return;
            }

            tipoPorRegistrar = null;
            btnRegistrar.setDisable(true);
            Utilidades.mostrarAlertaSimple(TITULO_ASISTENCIA, MENSAJE_ASISTENCIA_COMPLETA,
                    Alert.AlertType.INFORMATION);
        } catch (SQLException excepcion) {
            btnRegistrar.setDisable(true);
            avisarErrorDeBaseDeDatos("Falló la consulta de las asistencias del día.", excepcion);
        }
    }

    private void avisarErrorDeBaseDeDatos(String detalle, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}
