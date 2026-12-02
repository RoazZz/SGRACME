package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.util.Optional;
import sgracme.dominio.pojo.Rol;

/**
 * Define las operaciones de acceso a los roles de usuario.
 *
 * @author Ignacio Calixto León
 */
public interface IRolRepositorio {

    Optional<Rol> obtenerRolPorNombre(String nombreRol) throws RuntimeException;
}
