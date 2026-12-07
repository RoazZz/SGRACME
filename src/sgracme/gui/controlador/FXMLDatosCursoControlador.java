package sgracme.gui.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;
import sgracme.dominio.CursoDM;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.contrato.IHorarioCursoRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.modelo.dao.CursoDAO;
import sgracme.modelo.dao.HorarioCursoDAO;
import sgracme.utilidad.FechaHoraSistema;
import sgracme.utilidad.Utilidades;

/**
 * Controla el formulario compartido para registrar, editar y concluir cursos,
 * incluida la captura de su horario semanal.
 *
 * @author Alejandro González Lara
 */
public class FXMLDatosCursoControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLDatosCursoControlador.class.getName());
    private static final String TITULO_REGISTRO = "Registrar curso";
    private static final String TITULO_EDICION = "Editar curso";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm[:ss]").withResolverStyle(ResolverStyle.STRICT);

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnModificar;
    @FXML
    private Button btnConcluir;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnRegistrar;
    @FXML
    private HBox filaCodigo;
    @FXML
    private Label lblCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextField txtCreditos;
    @FXML
    private TextField txtLimiteEstudiantes;
    @FXML
    private TextField txtCapacitador;
    @FXML
    private DatePicker dpInicio;
    @FXML
    private DatePicker dpFin;
    @FXML
    private GridPane gridHorario;
    @FXML
    private CheckBox chkLunes;
    @FXML
    private TextField txtInicioLunes;
    @FXML
    private TextField txtFinLunes;
    @FXML
    private CheckBox chkMartes;
    @FXML
    private TextField txtInicioMartes;
    @FXML
    private TextField txtFinMartes;
    @FXML
    private CheckBox chkMiercoles;
    @FXML
    private TextField txtInicioMiercoles;
    @FXML
    private TextField txtFinMiercoles;
    @FXML
    private CheckBox chkJueves;
    @FXML
    private TextField txtInicioJueves;
    @FXML
    private TextField txtFinJueves;
    @FXML
    private CheckBox chkViernes;
    @FXML
    private TextField txtInicioViernes;
    @FXML
    private TextField txtFinViernes;
    @FXML
    private CheckBox chkSabado;
    @FXML
    private TextField txtInicioSabado;
    @FXML
    private TextField txtFinSabado;
    @FXML
    private CheckBox chkDomingo;
    @FXML
    private TextField txtInicioDomingo;
    @FXML
    private TextField txtFinDomingo;

    private final ICursoRepositorio cursoRepositorio = new CursoDAO();
    private final IHorarioCursoRepositorio horarioRepositorio = new HorarioCursoDAO();
    private final CursoDM cursoDM = new CursoDM(cursoRepositorio);

    private Curso cursoEnEdicion;
    private List<HorarioCurso> horariosGuardados;
    private CheckBox[] casillasDias;
    private TextField[] camposInicio;
    private TextField[] camposFin;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        dpInicio.setConverter(new LocalDateStringConverter(FORMATO_FECHA, FORMATO_FECHA));
        dpFin.setConverter(new LocalDateStringConverter(FORMATO_FECHA, FORMATO_FECHA));
        dpInicio.setPromptText("dd/MM/aaaa");
        dpFin.setPromptText("dd/MM/aaaa");

        // El orden de los controles coincide con el de la enumeración DiaSemana.
        casillasDias = new CheckBox[]{chkLunes, chkMartes, chkMiercoles, chkJueves,
            chkViernes, chkSabado, chkDomingo};
        camposInicio = new TextField[]{txtInicioLunes, txtInicioMartes, txtInicioMiercoles,
            txtInicioJueves, txtInicioViernes, txtInicioSabado, txtInicioDomingo};
        camposFin = new TextField[]{txtFinLunes, txtFinMartes, txtFinMiercoles,
            txtFinJueves, txtFinViernes, txtFinSabado, txtFinDomingo};

        btnRegistrar.setOnAction(this::registrar);
        btnCancelar.setOnAction(this::cancelar);
        btnModificar.setOnAction(this::modificar);
        btnGuardar.setOnAction(this::guardar);
        btnConcluir.setOnAction(this::concluir);
    }

    public boolean inicializarValores(Curso cursoSeleccionado) {
        lblTitulo.setText(TITULO_EDICION);
        mostrar(btnRegistrar, false);
        mostrar(btnModificar, false);
        mostrar(btnGuardar, false);
        mostrar(btnConcluir, false);
        habilitarCampos(false, false);

        if (cursoSeleccionado == null) {
            mostrarAdvertencia("Selecciona un curso para editar.");
            return false;
        }

        try {
            Optional<Curso> encontrado =
                    cursoRepositorio.obtenerCursoPorId(cursoSeleccionado.getIdCurso());
            if (!encontrado.isPresent() || encontrado.get().getEstado() != Estado.ACTIVO) {
                mostrarAdvertencia("El curso ya no está disponible para su edición.");
                return false;
            }

            cursoEnEdicion = encontrado.get();
            horariosGuardados = horarioRepositorio.obtenerHorariosPorCurso(
                    cursoEnEdicion.getIdCurso());
            cargarDatos();
            mostrar(filaCodigo, true);
            mostrar(btnModificar, true);
            mostrar(btnConcluir, true);
            return true;
        } catch (RuntimeException excepcion) {
            mostrarError("Error al consultar el curso y sus horarios.", excepcion);
            return false;
        }
    }

    private void cargarDatos() {
        lblCodigo.setText(cursoEnEdicion.getCodigo());
        txtNombre.setText(cursoEnEdicion.getNombre());
        txtDescripcion.setText(cursoEnEdicion.getDescripcion());
        txtCreditos.setText(String.valueOf(cursoEnEdicion.getCreditos()));
        txtLimiteEstudiantes.setText(String.valueOf(cursoEnEdicion.getLimiteEstudiantes()));
        txtCapacitador.setText(cursoEnEdicion.getCapacitador());
        dpInicio.setValue(cursoEnEdicion.getFechaInicio());
        dpFin.setValue(cursoEnEdicion.getFechaFin());

        for (int i = 0; i < casillasDias.length; i++) {
            casillasDias[i].setSelected(false);
            camposInicio[i].clear();
            camposFin[i].clear();
        }
        for (HorarioCurso horario : horariosGuardados) {
            int posicion = horario.getDiaSemana().ordinal();
            casillasDias[posicion].setSelected(true);
            camposInicio[posicion].setText(horario.getHoraInicio().toString());
            camposFin[posicion].setText(horario.getHoraFin().toString());
        }
    }

    @FXML
    private void modificar(ActionEvent evento) {
        boolean iniciado = cursoDM.haIniciadoCurso(cursoEnEdicion, horariosGuardados);
        habilitarCampos(true, !iniciado);
        mostrar(btnModificar, false);
        mostrar(btnConcluir, false);
        mostrar(btnGuardar, true);
    }

    private void habilitarCampos(boolean datos, boolean calendario) {
        txtNombre.setDisable(!datos);
        txtDescripcion.setDisable(!datos);
        txtCreditos.setDisable(!datos);
        txtCapacitador.setDisable(!datos);
        txtLimiteEstudiantes.setDisable(!calendario);
        dpInicio.setDisable(!calendario);
        dpFin.setDisable(!calendario);
        gridHorario.setDisable(!calendario);
    }

    private void mostrar(Node control, boolean visible) {
        control.setVisible(visible);
        control.setManaged(visible);
    }

    @FXML
    private void registrar(ActionEvent evento) {
        try {
            Curso curso = armarCurso();
            List<HorarioCurso> horarios = armarHorarios(curso.getIdCurso());
            cursoDM.validarDatosCurso(curso, horarios);
            if (!confirmar("¿Desea registrar el siguiente curso?\n\n"
                    + generarResumen(curso, horarios), "Confirmar registro")) {
                return;
            }

            cursoDM.registrarCursoConHorarios(curso, horarios);
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO,
                    "El curso se registró correctamente.", Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            mostrarAdvertencia(excepcion.getMessage());
        } catch (RuntimeException excepcion) {
            mostrarError("Error al registrar el curso y sus horarios.", excepcion);
            cerrarVentana();
        }
    }

    @FXML
    private void guardar(ActionEvent evento) {
        try {
            Curso curso = armarCurso();
            List<HorarioCurso> horarios = armarHorarios(curso.getIdCurso());
            cursoDM.validarDatosCurso(curso, horarios);
            if (!confirmar("¿Desea guardar los cambios del curso "
                    + curso.getNombre() + "?", "Confirmar cambios")) {
                return;
            }

            if (!cursoDM.editarCursoConHorarios(curso, horarios)) {
                mostrarAdvertencia("El curso ya no está disponible para su edición.");
                cerrarVentana();
                return;
            }

            Utilidades.mostrarAlertaSimple(TITULO_EDICION,
                    "Los datos del curso se actualizaron correctamente.",
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            mostrarAdvertencia(excepcion.getMessage());
        } catch (RuntimeException excepcion) {
            mostrarError("Error al actualizar el curso y sus horarios.", excepcion);
            cerrarVentana();
        }
    }

    @FXML
    private void concluir(ActionEvent evento) {
        try {
            if (!cursoDM.puedeConcluirCurso(cursoEnEdicion, FechaHoraSistema.hoy())) {
                mostrarAdvertencia("No es posible concluir el curso hasta el día siguiente "
                        + "a su fecha de finalización.");
                return;
            }

            if (!confirmar("¿Desea concluir el curso " + cursoEnEdicion.getNombre() + "?",
                    "Confirmar conclusión")) {
                return;
            }

            if (!cursoDM.concluirCurso(cursoEnEdicion.getIdCurso(), FechaHoraSistema.hoy())) {
                mostrarAdvertencia("El curso ya no está disponible para su conclusión.");
                cerrarVentana();
                return;
            }

            Utilidades.mostrarAlertaSimple(TITULO_EDICION,
                    "El curso se concluyó correctamente.", Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            mostrarAdvertencia(excepcion.getMessage());
        } catch (RuntimeException excepcion) {
            mostrarError("Error al concluir el curso.", excepcion);
            cerrarVentana();
        }
    }

    private Curso armarCurso() {
        Curso curso = new Curso();
        if (cursoEnEdicion != null) {
            curso.setIdCurso(cursoEnEdicion.getIdCurso());
            curso.setCodigo(cursoEnEdicion.getCodigo());
            curso.setEstado(cursoEnEdicion.getEstado());
        }
        curso.setNombre(txtNombre.getText().trim());
        curso.setDescripcion(txtDescripcion.getText().trim());
        curso.setCreditos(leerEntero(txtCreditos, "créditos"));
        curso.setLimiteEstudiantes(leerEntero(txtLimiteEstudiantes, "límite de estudiantes"));
        curso.setCapacitador(txtCapacitador.getText().trim());
        curso.setFechaInicio(leerFecha(dpInicio, "inicio"));
        curso.setFechaFin(leerFecha(dpFin, "finalización"));
        return curso;
    }

    private List<HorarioCurso> armarHorarios(int idCurso) {
        List<HorarioCurso> horarios = new ArrayList<>();
        for (DiaSemana dia : DiaSemana.values()) {
            int posicion = dia.ordinal();
            if (casillasDias[posicion].isSelected()) {
                String textoDia = casillasDias[posicion].getText();
                LocalTime inicio = leerHora(camposInicio[posicion], textoDia, "inicio");
                LocalTime fin = leerHora(camposFin[posicion], textoDia, "fin");
                horarios.add(new HorarioCurso(0, dia, inicio, fin, idCurso));
            }
        }
        return horarios;
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException("Ingresa un número entero en el campo "
                    + nombreCampo + ".");
        }
    }

    private LocalDate leerFecha(DatePicker campo, String tipoFecha) {
        String texto = campo.getEditor().getText().trim();
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return campo.getConverter().fromString(texto);
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("Ingresa una fecha de " + tipoFecha + " válida.");
        }
    }

    private LocalTime leerHora(TextField campo, String dia, String tipoHora) {
        try {
            return LocalTime.parse(campo.getText().trim(), FORMATO_HORA);
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("Ingresa una hora de " + tipoHora
                    + " válida para " + dia + " en formato HH:mm.");
        }
    }

    private String generarResumen(Curso curso, List<HorarioCurso> horarios) {
        StringBuilder resumen = new StringBuilder();
        resumen.append("Nombre: ").append(curso.getNombre()).append("\n")
                .append("Descripción: ").append(curso.getDescripcion()).append("\n")
                .append("Créditos: ").append(curso.getCreditos()).append("\n")
                .append("Límite de estudiantes: ").append(curso.getLimiteEstudiantes()).append("\n")
                .append("Capacitador: ").append(curso.getCapacitador()).append("\n")
                .append("Periodo: ").append(curso.getFechaInicio().format(FORMATO_FECHA))
                .append(" al ").append(curso.getFechaFin().format(FORMATO_FECHA)).append("\n")
                .append("Horario semanal:");
        for (HorarioCurso horario : horarios) {
            resumen.append("\n").append(casillasDias[horario.getDiaSemana().ordinal()].getText())
                    .append(" ").append(horario.getHoraInicio())
                    .append(" a ").append(horario.getHoraFin());
        }
        return resumen.toString();
    }

    private boolean confirmar(String mensaje, String textoBoton) {
        ButtonType confirmar = new ButtonType(textoBoton, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, confirmar, cancelar);
        alerta.initOwner(btnCancelar.getScene().getWindow());
        alerta.setTitle(lblTitulo.getText());
        alerta.setHeaderText(null);
        alerta.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == confirmar;
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(lblTitulo.getText(),
                "¿Está seguro de que desea cancelar la operación?")) {
            cerrarVentana();
        }
    }

    private void mostrarAdvertencia(String mensaje) {
        Utilidades.mostrarAlertaSimple(lblTitulo.getText(), mensaje, Alert.AlertType.WARNING);
    }

    private void mostrarError(String mensaje, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        Utilidades.mostrarAlertaSimple("Error", mensaje, Alert.AlertType.ERROR);
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
