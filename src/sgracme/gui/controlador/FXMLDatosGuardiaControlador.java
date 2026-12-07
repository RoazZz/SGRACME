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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;
import sgracme.dominio.GuardiaDM;
import sgracme.dominio.dto.GuardiaDTO;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.modelo.dao.GuardiaDAO;
import sgracme.utilidad.Utilidades;

/**
 * Controla el registro de guardias, la captura y selección de horarios
 * y la confirmación del alta mediante el dominio.
 *
 * @author Alejandro González Lara
 */
public class FXMLDatosGuardiaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLDatosGuardiaControlador.class.getName());
    private static final String TITULO_REGISTRO = "Registrar guardia";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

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
    private ComboBox<DiaSemana> cbDiaSemana;
    @FXML
    private TextField txtHoraEntrada;
    @FXML
    private TextField txtHoraSalida;
    @FXML
    private Button btnAgregarHorario;
    @FXML
    private Button btnModificarHorario;
    @FXML
    private TableView<HorarioGuardia> tblHorarios;
    @FXML
    private TableColumn<HorarioGuardia, DiaSemana> colDiaSemana;
    @FXML
    private TableColumn<HorarioGuardia, LocalTime> colHoraEntrada;
    @FXML
    private TableColumn<HorarioGuardia, LocalTime> colHoraSalida;
    @FXML
    private Button btnQuitarHorario;

    private final GuardiaDM guardiaDM = new GuardiaDM(new GuardiaDAO());
    private final ObservableList<HorarioGuardia> horarios =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        dpInicio.setConverter(new LocalDateStringConverter(FORMATO_FECHA, FORMATO_FECHA));
        dpFin.setConverter(new LocalDateStringConverter(FORMATO_FECHA, FORMATO_FECHA));
        dpInicio.setPromptText("dd/MM/aaaa");
        dpFin.setPromptText("dd/MM/aaaa");
        cbDiaSemana.setItems(FXCollections.observableArrayList(DiaSemana.values()));
        colDiaSemana.setCellValueFactory(new PropertyValueFactory<>("diaSemana"));
        colHoraEntrada.setCellValueFactory(new PropertyValueFactory<>("horaInicio"));
        colHoraSalida.setCellValueFactory(new PropertyValueFactory<>("horaFin"));
        tblHorarios.setItems(horarios);

        btnAgregarHorario.setOnAction(this::agregarHorario);
        btnQuitarHorario.setOnAction(this::quitarHorario);
        btnRegistrar.setOnAction(this::registrar);
        btnCancelar.setOnAction(this::cancelar);
    }

    @FXML
    private void agregarHorario(ActionEvent evento) {
        try {
            HorarioGuardia horario = armarHorario();
            List<HorarioGuardia> propuesta = new ArrayList<>(horarios);
            propuesta.add(horario);

            guardiaDM.validarHorariosGuardia(
                    leerFecha(dpInicio, "inicio"), leerFecha(dpFin, "fin"), propuesta);
            horarios.add(horario);
            cbDiaSemana.getSelectionModel().clearSelection();
            txtHoraEntrada.clear();
            txtHoraSalida.clear();
        } catch (IllegalArgumentException excepcion) {
            mostrarAdvertencia(excepcion.getMessage());
        }
    }

    @FXML
    private void quitarHorario(ActionEvent evento) {
        HorarioGuardia seleccionado = tblHorarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAdvertencia("Selecciona el horario que deseas quitar.");
            return;
        }
        horarios.remove(seleccionado);
    }

    @FXML
    private void registrar(ActionEvent evento) {
        try {
            if (!txtHoraEntrada.getText().trim().isEmpty()
                    || !txtHoraSalida.getText().trim().isEmpty()) {
                mostrarAdvertencia("Agrega el horario capturado o limpia sus horas antes de registrar.");
                return;
            }

            GuardiaDTO guardiaDTO = armarGuardia();
            guardiaDM.validarDatosGuardia(guardiaDTO);

            if (!confirmarRegistro()) {
                return;
            }

            guardiaDM.registrarGuardia(guardiaDTO);
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO,
                    "La guardia se registró correctamente.", Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException excepcion) {
            mostrarAdvertencia(excepcion.getMessage());
        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló el registro de la guardia.", excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo completar el registro. Por favor, inténtelo más tarde.",
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private HorarioGuardia armarHorario() {
        HorarioGuardia horario = new HorarioGuardia();
        horario.setDiaSemana(cbDiaSemana.getValue());
        horario.setHoraInicio(leerHora(txtHoraEntrada, "entrada"));
        horario.setHoraFin(leerHora(txtHoraSalida, "salida"));
        return horario;
    }

    private LocalTime leerHora(TextField campo, String tipoHora) {
        try {
            return LocalTime.parse(campo.getText().trim(), FORMATO_HORA);
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("Ingresa una hora de " + tipoHora
                    + " válida en formato HH:mm.");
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

    private GuardiaDTO armarGuardia() {
        Guardia guardia = new Guardia();
        guardia.setTipo(txtTipo.getText());
        guardia.setFechaInicio(leerFecha(dpInicio, "inicio"));
        guardia.setFechaFin(leerFecha(dpFin, "fin"));
        return new GuardiaDTO(guardia, new ArrayList<>(horarios));
    }

    private boolean confirmarRegistro() {
        ButtonType confirmar = new ButtonType("Confirmar registro", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea registrar la guardia?", confirmar, cancelar);
        alerta.initOwner(btnRegistrar.getScene().getWindow());
        alerta.setTitle(TITULO_REGISTRO);
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == confirmar;
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_REGISTRO,
                "¿Está seguro de que desea cancelar la operación?")) {
            cerrarVentana();
        }
    }

    private void mostrarAdvertencia(String mensaje) {
        Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, mensaje, Alert.AlertType.WARNING);
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegistrar.getScene().getWindow();
        escenario.close();
    }
}
