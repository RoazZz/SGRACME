package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IRolRepositorio;
import sgracme.dominio.pojo.Rol;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla rol.
 *
 * @author Ignacio Calixto León
 */
public class RolDAO implements IRolRepositorio {

    private static final Logger REGISTRADOR = Logger.getLogger(RolDAO.class.getName());

    private static final String CONSULTAR_ROL_POR_NOMBRE = "SELECT id_rol, nombre_rol FROM rol WHERE nombre_rol = ?";

    @Override
    public Optional<Rol> obtenerRolPorNombre(String nombreRol) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_ROL_POR_NOMBRE)) {
            sentencia.setString(1, nombreRol);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(new Rol(
                            resultado.getInt("id_rol"),
                            resultado.getString("nombre_rol")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar el rol por nombre", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }
}