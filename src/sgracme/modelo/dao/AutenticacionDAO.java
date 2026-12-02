package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import sgracme.dominio.contrato.IAutenticacionRepositorio;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las consultas que validan las credenciales de un usuario y
 * recuperan el rol y los datos del estudiante o del personal asociado.
 *
 * @author Ignacio Calixto León
 */
public class AutenticacionDAO implements IAutenticacionRepositorio {

    public static final int CREDENCIALES_INCORRECTAS = -1;

    private static final String ESTADO_ACTIVO = "activo";

    private static final String MENSAJE_ERROR_CONSULTA =
            "No se pudo consultar las credenciales. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_DATOS_INCOMPLETOS =
            "Error en la integridad de los datos. Por favor, inténtelo más tarde.";

    private static final String VERIFICAR_CREDENCIALES =
            "SELECT id_usuario FROM usuario "
            + "WHERE nombre_usuario = ? AND contrasenia = ?";

    private static final String CONSULTAR_SESION_USUARIO =
            "SELECT usuario.id_usuario, usuario.nombre_usuario, rol.nombre_rol, "
            + "estudiante.id_estudiante, estudiante.estado AS estado_estudiante, "
            + "estudiante.nombre AS nombre_estudiante, "
            + "estudiante.apellido_paterno AS apellido_paterno_estudiante, "
            + "estudiante.apellido_materno AS apellido_materno_estudiante, "
            + "personal.id_personal, personal.estado AS estado_personal, "
            + "personal.nombre AS nombre_personal, "
            + "personal.apellido_paterno AS apellido_paterno_personal, "
            + "personal.apellido_materno AS apellido_materno_personal "
            + "FROM usuario "
            + "INNER JOIN rol ON rol.id_rol = usuario.id_rol "
            + "LEFT JOIN estudiante ON estudiante.id_usuario = usuario.id_usuario "
            + "LEFT JOIN personal ON personal.id_usuario = usuario.id_usuario "
            + "WHERE usuario.id_usuario = ?";

    @Override
    public int verificarCredenciales(String nombreUsuario, String contraseniaCifrada)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(VERIFICAR_CREDENCIALES)) {
            sentencia.setString(1, nombreUsuario);
            sentencia.setString(2, contraseniaCifrada);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("id_usuario");
                }
                return CREDENCIALES_INCORRECTAS;
            }
        } catch (SQLException excepcion) {
            throw new RuntimeException(MENSAJE_ERROR_CONSULTA, excepcion);
        }
    }

    @Override
    public SesionUsuario obtenerSesionUsuario(int idUsuario) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_SESION_USUARIO)) {
            sentencia.setInt(1, idUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new RuntimeException(MENSAJE_DATOS_INCOMPLETOS);
                }

                SesionUsuario sesion = new SesionUsuario();
                sesion.setIdUsuario(resultado.getInt("id_usuario"));
                sesion.setNombreUsuario(resultado.getString("nombre_usuario"));
                sesion.setNombreRol(resultado.getString("nombre_rol"));

                int idEstudiante = resultado.getInt("id_estudiante");
                if (!resultado.wasNull()) {
                    sesion.setIdEstudiante(idEstudiante);
                    sesion.setNombreCompleto(armarNombreCompleto(
                            resultado.getString("nombre_estudiante"),
                            resultado.getString("apellido_paterno_estudiante"),
                            resultado.getString("apellido_materno_estudiante")));
                    sesion.setActivo(
                            ESTADO_ACTIVO.equals(resultado.getString("estado_estudiante")));
                    return sesion;
                }

                int idPersonal = resultado.getInt("id_personal");
                if (!resultado.wasNull()) {
                    sesion.setIdPersonal(idPersonal);
                    sesion.setNombreCompleto(armarNombreCompleto(
                            resultado.getString("nombre_personal"),
                            resultado.getString("apellido_paterno_personal"),
                            resultado.getString("apellido_materno_personal")));
                    sesion.setActivo(
                            ESTADO_ACTIVO.equals(resultado.getString("estado_personal")));
                }
                return sesion;
            }
        } catch (SQLException excepcion) {
            throw new RuntimeException(MENSAJE_ERROR_CONSULTA, excepcion);
        }
    }

    private String armarNombreCompleto(String nombre, String apellidoPaterno,
            String apellidoMaterno) {
        StringBuilder nombreCompleto = new StringBuilder(nombre);
        nombreCompleto.append(" ").append(apellidoPaterno);
        if (apellidoMaterno != null && !apellidoMaterno.isEmpty()) {
            nombreCompleto.append(" ").append(apellidoMaterno);
        }
        return nombreCompleto.toString();
    }
}