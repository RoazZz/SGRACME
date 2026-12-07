package sgracme.dominio.contrato;

import java.time.LocalDateTime;
import java.util.Optional;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.dominio.pojo.Usuario;

/**
 * Define las operaciones de acceso a datos de la cuenta con la que un usuario
 * inicia sesión, incluido el control de sus intentos fallidos.
 *
 * @author Ignacio Calixto León
 */
public interface IAutenticacionRepositorio {

    Optional<Usuario> obtenerUsuarioPorNombre(String nombreUsuario) throws RuntimeException;

    void actualizarEstadoDeAcceso(int idUsuario, int intentosFallidos,
            LocalDateTime bloqueadoHasta) throws RuntimeException;

    SesionUsuario obtenerSesionUsuario(int idUsuario) throws RuntimeException;
}