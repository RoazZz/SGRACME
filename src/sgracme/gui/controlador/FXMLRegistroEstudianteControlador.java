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
    private static final String TITULO_REGISTRO = "Registro de estudiante";
    private static final String TITULO_ERROR = "Error";

    private static final String MENSAJE_EXITO = "El estudiante se registró con éxito.";
    private static final String MENSAJE_CAMPOS_VACIOS = "Faltan campos por llenar.";
    private static final String MENSAJE_ERROR_BASE_DATOS =
            "Error al intentar conectar con la base de datos. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir el menú principal. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_CONFIRMAR_CANCELAR =
            "¿Está seguro que desea cancelar el registro?";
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
    private Button btnRegistrar;

    private final EstudianteDM estudianteDM = new EstudianteDM();
    private final IEstudianteRepositorio estudianteDAO = new EstudianteDAO();

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cbGenero.setItems(FXCollections.observableArrayList(estudianteDM.obtenerGeneros()));
        ocultarMensajesDeError();
    }

    @FXML
    private void registrar(ActionEvent evento) {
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

            Usuario cuenta = estudianteDM.crearCuentaDeEstudiante(estudiante.getMatricula(),
                    contrasenia);
            estudianteDAO.registrarEstudiante(estudiante, cuenta);
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, MENSAJE_EXITO,
                    Alert.AlertType.INFORMATION);
            irAlMenuPrincipal();
        } catch (IllegalStateException excepcion) {
            Utilidades.mostrarAlertaSimple(TITULO_REGISTRO, excepcion.getMessage(),
                    Alert.AlertType.WARNING);
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, "Falló el registro del estudiante.", excepcion);
            Utilidades.mostrarAlertaSimple(TITULO_ERROR, MENSAJE_ERROR_BASE_DATOS,
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelar(ActionEvent evento) {
        if (Utilidades.mostrarAlertaConfirmacion(TITULO_REGISTRO, MENSAJE_CONFIRMAR_CANCELAR)) {
            irAlMenuPrincipal();
        }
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
        return estudiante;
    }

    private boolean sonDatosValidos(Estudiante estudiante, String contrasenia) {
        lblErrorNombre.setVisible(estudiante.getNombre().isEmpty());
        lblErrorApellidoPaterno.setVisible(estudiante.getApellidoPaterno().isEmpty());
        lblErrorMatricula.setVisible(!estudianteDM.isMatriculaValida(estudiante.getMatricula()));
        lblErrorCorreo.setVisible(!estudianteDM.isCorreoValido(estudiante.getCorreo()));
        lblErrorTelefono.setVisible(!estudianteDM.isTelefonoValido(estudiante.getTelefono()));
        lblErrorContrasenia.setVisible(!estudianteDM.isContraseniaValida(contrasenia));
        lblErrorGenero.setVisible(estudiante.getGenero() == null);
        return !hayMensajesDeErrorVisibles();
    }

    private void avisarSiFaltanCampos(Estudiante estudiante, String contrasenia) {
        boolean faltanCampos = estudiante.getNombre().isEmpty()
                || estudiante.getApellidoPaterno().isEmpty()
                || estudiante.getMatricula().isEmpty()
                || estudiante.getCorreo().isEmpty()
                || estudiante.getTelefono().isEmpty()
                || contrasenia.isEmpty()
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

    private void irAlMenuPrincipal() {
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
