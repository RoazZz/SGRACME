package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;
import sgracme.dominio.PersonalDM;
import sgracme.dominio.dto.PersonalDTO;
import sgracme.dominio.pojo.Personal;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.dao.PersonalDAO;
import sgracme.modelo.dao.TutorDAO;
import sgracme.utilidad.Utilidades;

public class FXMLEdicionPersonalControlador implements Initializable {

    private static final Logger REGISTRADOR
            = Logger.getLogger(FXMLEdicionPersonalControlador.class.getName());

    private static final String TITULO_EDICION = "Editar personal";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";
    private static final String MENSAJE_FORMATO_INVALIDO = "Formato inválido";
    private static final String MENSAJE_NOMBRE_INVALIDO = "Solo se permiten letras y espacios";
    private static final String MENSAJE_CORREO_INVALIDO = "Correo electrónico inválido";
    private static final String MENSAJE_TELEFONO_INVALIDO = "Debe tener 10 dígitos";
    private static final String MENSAJE_CAMPOS_VACIOS = "faltan campos por llenar";
    private static final String MENSAJE_EXITO = "El personal se actualizó con éxito";
    private static final String MENSAJE_CONTACTO_DUPLICADO = "El correo o teléfono del personal "
            + "se encuentran duplicados. Por favor, corrobora la información.";
    private static final String MENSAJE_CANCELAR = "¿Está seguro que desea cancelar? "
            + "Si sale, los datos no se actualizarán.";
    private static final String MENSAJE_INACTIVAR = "Advertencia: está a punto de eliminar al "
            + "personal seleccionado, si lo hace, el personal ya no podrá usar el sistema, "
            + "sin embargo sus datos se conservarán. ¿Está seguro de continuar?";
    private static final String MENSAJE_PERSONAL_ELIMINADO = "El personal ha sido eliminado";
    private static final String MENSAJE_ERROR_BASE_DATOS = "Error al intentar conectar con la "
            + "base de datos. Por favor, inténtelo más tarde.";
    private static final String ROL_PERSONAL_ADMINISTRATIVO = "Personal administrativo";
    private static final String ROL_COORDINADOR = "Coordinador";

    private static final int LONGITUD_NOMBRE = 150;
    private static final int LONGITUD_APELLIDO = 50;
    private static final int LONGITUD_CORREO = 254;
    private static final int LONGITUD_TELEFONO = 10;

    @FXML
    private TextField tfNombre;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private TextField tfApellidoPaterno;
    @FXML
    private Label lblErrorApellidoPaterno;
    @FXML
    private TextField tfApellidoMaterno;
    @FXML
    private Label lblErrorApellidoMaterno;
    @FXML
    private TextField tfNumeroPersonal;
    @FXML
    private Label lblErrorNumeroPersonal;
    @FXML
    private TextField tfCorreo;
    @FXML
    private Label lblErrorCorreo;
    @FXML
    private TextField tfTelefono;
    @FXML
    private Label lblErrorTelefono;
    @FXML
    private TextField tfNombreUsuario;
    @FXML
    private Label lblErrorNombreUsuario;
    @FXML
    private ComboBox<String> cbRol;
    @FXML
    private Label lblErrorRol;
    @FXML
    private PasswordField pfContrasenia;
    @FXML
    private Label lblErrorContrasenia;
    @FXML
    private Button btnGuardar;

    private final PersonalDM personalDM = new PersonalDM(new PersonalDAO(), new TutorDAO());
    private PersonalDTO personalEnEdicion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cbRol.setItems(FXCollections.observableArrayList(
                ROL_PERSONAL_ADMINISTRATIVO, ROL_COORDINADOR));

