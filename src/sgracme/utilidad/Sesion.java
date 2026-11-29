package sgracme.utilidad;

import sgracme.dominio.pojo.SesionUsuario;

/**
 * Conserva los datos del usuario que inició sesión para que las demás
 * pantallas del sistema puedan consultarlos sin volver a la base de datos.
 *
 * @author Ignacio Calixto León
 */
public class Sesion {

    private static SesionUsuario usuarioAutenticado;

    private Sesion() {
    }

    public static SesionUsuario getUsuarioAutenticado() {
        return usuarioAutenticado;
    }

    public static void iniciarSesion(SesionUsuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("No se puede iniciar una sesión sin usuario.");
        }
        usuarioAutenticado = usuario;
    }

    public static void cerrarSesion() {
        usuarioAutenticado = null;
    }

    public static boolean hayUsuarioAutenticado() {
        return usuarioAutenticado != null;
    }
}
