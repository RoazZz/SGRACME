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

public class FXMLRegistroPersonalControlador implements Initializable {

    private static final Logger REGISTRADOR
            = Logger.getLogger(FXMLRegistroPersonalControlador.class.getName());

    private static final String TITULO_REGISTRO = "Registro de personal";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";
    private static final String MENSAJE_FORMATO_INVALIDO = "Formato inválido";
    private static final String MENSAJE_NOMBRE_INVALIDO = "Solo se permiten letras y espacios";
    private static final String MENSAJE_CORREO_INVALIDO = "Correo electrónico inválido";
    private static final String MENSAJE_TELEFONO_INVALIDO = "Debe tener 10 dígitos";
    private static final String MENSAJE_CAMPOS_VACIOS = "faltan campos por llenar";
    private static final String MENSAJE_EXITO = "El personal se registró con éxito";
    private static final String MENSAJE_DATOS_DUPLICADOS = "El usuario, número de personal, "
            + "correo o teléfono del personal ya se encuentran registrados. "
            + "Por favor, corrobora la información.";
    private static final String MENSAJE_ERROR_BASE_DATOS = "Error al intentar conectar con la "
            + "base de datos. Por favor, inténtelo más tarde.";
    private static final String ROL_PERSONAL_ADMINISTRATIVO = "Personal administrativo";
    private static final String ROL_COORDINADOR = "Coordinador";

    private static final int LONGITUD_NOMBRE = 150;
    private static final int LONGITUD_APELLIDO = 50;
    private static final int LONGITUD_NUMERO_PERSONAL = 10;
    private static final int LONGITUD_USUARIO = 50;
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
    private Button btnRegistrar;

    private final PersonalDM personalDM = new PersonalDM(new PersonalDAO(), new TutorDAO());

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cbRol.setItems(FXCollections.observableArrayList(
                ROL_PERSONAL_ADMINISTRATIVO, ROL_COORDINADOR));

        limitarLongitud(tfNombre, LONGITUD_NOMBRE);
        limitarLongitud(tfApellidoPaterno, LONGITUD_APELLIDO);
        limitarLongitud(tfApellidoMaterno, LONGITUD_APELLIDO);
        limitarLongitud(tfNumeroPersonal, LONGITUD_NUMERO_PERSONAL);
        limitarLongitud(tfNombreUsuario, LONGITUD_USUARIO);
        limitarLongitud(tfCorreo, LONGITUD_CORREO);
        tfTelefono.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().matches("[0-9]{0," + LONGITUD_TELEFONO + "}")
                ? cambio : null));

        ocultarMensajesDeError();
    }

    @FXML
    private void registrar(ActionEvent evento) {
        ocultarMensajesDeError();
        PersonalDTO datosRegistro = armarDatosRegistro();

        if (hayCamposVacios(datosRegistro)) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_CAMPOS_VACIOS,
                    Alert.AlertType.WARNING);
            return;
        }

        if (hayFormatoInvalido(datosRegistro)) {
            return;
        }

        if (marcarError(lblErrorContrasenia,
                !personalDM.isContraseniaValida(datosRegistro.getUsuario().getContrasenia()),
                MENSAJE_FORMATO_INVALIDO)) {
            return;
        }

        try {
            if (personalDM.registrarPersonal(datosRegistro) == 0) {
                Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_DATOS_DUPLICADOS,
                        Alert.AlertType.WARNING);
                regresar();
                return;
            }

            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_EXITO,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (RuntimeException excepcion) {
            avisarErrorDeBaseDeDatos("Falló el registro del personal.", excepcion);
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_REGISTRO,
                "¿Está seguro que desea cancelar el registro?")) {
            regresar();
        }
    }

    private PersonalDTO armarDatosRegistro() {
        Personal personal = new Personal();
        personal.setNombre(tfNombre.getText().trim());
        personal.setApellidoPaterno(tfApellidoPaterno.getText().trim());
        personal.setApellidoMaterno(tfApellidoMaterno.getText().trim());
        personal.setNumeroPersonal(tfNumeroPersonal.getText().trim());
        personal.setCorreo(tfCorreo.getText().trim());
        personal.setTelefono(tfTelefono.getText().trim());

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(tfNombreUsuario.getText().trim());
        usuario.setContrasenia(pfContrasenia.getText());

        return new PersonalDTO(personal, usuario, new Rol(0, obtenerNombreRol()));
    }

    private String obtenerNombreRol() {
        String seleccion = cbRol.getValue();

        if (ROL_COORDINADOR.equals(seleccion)) {
            return Rol.NOMBRE_COORDINADOR;
        }
        if (ROL_PERSONAL_ADMINISTRATIVO.equals(seleccion)) {
            return Rol.NOMBRE_PERSONAL_ADMINISTRATIVO;
        }
        return null;
    }

    private boolean hayCamposVacios(PersonalDTO datosRegistro) {
        Personal personal = datosRegistro.getPersonal();
        Usuario usuario = datosRegistro.getUsuario();

        boolean hayVacios = marcarError(lblErrorNombre,
                personal.getNombre().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorApellidoPaterno,
                personal.getApellidoPaterno().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorNumeroPersonal,
                personal.getNumeroPersonal().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorNombreUsuario,
                usuario.getNombreUsuario().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorCorreo,
                personal.getCorreo().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorTelefono,
                personal.getTelefono().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorContrasenia,
                usuario.getContrasenia().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayVacios |= marcarError(lblErrorRol,
                datosRegistro.getRol().getNombreRol() == null, MENSAJE_CAMPO_OBLIGATORIO);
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
        Stage escenario = (Stage) btnRegistrar.getScene().getWindow();
        escenario.close();
    }

    private void avisarErrorDeBaseDeDatos(String detalle, RuntimeException excepcion) {
        REGISTRADOR.log(Level.SEVERE, detalle, excepcion);
        Utilidades.mostrarAlertaSimple("Error", MENSAJE_ERROR_BASE_DATOS,
                Alert.AlertType.ERROR);
        regresar();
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