        limitarLongitud(tfNombre, LONGITUD_NOMBRE);
        limitarLongitud(tfApellidoPaterno, LONGITUD_APELLIDO);
        limitarLongitud(tfApellidoMaterno, LONGITUD_APELLIDO);
        limitarLongitud(tfCorreo, LONGITUD_CORREO);
        tfTelefono.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().matches("[0-9]{0," + LONGITUD_TELEFONO + "}")
                ? cambio : null));

        ocultarMensajesDeError();
    }

    public boolean inicializarValores(int idPersonal) {
        try {
            personalEnEdicion = personalDM.consultarPersonalPorId(idPersonal);
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
            return false;
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la consulta del personal.", excepcion);
            return false;
        }

        Personal personal = personalEnEdicion.getPersonal();
        Usuario usuario = personalEnEdicion.getUsuario();

        tfNombre.setText(personal.getNombre());
        tfApellidoPaterno.setText(personal.getApellidoPaterno());
        tfApellidoMaterno.setText(personal.getApellidoMaterno());
        tfNumeroPersonal.setText(personal.getNumeroPersonal());
        tfCorreo.setText(personal.getCorreo());
        tfTelefono.setText(personal.getTelefono());
        tfNombreUsuario.setText(usuario.getNombreUsuario());
        cbRol.setValue(obtenerRolVisible(personalEnEdicion.getRol().getNombreRol()));
        return true;
    }

    @FXML
    private void guardar(ActionEvent evento) {
        ocultarMensajesDeError();
        PersonalDTO datosEdicion = armarDatosEdicion();

        if (hayCamposVacios(datosEdicion)) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_CAMPOS_VACIOS,
                    Alert.AlertType.WARNING);
            return;
        }

        if (hayFormatoInvalido(datosEdicion)) {
            return;
        }

        String contrasenia = datosEdicion.getUsuario().getContrasenia();
        if (contrasenia != null && marcarError(lblErrorContrasenia,
                !personalDM.isContraseniaValida(contrasenia), MENSAJE_FORMATO_INVALIDO)) {
            return;
        }

        try {
            if (personalDM.editarPersonal(datosEdicion) == 0) {
                Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_CONTACTO_DUPLICADO,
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
            avisarErrorDeBaseDatos("Falló la actualización del personal.", excepcion);
            regresar();
        }
    }

    @FXML
    private void inactivarPersonal(ActionEvent evento) {
        if (!Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION, MENSAJE_INACTIVAR)) {
            return;
        }

        try {
            personalDM.inactivarPersonal(personalEnEdicion.getPersonal().getIdPersonal());
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_PERSONAL_ELIMINADO,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDatos("Falló la inactivación del personal.", excepcion);
            regresar();
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION, MENSAJE_CANCELAR)) {
            regresar();
        }
    }

    private PersonalDTO armarDatosEdicion() {
        Personal original = personalEnEdicion.getPersonal();
        Usuario cuentaOriginal = personalEnEdicion.getUsuario();

        Personal personal = new Personal();
        personal.setIdPersonal(original.getIdPersonal());
        personal.setNombre(tfNombre.getText().trim());
        personal.setApellidoPaterno(tfApellidoPaterno.getText().trim());
        personal.setApellidoMaterno(tfApellidoMaterno.getText().trim());
        personal.setNumeroPersonal(original.getNumeroPersonal());
        personal.setCorreo(tfCorreo.getText().trim());
        personal.setTelefono(tfTelefono.getText().trim());
        personal.setIdUsuario(original.getIdUsuario());

        String contrasenia = pfContrasenia.getText();

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(cuentaOriginal.getIdUsuario());
        usuario.setNombreUsuario(cuentaOriginal.getNombreUsuario());
        usuario.setContrasenia(contrasenia.isEmpty() ? null : contrasenia);

        return new PersonalDTO(personal, usuario, personalEnEdicion.getRol());
    }

    private String obtenerRolVisible(String nombreRol) {
        if (Rol.NOMBRE_COORDINADOR.equals(nombreRol)) {
            return ROL_COORDINADOR;
        }
        return ROL_PERSONAL_ADMINISTRATIVO;
    }

    private boolean hayCamposVacios(PersonalDTO datosEdicion) {
        Personal personal = datosEdicion.getPersonal();

        boolean hayVacios = marcarError(lblErrorNombre,
                personal.getNombre().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorApellidoPaterno,
                personal.getApellidoPaterno().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorCorreo,
                personal.getCorreo().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorTelefono,
                personal.getTelefono().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        return hayVacios;
    }

    private boolean hayFormatoInvalido(PersonalDTO datos) {
        Personal personal = datos.getPersonal();

        boolean hayInvalidos = marcarError(lblErrorNombre,
                !personalDM.isNombreValido(personal.getNombre()),
                MENSAJE_NOMBRE_INVALIDO);
        hayInvalidos |= marcarError(lblErrorApellidoPaterno,
                !personalDM.isNombreValido(personal.getApellidoPaterno()),
                MENSAJE_NOMBRE_INVALIDO);
        hayInvalidos |= marcarError(lblErrorApellidoMaterno,
                !personal.getApellidoMaterno().isEmpty()
                && !personalDM.isNombreValido(personal.getApellidoMaterno()),
                MENSAJE_NOMBRE_INVALIDO);
        hayInvalidos |= marcarError(lblErrorCorreo,
                !personalDM.isCorreoValido(personal.getCorreo()),
                MENSAJE_CORREO_INVALIDO);
        hayInvalidos |= marcarError(lblErrorTelefono,
                !personalDM.isTelefonoValido(personal.getTelefono()),
                MENSAJE_TELEFONO_INVALIDO);
        return hayInvalidos;
    }

    private boolean marcarError(Label etiqueta, boolean hayError, String mensaje) {
        if (hayError) {
            etiqueta.setText(mensaje);
        }
        etiqueta.setVisible(hayError);
        return hayError;
    }

    private void limitarLongitud(TextField campo, int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= longitudMaxima ? cambio : null));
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

    private void ocultarMensajesDeError() {
        lblErrorNombre.setVisible(false);
        lblErrorApellidoPaterno.setVisible(false);
        lblErrorApellidoMaterno.setVisible(false);
        lblErrorNumeroPersonal.setVisible(false);
        lblErrorCorreo.setVisible(false);
        lblErrorTelefono.setVisible(false);
        lblErrorNombreUsuario.setVisible(false);
        lblErrorRol.setVisible(false);
        lblErrorContrasenia.setVisible(false);
    }
}