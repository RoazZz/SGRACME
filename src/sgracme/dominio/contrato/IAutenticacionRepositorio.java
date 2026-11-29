package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.util.Optional;
import sgracme.dominio.pojo.SesionUsuario;

/**
 * Define la operación de acceso a datos que valida las credenciales de un usuario.
 *
 * @author Ignacio Calixto León
 */
public interface IAutenticacionRepositorio {

    Optional<SesionUsuario> autenticar(String nombreUsuario, String contraseniaCifrada)
            throws SQLException;
}
