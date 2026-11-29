package sgracme.dominio;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import sgracme.dominio.contrato.IAutenticacionRepositorio;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.modelo.dao.AutenticacionDAO;
import sgracme.utilidad.Utilidades;

/**
 * Concentra las reglas de negocio del inicio de sesión: valida las credenciales,
 * verifica que la cuenta esté activa y bloquea el acceso tras varios intentos
 * fallidos consecutivos.
 *
 * @author Ignacio Calixto León
 */
public class AutenticacionDM {

    private static final int MAXIMO_INTENTOS_FALLIDOS = 3;
    private static final int MINUTOS_DEL_PRIMER_BLOQUEO = 15;
    private static final int MINUTOS_DEL_BLOQUEO_REINCIDENTE = 30;

    private static final String MENSAJE_CAMPOS_VACIOS =
            "Faltan campos por llenar.";
    private static final String MENSAJE_BLOQUEO =
            "La cuenta está bloqueada temporalmente. Inténtalo de nuevo en %d minutos.";
    private static final String MENSAJE_BLOQUEO_INMEDIATO =
            "La cuenta está bloqueada temporalmente. Inténtalo de nuevo en menos de un minuto.";
    private static final String MENSAJE_CUENTA_INACTIVA =
            "La cuenta está inactiva, por lo que no puede acceder al sistema. "
            + "Acuda con el coordinador.";
    private static final String MENSAJE_CUENTA_SIN_PERFIL =
            "La cuenta no tiene un estudiante o un personal asociado. "
            + "Acuda con el coordinador.";

    private final IAutenticacionRepositorio autenticacionDAO = new AutenticacionDAO();

    private int intentosFallidos;
    private int bloqueosAplicados;
    private LocalDateTime finDelBloqueo;

    /**
     * Valida las credenciales recibidas y devuelve la sesión del usuario.
     *
     * @param nombreUsuario nombre de usuario capturado
     * @param contrasenia contraseña capturada, sin cifrar
     * @return la sesión del usuario, o un valor vacío si las credenciales no coinciden
     * @throws SQLException si falla la consulta a la base de datos
     * @throws IllegalArgumentException si alguno de los campos viene vacío
     * @throws IllegalStateException si la cuenta está bloqueada, inactiva o sin perfil
     */
    public Optional<SesionUsuario> iniciarSesion(String nombreUsuario, String contrasenia)
            throws SQLException {
        validarQueNoEsteBloqueada();
        validarCamposObligatorios(nombreUsuario, contrasenia);

        Optional<SesionUsuario> sesion = autenticacionDAO.autenticar(nombreUsuario,
                Utilidades.generarCifradoSHA256(contrasenia));
        if (!sesion.isPresent()) {
            registrarIntentoFallido();
            return Optional.empty();
        }

        validarCuenta(sesion.get());
        reiniciarIntentos();
        return sesion;
    }

    /**
     * Indica cuántos intentos le quedan al usuario antes de que se bloquee la cuenta.
     *
     * @return el número de intentos restantes
     */
    public int getIntentosRestantes() {
        return MAXIMO_INTENTOS_FALLIDOS - intentosFallidos;
    }

    private void validarQueNoEsteBloqueada() {
        if (finDelBloqueo == null) {
            return;
        }

        LocalDateTime momentoActual = LocalDateTime.now();
        if (momentoActual.isAfter(finDelBloqueo)) {
            finDelBloqueo = null;
            intentosFallidos = 0;
            return;
        }

        long minutosRestantes = Duration.between(momentoActual, finDelBloqueo).toMinutes();
        if (minutosRestantes <= 0) {
            throw new IllegalStateException(MENSAJE_BLOQUEO_INMEDIATO);
        }
        throw new IllegalStateException(String.format(MENSAJE_BLOQUEO, minutosRestantes));
    }

    private void validarCamposObligatorios(String nombreUsuario, String contrasenia) {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()
                || contrasenia == null || contrasenia.isEmpty()) {
            throw new IllegalArgumentException(MENSAJE_CAMPOS_VACIOS);
        }
    }

    private void validarCuenta(SesionUsuario sesion) {
        if (sesion.getIdEstudiante() == null && sesion.getIdPersonal() == null) {
            throw new IllegalStateException(MENSAJE_CUENTA_SIN_PERFIL);
        }
        if (!sesion.isActivo()) {
            throw new IllegalStateException(MENSAJE_CUENTA_INACTIVA);
        }
    }

    private void registrarIntentoFallido() {
        intentosFallidos++;
        if (intentosFallidos < MAXIMO_INTENTOS_FALLIDOS) {
            return;
        }

        // El segundo bloqueo y los siguientes duran más porque el ERS castiga la reincidencia.
        int minutosDeBloqueo = bloqueosAplicados == 0
                ? MINUTOS_DEL_PRIMER_BLOQUEO
                : MINUTOS_DEL_BLOQUEO_REINCIDENTE;
        finDelBloqueo = LocalDateTime.now().plusMinutes(minutosDeBloqueo);
        bloqueosAplicados++;
        intentosFallidos = 0;
        throw new IllegalStateException(String.format(MENSAJE_BLOQUEO, minutosDeBloqueo));
    }

    private void reiniciarIntentos() {
        intentosFallidos = 0;
        bloqueosAplicados = 0;
        finDelBloqueo = null;
    }
}
