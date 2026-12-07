package sgracme.gui.controlador;

import java.net.URL;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sgracme.dominio.EstudianteDM;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.utilidad.Utilidades;

/**
 * Controla la pantalla de registro y de edición de estudiantes: valida los datos
 * capturados, señala cuáles están duplicados y guarda al estudiante junto con su
 * cuenta de usuario.
 *
 * @author Ignacio Calixto León
 */
public class FXMLRegistroEstudianteControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLRegistroEstudianteControlador.class.getName());

    private static final String TITULO_REGISTRO = "Registro de estudiante";
    private static final String TITULO_EDICION = "Edición de estudiante";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";
    private static final String MENSAJE_SIN_CAMBIOS =
            "No se pudo actualizar al estudiante. Vuelva a intentarlo más tarde.";

    private static final int SIN_CUENTA = 0;

    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfApellidoPaterno;
    @FXML
    private TextField tfApellidoMaterno;
    @FXML
    private TextField tfMatricula;
    @FXML
    private TextField tfNombreUsuario;
    @FXML
    private TextField tfCorreo;
    @FXML
    private TextField tfTelefono;
    @FXML
    private PasswordField pfContrasenia;
    @FXML
    private ComboBox<String> cbGenero;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private Label lblErrorApellidoPaterno;
    @FXML
    private Label lblErrorMatricula;
    @FXML
    private Label lblErrorNombreUsuario;
    @FXML
    private Label lblErrorCorreo;
    @FXML
    private Label lblErrorTelefono;
    @FXML
    private Label lblErrorContrasenia;
    @FXML
    private Label lblErrorGenero;
    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnEliminar;

    private final EstudianteDM estudianteDM = new EstudianteDM();
    private final IEstudianteRepositorio estudianteDAO = new EstudianteDAO();

    private Estudiante estudianteEnEdicion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cbGenero.setItems(FXCollections.observableArrayList(estudianteDM.obtenerGeneros()));
        btnEliminar.setVisible(false);
        ocultarMensajesDeError();
    }

    public void inicializarValores(Estudiante estudiante) {
        estudianteEnEdicion = estudiante;
        lblTitulo.setText(TITULO_EDICION);
        btnGuardar.setText("Guardar cambios");
        btnEliminar.setVisible(true);
        tfMatricula.setDisable(true);

        tfNombre.setText(estudiante.getNombre());
        tfApellidoPaterno.setText(estudiante.getApellidoPaterno());
        tfApellidoMaterno.setText(estudiante.getApellidoMaterno());
        tfMatricula.setText(estudiante.getMatricula());
        tfCorreo.setText(estudiante.getCorreo());
        tfTelefono.setText(estudiante.getTelefono());
        cbGenero.setValue(estudiante.getGenero());
        mostrarNombreUsuario(estudiante.getIdUsuario());
    }

    @FXML
    private void guardar(ActionEvent evento) {
        ocultarMensajesDeError();
        Estudiante estudiante = armarEstudiante();
        String nombreUsuario = tfNombreUsuario.getText().trim();
        String contrasenia = pfContrasenia.getText();
        if (!sonDatosValidos(estudiante, nombreUsuario, contrasenia)) {
            return;
        }

        try {
            if (hayDatosDuplicados(estudiante, nombreUsuario)) {
                return;
            }
            if (esEdicion()) {
                guardarCambios(estudiante, nombreUsuario, contrasenia);
                return;
            }
            registrarEstudiante(estudiante, nombreUsuario, contrasenia);
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(obtenerTitulo(), excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló el guardado del estudiante.", excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "Error al intentar conectar con la base de datos. Por favor, inténtelo "
                    + "más tarde.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        String mensaje = esEdicion()
                ? "¿Está seguro que desea cancelar la modificación?"
                : "¿Está seguro que desea cancelar el registro?";
        if (Utilidades.mostrarAlertaConfirmacion(obtenerTitulo(), mensaje)) {
            regresar();
        }
    }

    @FXML
    private void eliminar(ActionEvent evento) {
        if (!Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION,
                "¿Está seguro de inactivar el estudiante? Si lo hace, sus datos se seguirán "
                + "conservando pero ya no podrá usar el sistema.")) {
            return;
        }

        try {
            if (!estudianteDAO.inactivarEstudiante(estudianteEnEdicion.getIdEstudiante())) {
                Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_SIN_CAMBIOS,
                        Alert.AlertType.WARNING);
                return;
            }
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, "El estudiante fue inactivado.",
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló la inactivación del estudiante.", excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "Error al intentar conectar con la base de datos. Por favor, inténtelo "
                    + "más tarde.", Alert.AlertType.ERROR);
        }
    }

    private void mostrarNombreUsuario(int idUsuario) {
        try {
            Optional<Usuario> cuenta = estudianteDAO.obtenerCuentaDelEstudiante(idUsuario);
            if (cuenta.isPresent()) {
                tfNombreUsuario.setText(cuenta.get().getNombreUsuario());
            }
        } catch (RuntimeException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló la consulta de la cuenta del estudiante.",
                    excepcion);
            Utilidades.mostrarAlertaSimple("Error",
                    "Error al intentar conectar con la base de datos. Por favor, inténtelo "
                    + "más tarde.", Alert.AlertType.ERROR);
        }
    }

    private void registrarEstudiante(Estudiante estudiante, String nombreUsuario,
            String contrasenia) {
        Usuario cuenta = estudianteDM.crearCuentaDeEstudiante(nombreUsuario, contrasenia);
        estudianteDAO.registrarEstudiante(estudiante, cuenta);
        Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, "El estudiante se registró con éxito",
                Alert.AlertType.INFORMATION);
        regresar();
    }

    private void guardarCambios(Estudiante estudiante, String nombreUsuario,
            String contrasenia) {
        Usuario cuenta = estudianteDM.armarCuentaEditada(nombreUsuario, contrasenia);
        if (!estudianteDAO.editarEstudiante(estudiante, cuenta)) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_SIN_CAMBIOS,
                    Alert.AlertType.WARNING);
            return;
        }
        Utilidades.mostrarAlertaSimple(TITULO_EDICION,
                "Los datos del estudiante se actualizaron correctamente",
                Alert.AlertType.INFORMATION);
        regresar();
    }

    private boolean esEdicion() {
        return estudianteEnEdicion != null;
    }

    private String obtenerTitulo() {
        return esEdicion() ? TITULO_EDICION : TITULO_REGISTRO;
    }

    private int obtenerIdDeLaCuenta() {
        return esEdicion() ? estudianteEnEdicion.getIdUsuario() : SIN_CUENTA;
    }

    private Estudiante armarEstudiante() {
        String apellidoMaterno = tfApellidoMaterno.getText().trim();
        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(tfNombre.getText().trim());
        estudiante.setApellidoPaterno(tfApellidoPaterno.getText().trim());
        estudiante.setApellidoMaterno(apellidoMaterno.isEmpty() ? null : apellidoMaterno);
        estudiante.setMatricula(tfMatricula.getText().trim());
        estudiante.setCorreo(tfCorreo.getText().trim());
        estudiante.setTelefono(tfTelefono.getText().trim());
        estudiante.setGenero(cbGenero.getValue());
        if (esEdicion()) {
            estudiante.setIdEstudiante(estudianteEnEdicion.getIdEstudiante());
            estudiante.setIdUsuario(estudianteEnEdicion.getIdUsuario());
            estudiante.setMatricula(estudianteEnEdicion.getMatricula());
        }
        return estudiante;
    }

    private boolean sonDatosValidos(Estudiante estudiante, String nombreUsuario,
            String contrasenia) {
        boolean hayErrores = marcarError(lblErrorNombre, estudiante.getNombre().isEmpty(),
                MENSAJE_CAMPO_OBLIGATORIO);
        hayErrores |= marcarError(lblErrorApellidoPaterno,
                estudiante.getApellidoPaterno().isEmpty(), MENSAJE_CAMPO_OBLIGATORIO);
        hayErrores |= marcarError(lblErrorNombreUsuario, nombreUsuario.isEmpty(),
                MENSAJE_CAMPO_OBLIGATORIO);
        hayErrores |= marcarError(lblErrorGenero, estudiante.getGenero() == null,
                MENSAJE_CAMPO_OBLIGATORIO);
        hayErrores |= validarMatricula(estudiante.getMatricula());
        hayErrores |= validarCorreo(estudiante.getCorreo());
        hayErrores |= validarTelefono(estudiante.getTelefono());
        hayErrores |= validarContrasenia(contrasenia);
        return !hayErrores;
    }

    private boolean validarMatricula(String matricula) {
        if (matricula.isEmpty()) {
            return marcarError(lblErrorMatricula, true, MENSAJE_CAMPO_OBLIGATORIO);
        }
        return marcarError(lblErrorMatricula, !estudianteDM.isMatriculaValida(matricula),
                "Matrícula inválida");
    }

    private boolean validarCorreo(String correo) {
        if (correo.isEmpty()) {
            return marcarError(lblErrorCorreo, true, MENSAJE_CAMPO_OBLIGATORIO);
        }
        return marcarError(lblErrorCorreo, !estudianteDM.isCorreoValido(correo),
                "Capture un correo con el formato nombre@dominio.com");
    }

    private boolean validarTelefono(String telefono) {
        if (telefono.isEmpty()) {
            return marcarError(lblErrorTelefono, true, MENSAJE_CAMPO_OBLIGATORIO);
        }
        return marcarError(lblErrorTelefono, !estudianteDM.isTelefonoValido(telefono),
                "El teléfono debe tener 10 dígitos");
    }

    private boolean validarContrasenia(String contrasenia) {
        if (contrasenia.isEmpty()) {
            return marcarError(lblErrorContrasenia, !esEdicion(), MENSAJE_CAMPO_OBLIGATORIO);
        }
        return marcarError(lblErrorContrasenia, !estudianteDM.isContraseniaValida(contrasenia),
                "La contraseña debe tener al menos 12 caracteres e incluir un número, una "
                + "letra minúscula y un carácter especial, sin caracteres seriados");
    }

    private boolean hayDatosDuplicados(Estudiante estudiante, String nombreUsuario) {
        boolean matriculaDuplicada = false;
        boolean correoDuplicado = false;
        boolean telefonoDuplicado = false;

        List<Estudiante> duplicados = estudianteDAO.obtenerEstudiantesDuplicados(estudiante);
        for (Estudiante duplicado : duplicados) {
            matriculaDuplicada |= esElMismoDato(duplicado.getMatricula(),
                    estudiante.getMatricula());
            correoDuplicado |= esElMismoDato(duplicado.getCorreo(), estudiante.getCorreo());
            telefonoDuplicado |= esElMismoDato(duplicado.getTelefono(),
                    estudiante.getTelefono());
        }

        boolean hayDuplicados = marcarError(lblErrorNombreUsuario,
                estudianteDAO.existeNombreUsuario(nombreUsuario, obtenerIdDeLaCuenta()),
                "Este usuario ya está registrado");
        hayDuplicados |= marcarError(lblErrorMatricula, matriculaDuplicada,
                "Esta matrícula ya está registrada");
        hayDuplicados |= marcarError(lblErrorCorreo, correoDuplicado,
                "Este correo ya está registrado");
        hayDuplicados |= marcarError(lblErrorTelefono, telefonoDuplicado,
                "Este teléfono ya está registrado");
        return hayDuplicados;
    }

    private boolean marcarError(Label etiqueta, boolean hayError, String mensaje) {
        if (hayError) {
            etiqueta.setText(mensaje);
        }
        etiqueta.setVisible(hayError);
        return hayError;
    }

    private boolean esElMismoDato(String datoGuardado, String datoCapturado) {
        return datoGuardado != null && datoGuardado.equalsIgnoreCase(datoCapturado);
    }

    private void regresar() {
        Stage escenario = (Stage) btnGuardar.getScene().getWindow();
        escenario.close();
    }

    private void ocultarMensajesDeError() {
        lblErrorNombre.setVisible(false);
        lblErrorApellidoPaterno.setVisible(false);
        lblErrorMatricula.setVisible(false);
        lblErrorNombreUsuario.setVisible(false);
        lblErrorCorreo.setVisible(false);
        lblErrorTelefono.setVisible(false);
        lblErrorContrasenia.setVisible(false);
        lblErrorGenero.setVisible(false);
    }
}