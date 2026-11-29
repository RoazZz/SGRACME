package sgracme.dominio;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import sgracme.dominio.contrato.IRolRepositorio;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.dao.RolDAO;
import sgracme.utilidad.Utilidades;

/**
 * Concentra las reglas de negocio del registro de estudiantes: valida el formato
 * de los datos capturados y arma la cuenta con la que el estudiante accederá
 * al sistema.
 *
 * @author Ignacio Calixto León
 */
public class EstudianteDM {

    private static final int LONGITUD_MINIMA_CONTRASENIA = 12;
    private static final int LONGITUD_MAXIMA_MATRICULA = 10;
    private static final int LONGITUD_MAXIMA_CORREO = 254;
    private static final int LONGITUD_TELEFONO = 10;
    private static final int LONGITUD_DE_SERIE_PROHIBIDA = 3;

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[\\w.%+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PATRON_MATRICULA = Pattern.compile("^[A-Za-z0-9]+$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]+$");
    private static final Pattern PATRON_DIGITO = Pattern.compile("[0-9]");
    private static final Pattern PATRON_MINUSCULA = Pattern.compile("[a-záéíóúüñ]");
    private static final Pattern PATRON_CARACTER_ESPECIAL =
            Pattern.compile("[^A-Za-z0-9áéíóúüñÁÉÍÓÚÜÑ]");

    private static final List<String> GENEROS =
            Arrays.asList("Masculino", "Femenino", "Otro");

    private static final String MENSAJE_ROL_INEXISTENTE =
            "No existe el rol de estudiante en la base de datos. Acuda con el coordinador.";

    private final IRolRepositorio rolDAO = new RolDAO();

    public List<String> obtenerGeneros() {
        return GENEROS;
    }

    public Usuario crearCuentaDeEstudiante(String matricula, String contrasenia)
            throws SQLException {
        Optional<Rol> rol = rolDAO.obtenerRolPorNombre(Rol.NOMBRE_ESTUDIANTE);
        if (!rol.isPresent()) {
            throw new IllegalStateException(MENSAJE_ROL_INEXISTENTE);
        }

        Usuario cuenta = new Usuario();
        cuenta.setNombreUsuario(matricula);
        cuenta.setContrasenia(Utilidades.generarCifradoSHA256(contrasenia));
        cuenta.setIdRol(rol.get().getIdRol());
        return cuenta;
    }

    public boolean isMatriculaValida(String matricula) {
        return matricula != null
                && matricula.length() <= LONGITUD_MAXIMA_MATRICULA
                && PATRON_MATRICULA.matcher(matricula).matches();
    }

    public boolean isCorreoValido(String correo) {
        return correo != null
                && correo.length() <= LONGITUD_MAXIMA_CORREO
                && PATRON_CORREO.matcher(correo).matches();
    }

    public boolean isTelefonoValido(String telefono) {
        return telefono != null
                && telefono.length() == LONGITUD_TELEFONO
                && PATRON_TELEFONO.matcher(telefono).matches();
    }

    public boolean isContraseniaValida(String contrasenia) {
        if (contrasenia == null || contrasenia.length() < LONGITUD_MINIMA_CONTRASENIA) {
            return false;
        }
        if (!PATRON_DIGITO.matcher(contrasenia).find()
                || !PATRON_MINUSCULA.matcher(contrasenia).find()
                || !PATRON_CARACTER_ESPECIAL.matcher(contrasenia).find()) {
            return false;
        }
        return !tieneCaracteresSeriados(contrasenia);
    }

    private boolean tieneCaracteresSeriados(String contrasenia) {
        int caracteresSeguidos = 1;
        for (int posicion = 1; posicion < contrasenia.length(); posicion++) {
            int diferencia = contrasenia.charAt(posicion) - contrasenia.charAt(posicion - 1);
            if (diferencia == 1 || diferencia == -1) {
                caracteresSeguidos++;
                if (caracteresSeguidos >= LONGITUD_DE_SERIE_PROHIBIDA) {
                    return true;
                }
            } else {
                caracteresSeguidos = 1;
            }
        }
        return false;
    }
}
