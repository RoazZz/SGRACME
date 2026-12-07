package sgracme.dominio;

import java.time.LocalDateTime;
import java.util.Optional;
import sgracme.dominio.contrato.IAutenticacionRepositorio;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.dao.AutenticacionDAO;
import sgracme.utilidad.FechaHoraSistema;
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
    private static final int MINUTOS_DE_BLOQUEO = 5;
    private static final int SIN_INTENTOS_FALLIDOS = 0;

    private static final String MENSAJE_CAMPOS_VACIOS = "Faltan campos por llenar.";
    private static final String MENSAJE_BLOQUEO =
            "Credenciales incorrectas. Ha superado el límite de intentos, vuelva a "
            + "intentarlo después de %d minutos.";

    private final IAutenticacionRepositorio autenticacionRepositorio;

    public AutenticacionDM() {
        this(new AutenticacionDAO());
    }

    public AutenticacionDM(IAutenticacionRepositorio autenticacionRepositorio) {
        this.autenticacionRepositorio = autenticacionRepositorio;
    }

    public SesionUsuario iniciarSesion(String nombreUsuario, String contrasenia)
            throws RuntimeException {
        validarCamposObligatorios(nombreUsuario, contrasenia);

        Optional<Usuario> cuentaConsultada =
                autenticacionRepositorio.obtenerUsuarioPorNombre(nombreUsuario);
        if (!cuentaConsultada.isPresent()) {
            return null;
        }

        Usuario cuenta = cuentaConsultada.get();
        validarQueNoEsteBloqueada(cuenta);

        if (!Utilidades.generarCifradoSHA256(contrasenia).equals(cuenta.getContrasenia())) {
            registrarIntentoFallido(cuenta);
            return null;
        }

        SesionUsuario sesion =
                autenticacionRepositorio.obtenerSesionUsuario(cuenta.getIdUsuario());
        if (!esCuentaUtilizable(sesion)) {
            registrarIntentoFallido(cuenta);
            return null;
        }

        autenticacionRepositorio.actualizarEstadoDeAcceso(cuenta.getIdUsuario(),
                SIN_INTENTOS_FALLIDOS, null);
        return sesion;
    }

    public int getMinutosDeBloqueo() {
        return MINUTOS_DE_BLOQUEO;
    }

    private void validarCamposObligatorios(String nombreUsuario, String contrasenia) {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()
                || contrasenia == null || contrasenia.isEmpty()) {
            throw new IllegalArgumentException(MENSAJE_CAMPOS_VACIOS);
        }
    }

    private void validarQueNoEsteBloqueada(Usuario cuenta) {
        LocalDateTime finDelBloqueo = cuenta.getBloqueadoHasta();
        if (finDelBloqueo == null || FechaHoraSistema.momentoActual().isAfter(finDelBloqueo)) {
            return;
        }
        throw new IllegalStateException(String.format(MENSAJE_BLOQUEO, MINUTOS_DE_BLOQUEO));
    }

    private boolean esCuentaUtilizable(SesionUsuario sesion) {
        return sesion.isActivo()
                && (sesion.getIdEstudiante() != null || sesion.getIdPersonal() != null);
    }

    private void registrarIntentoFallido(Usuario cuenta) {
        int intentosFallidos = cuenta.getIntentosFallidos() + 1;
        if (intentosFallidos < MAXIMO_INTENTOS_FALLIDOS) {
            autenticacionRepositorio.actualizarEstadoDeAcceso(cuenta.getIdUsuario(),
                    intentosFallidos, null);
            return;
        }

        autenticacionRepositorio.actualizarEstadoDeAcceso(cuenta.getIdUsuario(),
                SIN_INTENTOS_FALLIDOS,
                FechaHoraSistema.momentoActual().plusMinutes(MINUTOS_DE_BLOQUEO));
        throw new IllegalStateException(String.format(MENSAJE_BLOQUEO, MINUTOS_DE_BLOQUEO));
    }
}