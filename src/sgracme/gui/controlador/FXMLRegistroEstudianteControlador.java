package sgracme.gui.controlador;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
 * Controla la pantalla de registro de estudiantes: valida los datos capturados,
 * avisa cuáles están duplicados y guarda al estudiante junto con su cuenta.
 *
 * @author Ignacio Calixto León
 */
public class FXMLRegistroEstudianteControlador implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(FXMLRegistroEstudianteControlador.class.getName());

    private static final String VISTA_MENU_PRINCIPAL = "/sgracme/gui/vista/FXMLMenuPrincipal.fxml";
    private static final String TITULO_MENU_PRINCIPAL = "SGRACME - Menú principal";
    private static final String VISTA_BUSQUEDA_ESTUDIANTE =
            "/sgracme/gui/vista/FXMLBusquedaEstudiante.fxml";
    private static final String TITULO_BUSQUEDA_ESTUDIANTE = "SGRACME - Buscar estudiante";
    private static final String TITULO_REGISTRO = "Registro de estudiante";
    private static final String TITULO_ERROR = "Error";

    private static final String MENSAJE_EXITO = "El estudiante se registró con éxito.";
    private static final String MENSAJE_CAMPOS_VACIOS = "Faltan campos por llenar.";
    private static final String MENSAJE_EXITO_EDICION =
            "Los datos del estudiante se actualizaron correctamente.";
    private static final String MENSAJE_CONFIRMAR_INACTIVAR =
            "¿Está seguro de inactivar el estudiante? Si lo hace, sus datos se seguirán "
            + "conservando pero ya no podrá usar el sistema.";
    private static final String MENSAJE_EXITO_INACTIVAR = "El estudiante fue inactivado.";
    private static final String MENSAJE_SIN_CAMBIOS =
            "No se pudo actualizar al estudiante. Vuelva a intentarlo más tarde.";
    private static final String TITULO_EDICION = "Edición de estudiante";
    private static final String TEXTO_GUARDAR_CAMBIOS = "Guardar cambios";
    private static final String MENSAJE_ERROR_BASE_DATOS =
            "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la siguiente pantalla. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_CONFIRMAR_CANCELAR =
            "¿Está seguro que desea cancelar el registro?";
    private static final String MENSAJE_CONFIRMAR_CANCELAR_EDICION =
            "¿Está seguro que desea cancelar la modificación?";
    private static final String MENSAJE_MATRICULA_INVALIDA = "Matrícula inválida";
    private static final String MENSAJE_CORREO_INVALIDO = "Correo inválido";
    private static final String MENSAJE_TELEFONO_INVALIDO = "El teléfono debe tener 10 dígitos";
    private static final String MENSAJE_DATO_REGISTRADO = "Este dato ya está registrado";
    private static final String MENSAJE_DUPLICADOS_SIN_DETALLE =
            "El estudiante ya se encuentra registrado. Por favor, corrobora la información.";
    private static final String FORMATO_DUPLICADOS =
            "Ya hay un estudiante registrado con %s. Por favor, corrobora la información.";
    private static final String CAMPO_MATRICULA = "la matrícula";
    private static final String CAMPO_CORREO = "el correo";
    private static final String CAMPO_TELEFONO = "el teléfono";
    private static final String SEPARADOR_DE_CAMPOS = ", ";

    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfApellidoPaterno;
    @FXML
    private TextField tfApellidoMaterno;
    @FXML
    private TextField tfMatricula;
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
    private Label lblContrasenia;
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
        btnGuardar.setText(TEXTO_GUARDAR_CAMBIOS);
        btnEliminar.setVisible(true);
        tfMatricula.setDisable(true);
        ocultarCamposDeContrasenia();

        tfNombre.setText(estudiante.getNombre());
        tfApellidoPaterno.setText(estudiante.getApellidoPaterno());
        tfApellidoMaterno.setText(estudiante.getApellidoMaterno());
        tfMatricula.setText(estudiante.getMatricula());
        tfCorreo.setText(estudiante.getCorreo());
        tfTelefono.setText(estudiante.getTelefono());
        cbGenero.setValue(estudiante.getGenero());
    }

    @FXML
    private void guardar(ActionEvent evento) {
        ocultarMensajesDeError();
        Estudiante estudiante = armarEstudiante();
        String contrasenia = pfContrasenia.getText();
        if (!sonDatosValidos(estudiante, contrasenia)) {
            avisarSiFaltanCampos(estudiante, contrasenia);
            return;
        }

        try {
            List<Estudiante> duplicados = estudianteDAO.obtenerEstudiantesDuplicados(estudiante);
            if (!duplicados.isEmpty()) {
                mostrarDatosDuplicados(estudiante, duplicados);
                return;
            }

            if (esEdicion()) {
                guardarCambios(estudiante);
                return;
            }
            registrarEstudiante(estudiante, contrasenia);
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló el guardado del estudiante.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        String mensaje = esEdicion()
                ? MENSAJE_CONFIRMAR_CANCELAR_EDICION
                : MENSAJE_CONFIRMAR_CANCELAR;
        if (Utilidades.mostrarAlertaConfirmacion(obtenerTitulo(), mensaje)) {
            regresar();
        }
    }

    @FXML
    private void eliminar(ActionEvent evento) {
        if (!Utilidades.mostrarAlertaConfirmacion(TITULO_EDICION,
                MENSAJE_CONFIRMAR_INACTIVAR)) {
            return;
        }

        try {
            if (!estudianteDAO.inactivarEstudiante(estudianteEnEdicion.getIdEstudiante())) {
                Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_SIN_CAMBIOS,
                        Alert.AlertType.WARNING);
                return;
            }
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_EXITO_INACTIVAR,
                    Alert.AlertType.INFORMATION);
            regresar();
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló la inactivación del estudiante.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                    Alert.AlertType.ERROR);
        }
    }

    private void registrarEstudiante(Estudiante estudiante, String contrasenia)
            throws SQLException {
        Usuario cuenta = estudianteDM.crearCuentaDeEstudiante(estudiante.getMatricula(),
                contrasenia);
        estudianteDAO.registrarEstudiante(estudiante, cuenta);
        Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_EXITO,
                Alert.AlertType.INFORMATION);
        regresar();
    }

    private void guardarCambios(Estudiante estudiante) throws SQLException {
        if (!estudianteDAO.editarEstudiante(estudiante)) {
            Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_SIN_CAMBIOS,
                    Alert.AlertType.WARNING);
            return;
        }
        Utilidades.mostrarAlertaSimple(TITULO_EDICION, MENSAJE_EXITO_EDICION,
                Alert.AlertType.INFORMATION);
        regresar();
    }

    private boolean esEdicion() {
        return estudianteEnEdicion != null;
    }

    private String obtenerTitulo() {
        return esEdicion() ? TITULO_EDICION : TITULO_REGISTRO;
    }

    private void ocultarCamposDeContrasenia() {
        lblContrasenia.setVisible(false);
        pfContrasenia.setVisible(false);
        lblErrorContrasenia.setVisible(false);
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

    private boolean sonDatosValidos(Estudiante estudiante, String contrasenia) {
        lblErrorNombre.setVisible(estudiante.getNombre().isEmpty());
        lblErrorApellidoPaterno.setVisible(estudiante.getApellidoPaterno().isEmpty());
        lblErrorMatricula.setVisible(!estudianteDM.isMatriculaValida(estudiante.getMatricula()));
        lblErrorCorreo.setVisible(!estudianteDM.isCorreoValido(estudiante.getCorreo()));
        lblErrorTelefono.setVisible(!estudianteDM.isTelefonoValido(estudiante.getTelefono()));
        lblErrorContrasenia.setVisible(
                !esEdicion() && !estudianteDM.isContraseniaValida(contrasenia));
        lblErrorGenero.setVisible(estudiante.getGenero() == null);
        return !hayMensajesDeErrorVisibles();
    }

    private void avisarSiFaltanCampos(Estudiante estudiante, String contrasenia) {
        boolean faltanCampos = estudiante.getNombre().isEmpty()
                || estudiante.getApellidoPaterno().isEmpty()
                || estudiante.getMatricula().isEmpty()
                || estudiante.getCorreo().isEmpty()
                || estudiante.getTelefono().isEmpty()
                || (!esEdicion() && contrasenia.isEmpty())
                || estudiante.getGenero() == null;
        if (faltanCampos) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_CAMPOS_VACIOS,
                    Alert.AlertType.WARNING);
        }
    }

    private void mostrarDatosDuplicados(Estudiante estudiante, List<Estudiante> duplicados) {
        List<String> camposDuplicados = new ArrayList<>();
        for (Estudiante duplicado : duplicados) {
            agregarCampoDuplicado(camposDuplicados, CAMPO_MATRICULA,
                    esElMismoDato(duplicado.getMatricula(), estudiante.getMatricula()));
            agregarCampoDuplicado(camposDuplicados, CAMPO_CORREO,
                    esElMismoDato(duplicado.getCorreo(), estudiante.getCorreo()));
            agregarCampoDuplicado(camposDuplicados, CAMPO_TELEFONO,
                    esElMismoDato(duplicado.getTelefono(), estudiante.getTelefono()));
        }

        senialarCamposDuplicados(camposDuplicados);
        String mensaje = camposDuplicados.isEmpty()
                ? MENSAJE_DUPLICADOS_SIN_DETALLE
                : String.format(FORMATO_DUPLICADOS,
                        String.join(SEPARADOR_DE_CAMPOS, camposDuplicados));
        Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, mensaje, Alert.AlertType.WARNING);
    }

    private void agregarCampoDuplicado(List<String> campos, String campo, boolean estaDuplicado) {
        if (estaDuplicado && !campos.contains(campo)) {
            campos.add(campo);
        }
    }

    private void senialarCamposDuplicados(List<String> camposDuplicados) {
        if (camposDuplicados.contains(CAMPO_MATRICULA)) {
            lblErrorMatricula.setText(MENSAJE_DATO_REGISTRADO);
            lblErrorMatricula.setVisible(true);
        }
        if (camposDuplicados.contains(CAMPO_CORREO)) {
            lblErrorCorreo.setText(MENSAJE_DATO_REGISTRADO);
            lblErrorCorreo.setVisible(true);
        }
        if (camposDuplicados.contains(CAMPO_TELEFONO)) {
            lblErrorTelefono.setText(MENSAJE_DATO_REGISTRADO);
            lblErrorTelefono.setVisible(true);
        }
    }

    private boolean esElMismoDato(String datoGuardado, String datoCapturado) {
        return datoGuardado != null && datoGuardado.equalsIgnoreCase(datoCapturado);
    }

    private boolean hayMensajesDeErrorVisibles() {
        return lblErrorNombre.isVisible() || lblErrorApellidoPaterno.isVisible()
                || lblErrorMatricula.isVisible() || lblErrorCorreo.isVisible()
                || lblErrorTelefono.isVisible() || lblErrorContrasenia.isVisible()
                || lblErrorGenero.isVisible();
    }

    private void regresar() {
        if (esEdicion()) {
            irALaVista(VISTA_BUSQUEDA_ESTUDIANTE, TITULO_BUSQUEDA_ESTUDIANTE);
            return;
        }
        irALaVista(VISTA_MENU_PRINCIPAL, TITULO_MENU_PRINCIPAL);
    }

    private void irALaVista(String rutaDeLaVista, String titulo) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(rutaDeLaVista));
            Stage escenario = (Stage) btnGuardar.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle(titulo);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "No se pudo cargar la siguiente pantalla.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_VISTA,
                    Alert.AlertType.ERROR);
        }
    }

    private void ocultarMensajesDeError() {
        lblErrorMatricula.setText(MENSAJE_MATRICULA_INVALIDA);
        lblErrorCorreo.setText(MENSAJE_CORREO_INVALIDO);
        lblErrorTelefono.setText(MENSAJE_TELEFONO_INVALIDO);
        lblErrorNombre.setVisible(false);
        lblErrorApellidoPaterno.setVisible(false);
        lblErrorMatricula.setVisible(false);
        lblErrorCorreo.setVisible(false);
        lblErrorTelefono.setVisible(false);
        lblErrorContrasenia.setVisible(false);
        lblErrorGenero.setVisible(false);
    }
}
