package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.Optional;
import sgracme.dominio.contrato.IAutenticacionRepositorio;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las consultas que validan las credenciales de un usuario y
 * recuperan el rol y los datos del estudiante o del personal asociado.
 *
 * @author Ignacio Calixto León
 */
public class AutenticacionDAO implements IAutenticacionRepositorio {

    private static final String ESTADO_ACTIVO = "activo";

    private static final String MENSAJE_ERROR_CONSULTA =
            "No se pudo consultar las credenciales. Por favor, inténtelo más tarde.";
    private static final String MENSAJE_DATOS_INCOMPLETOS =
            "Error en la integridad de los datos. Por favor, inténtelo más tarde.";

    private static final String CONSULTAR_USUARIO_POR_NOMBRE
            = "SELECT id_usuario, nombre_usuario, contrasenia, id_rol, intentos_fallidos, "
            + "bloqueado_hasta "
            + "FROM usuario "
            + "WHERE nombre_usuario = ?";

    private static final String ACTUALIZAR_ESTADO_DE_ACCESO
            = "UPDATE usuario SET intentos_fallidos = ?, bloqueado_hasta = ? "
            + "WHERE id_usuario = ?";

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
    public Optional<Usuario> obtenerUsuarioPorNombre(String nombreUsuario)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentencia
                = conexion.prepareStatement(CONSULTAR_USUARIO_POR_NOMBRE)) {
            sentencia.setString(1, nombreUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }

                Usuario usuario = new Usuario(
                        resultado.getInt("id_usuario"),
                        resultado.getString("nombre_usuario"),
                        resultado.getString("contrasenia"),
                        resultado.getInt("id_rol"));
                usuario.setIntentosFallidos(resultado.getInt("intentos_fallidos"));
                usuario.setBloqueadoHasta(
                        resultado.getObject("bloqueado_hasta", LocalDateTime.class));
                return Optional.of(usuario);
            }
        } catch (SQLException excepcion) {
            throw new RuntimeException(MENSAJE_ERROR_CONSULTA, excepcion);
        }
    }

    @Override
    public void actualizarEstadoDeAcceso(int idUsuario, int intentosFallidos,
            LocalDateTime bloqueadoHasta) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentencia
                = conexion.prepareStatement(ACTUALIZAR_ESTADO_DE_ACCESO)) {
            sentencia.setInt(1, intentosFallidos);
            if (bloqueadoHasta == null) {
                sentencia.setNull(2, Types.TIMESTAMP);
            } else {
                sentencia.setObject(2, bloqueadoHasta);
            }
            sentencia.setInt(3, idUsuario);
            sentencia.executeUpdate();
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