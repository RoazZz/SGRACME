package sgracme.utilidad;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Proporciona métodos de utilidad para generar hashes SHA-256
 * y mostrar alertas simples en la interfaz.
 *
 * @author Alejandro González Lara
 * @author Ignacio Calixto León
 */
public class Utilidades {
    
    public static String generarCifradoSHA256(String dato) throws RuntimeException {
        
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(dato.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hexadecimal = Integer.toHexString(0xff & b);
                if(hexadecimal.length() == 1){
                    hexString.append('0');
                }
                hexString.append(hexadecimal);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException excepcion) {
            throw new RuntimeException("Error al cifrar la información.", excepcion);
        }
    }
    
    public static void mostrarAlertaSimple(String titulo, String contenido,
            Alert.AlertType tipo){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }

    public static boolean mostrarAlertaConfirmacion(String titulo, String contenido){
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }
    
}
