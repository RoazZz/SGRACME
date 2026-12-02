package sgracme.dominio.contrato;

import sgracme.dominio.pojo.SesionUsuario;

/**
 * Define las operaciones de acceso a datos que validan las credenciales de un
 * usuario y recuperan los datos de su sesión.
 *
 * @author Ignacio Calixto León
 */
public interface IAutenticacionRepositorio {

    int CREDENCIALES_INCORRECTAS = -1;

    int verificarCredenciales(String nombreUsuario, String contraseniaCifrada)
            throws RuntimeException;

    SesionUsuario obtenerSesionUsuario(int idUsuario) throws RuntimeException;
}