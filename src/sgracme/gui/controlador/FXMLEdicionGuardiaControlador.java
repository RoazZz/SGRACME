package sgracme.gui.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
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
 * Muestra los datos en la interfaz FXMLEdicionGuardia
 *
 * @author Angel de Jesús Rodríguez Espinosa
 */

public class FXMLEdicionGuardiaControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLEdicionGuardiaControlador.class.getName());
    private static final String TITULO_EDICION = "Editar guardia";
    private static final String MENSAJE_CAMPOS_VACIOS = "faltan campos por llenar";
    private static final String MENSAJE_EXITO = "La guardia se actualizó con éxito";
    private static final String MENSAJE_DUPLICADA = "La guardia que intenta modificar ya está "
            + "registrada. Por favor, corrobora la información.";
    private static final String MENSAJE_CANCELAR = "¿Está seguro que desea cancelar? "
            + "Si sale, los datos no se actualizarán.";
    private static final String MENSAJE_INACTIVAR = "Advertencia: está a punto de eliminar la "
            + "guardia seleccionada, si lo hace, la guardia ya no aparecerá en el sistema, "
            + "sin embargo sus datos se conservarán. ¿Está seguro de continuar?";
    private static final String MENSAJE_GUARDIA_ELIMINADA = "La guardia ha sido eliminada";
    private static final String MENSAJE_ESTUDIANTES_ASIGNADOS = "La guardia que intenta eliminar "
            + "tiene estudiantes asignados, debe reasignar a los estudiantes primero.";
    private static final String MENSAJE_ERROR_BASE_DATOS = "Error al intentar conectar con la "
            + "base de datos. Por favor, inténtelo más tarde.";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtTipo;
    @FXML
    private DatePicker dpInicio;
    @FXML
    private DatePicker dpFin;
    @FXML
    private TableView<HorarioGuardia> tblHorarios;
    @FXML
    private TableColumn<HorarioGuardia, DiaSemana> colDiaSemana;
    @FXML
    private TableColumn<HorarioGuardia, LocalTime> colHoraEntrada;
    @FXML
    private TableColumn<HorarioGuardia, LocalTime> colHoraSalida;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnEliminarGuardia;

    private final GuardiaDM guardiaDM = new GuardiaDM(new GuardiaDAO());
    private final ObservableList<HorarioGuardia> horarios = FXCollections.observableArrayList();
    private GuardiaDTO guardiaEnEdicion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        dpInicio.setConverter(new LocalDateStringConverter(FORMATO_FECHA, FORMATO_FECHA));
        dpFin.setConverter(new LocalDateStringConverter(FORMATO_FECHA, FORMATO_FECHA));
        dpInicio.setPromptText("dd/MM/aaaa");
        dpFin.setPromptText("dd/MM/aaaa");
        colDiaSemana.setCellValueFactory(new PropertyValueFactory<>("diaSemana"));
        colHoraEntrada.setCellValueFactory(new PropertyValueFactory<>("horaInicio"));
        colHoraSalida.setCellValueFactory(new PropertyValueFactory<>("horaFin"));
        tblHorarios.setItems(horarios);

        btnGuardar.setOnAction(this::guardar);
        btnCancelar.setOnAction(this::cancelar);
        btnEliminarGuardia.setOnAction(this::eliminarGuardia);
    }

    public boolean inicializarValores(int idGuardia) {
        try {
            guardiaEnEdicion = guardiaDM.consultarGuardiaPorId(idGuardia);
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            return false;
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la consulta de la guardia.", excepcion);
            return false;
        }

        Guardia guardia = guardiaEnEdicion.getGuardia();
        txtTipo.setText(guardia.getTipo());
        dpInicio.setValue(guardia.getFechaInicio());
        dpFin.setValue(guardia.getFechaFin());
        horarios.setAll(guardiaEnEdicion.getHorarios());
        return true;
    }

    @FXML
    private void guardar(ActionEvent evento) {
        String tipo = txtTipo.getText() == null ? "" : txtTipo.getText().trim();
        LocalDate inicio;
        LocalDate fin;
        try {
            inicio = leerFecha(dpInicio);
            fin = leerFecha(dpFin);
        } catch (IllegalArgumentException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            return;
        }

        if (tipo.isEmpty() || inicio == null || fin == null) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_CAMPOS_VACIOS,
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            if (guardiaDM.editarGuardia(armarDatosEdicion(tipo, inicio, fin)) == 0) {
                Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_DUPLICADA,
                        Alert.AlertType.WARNING);
                regresar();
                return;
            }
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_EXITO,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la actualización de la guardia.", excepcion);
            regresar();
        }
    }

    @FXML
    private void eliminarGuardia(ActionEvent evento) {
        if (!Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION, MENSAJE_INACTIVAR)) {
            return;
        }

        try {
            int idGuardia = guardiaEnEdicion.getGuardia().getIdGuardia();
            if (guardiaDM.tieneEstudiantesAsignados(idGuardia)) {
                Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_ESTUDIANTES_ASIGNADOS,
                        Alert.AlertType.WARNING);
                return;
            }
            guardiaDM.inactivarGuardia(idGuardia);
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_GUARDIA_ELIMINADA,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la inactivación de la guardia.", excepcion);
            regresar();
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION, MENSAJE_CANCELAR)) {
            regresar();
        }
    }

    private GuardiaDTO armarDatosEdicion(String tipo, LocalDate inicio, LocalDate fin) {
        Guardia guardia = new Guardia();
        guardia.setIdGuardia(guardiaEnEdicion.getGuardia().getIdGuardia());
        guardia.setTipo(tipo);
        guardia.setEstado(guardiaEnEdicion.getGuardia().getEstado());
        guardia.setFechaInicio(inicio);
        guardia.setFechaFin(fin);
        return new GuardiaDTO(guardia, guardiaEnEdicion.getHorarios());
    }

    private LocalDate leerFecha(DatePicker campo) {
        String texto = campo.getEditor().getText().trim();
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return campo.getConverter().fromString(texto);
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("Ingresa una fecha válida en formato dd/MM/aaaa.");
        }
    }

    private void regresar() {
        Stage escenario = (Stage) btnGuardar.getScene().getWindow();
        escenario.close();
    }

    private void avisarErrorDeBaseDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
    }
}