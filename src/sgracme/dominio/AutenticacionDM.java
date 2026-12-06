package sgracme.dominio;

import java.time.LocalDateTime;
import sgracme.dominio.contrato.IAutenticacionRepositorio;
import sgracme.dominio.pojo.SesionUsuario;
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

    private static final String MENSAJE_CAMPOS_VACIOS = "Faltan campos por llenar.";
    private static final String MENSAJE_BLOQUEO =
            "Credenciales incorrectas. Ha superado el límite de intentos, vuelva a "
            + "intentarlo después de %d minutos.";

    private final IAutenticacionRepositorio autenticacionDAO = new AutenticacionDAO();

    private int intentosFallidos;
    private LocalDateTime finDelBloqueo;

    public SesionUsuario iniciarSesion(String nombreUsuario, String contrasenia)
            throws RuntimeException {
        validarQueNoEsteBloqueada();
        validarCamposObligatorios(nombreUsuario, contrasenia);

        int idUsuario = autenticacionDAO.verificarCredenciales(nombreUsuario,
                Utilidades.generarCifradoSHA256(contrasenia));
        if (idUsuario == IAutenticacionRepositorio.CREDENCIALES_INCORRECTAS) {
            registrarIntentoFallido();
            return null;
        }

        SesionUsuario sesion = autenticacionDAO.obtenerSesionUsuario(idUsuario);
        
        if (!esCuentaUtilizable(sesion)) {
            registrarIntentoFallido();
            return null;
        }

        reiniciarIntentos();
        return sesion;
    }

    public int getMinutosDeBloqueo() {
        return MINUTOS_DE_BLOQUEO;
    }

    private void validarQueNoEsteBloqueada() {
        if (finDelBloqueo == null) {
            return;
        }

        LocalDateTime momentoActual = FechaHoraSistema.momentoActual();
        if (momentoActual.isAfter(finDelBloqueo)) {
            finDelBloqueo = null;
            intentosFallidos = 0;
            return;
        }

        throw new IllegalStateException(String.format(MENSAJE_BLOQUEO, MINUTOS_DE_BLOQUEO));
    }

    private void validarCamposObligatorios(String nombreUsuario, String contrasenia) {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()
                || contrasenia == null || contrasenia.isEmpty()) {
            throw new IllegalArgumentException(MENSAJE_CAMPOS_VACIOS);
        }
    }

    private boolean esCuentaUtilizable(SesionUsuario sesion) {
        return sesion.isActivo()
                && (sesion.getIdEstudiante() != null || sesion.getIdPersonal() != null);
    }

    private void registrarIntentoFallido() {
        intentosFallidos++;
        if (intentosFallidos < MAXIMO_INTENTOS_FALLIDOS) {
            return;
        }

        finDelBloqueo = FechaHoraSistema.momentoActual().plusMinutes(MINUTOS_DE_BLOQUEO);
        intentosFallidos = 0;
        throw new IllegalStateException(String.format(MENSAJE_BLOQUEO, MINUTOS_DE_BLOQUEO));
    }

    private void reiniciarIntentos() {
        intentosFallidos = 0;
        finDelBloqueo = null;
    }
}