package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IPersonalRepositorio;
import sgracme.dominio.dto.PersonalDTO;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Personal;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de gestión del Personal.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Alejandro Gonzalez Lara
 */
public class PersonalDAO implements IPersonalRepositorio {

    private static final Logger REGISTRADOR =
            Logger.getLogger(PersonalDAO.class.getName());
    
    private static final String CONSULTA_EXISTE_PERSONAL_DUPLICADO =
    "SELECT EXISTS ("
            + "SELECT 1 FROM personal "
            + "WHERE (numero_personal = ? "
            + "OR (telefono = ? AND estado = ?) "
            + "OR (correo = ? AND estado = ?)) "
            + "AND id_personal <> ?) "
            + "OR EXISTS ("
            + "SELECT 1 FROM usuario "
            + "WHERE nombre_usuario = ? AND id_usuario <> ?)";
    
    private static final String CONSULTA_EXISTE_PERSONAL_EDITADO_DUPLICADO =
    "SELECT EXISTS ("
            + "SELECT 1 FROM personal "
            + "WHERE (telefono = ? OR correo = ?) "
            + "AND estado = ? "
            + "AND id_personal <> ?)";
    
    private static final String REGISTRO_USUARIO =
    "INSERT INTO usuario (nombre_usuario, contrasenia, id_rol) "
            + "VALUES (?, ?, ?)";

    private static final String REGISTRO_PERSONAL =
    "INSERT INTO personal (nombre, apellido_paterno, apellido_materno, "
            + "correo, telefono, numero_personal, estado, id_usuario) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String CONSULTA_BASE_PERSONAL =    
        "SELECT p.id_personal, p.nombre, p.apellido_paterno, "
        + "p.apellido_materno, p.correo, p.telefono, p.numero_personal, "
        + "p.estado, u.id_usuario, u.nombre_usuario, "
        + "u.id_rol, r.nombre_rol "
        + "FROM personal p "
        + "INNER JOIN usuario u ON p.id_usuario = u.id_usuario "
        + "INNER JOIN rol r ON u.id_rol = r.id_rol";
  
    private static final String CONSULTA_PERSONAL_POR_ID =
        "SELECT p.id_personal, p.nombre, p.apellido_paterno, "
            + "p.apellido_materno, p.numero_personal, p.id_usuario, p.estado, "
            + "u.nombre_usuario, p.telefono, p.correo, "
            + "u.id_rol, r.nombre_rol "
            + "FROM personal p "
            + "INNER JOIN usuario u ON p.id_usuario = u.id_usuario "
            + "INNER JOIN rol r ON u.id_rol = r.id_rol "
            + "WHERE p.id_personal = ? AND p.estado = ?";

    private static final String CONSULTAR_PERSONAL_ACTIVO =
            CONSULTA_BASE_PERSONAL + " WHERE p.estado = ? AND r.nombre_rol IN (?, ?)";

    private static final String FILTRAR_PERSONAL_POR_CRITERIO =
            " AND (LOCATE(LOWER(?), LOWER(CONCAT_WS(' ', p.nombre, "
            + "p.apellido_paterno, p.apellido_materno))) > 0 "
            + "OR LOCATE(LOWER(?), LOWER(u.nombre_usuario)) > 0 "
            + "OR LOCATE(LOWER(?), LOWER(p.numero_personal)) > 0 "
            + "OR LOCATE(LOWER(?), LOWER(p.correo)) > 0)";

    private static final String FILTRAR_PERSONAL_POR_ROL =
            " AND r.nombre_rol = ?";

    private static final String ORDENAR_PERSONAL =
            " ORDER BY p.nombre, p.apellido_paterno, p.apellido_materno, p.id_personal";

    private static final String ACTUALIZAR_PERSONAL =
            "UPDATE personal SET nombre = ?, apellido_paterno = ?, "
            + "apellido_materno = ?, correo = ?, telefono = ? "
            + "WHERE id_personal = ?";
    
    private static final String ACTUALIZAR_CONTRASENIA_USUARIO =
            "UPDATE usuario SET contrasenia = ? WHERE id_usuario = ?";

    private static final String INACTIVAR_PERSONAL =
            "UPDATE personal SET estado = ? WHERE id_personal = ?";

    @Override
    public boolean isPersonalDuplicado(PersonalDTO personalDTO) throws RuntimeException{
        
        Personal personal = personalDTO.getPersonal();
        Usuario usuario = personalDTO.getUsuario();
        
        try(Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consultaExistePersonalDuplicado = 
                        conexion.prepareStatement(CONSULTA_EXISTE_PERSONAL_DUPLICADO)){
            
            consultaExistePersonalDuplicado.setString(1, personal.getNumeroPersonal());
            consultaExistePersonalDuplicado.setString(2, personal.getTelefono());
            consultaExistePersonalDuplicado.setString(3, Estado.ACTIVO.getValorBaseDatos());
            consultaExistePersonalDuplicado.setString(4, personal.getCorreo());
            consultaExistePersonalDuplicado.setString(5,
                    Estado.ACTIVO.getValorBaseDatos());
            consultaExistePersonalDuplicado.setInt(6, personal.getIdPersonal());
            consultaExistePersonalDuplicado.setString(7, usuario.getNombreUsuario());
            consultaExistePersonalDuplicado.setInt(8, usuario.getIdUsuario());
            
            try(ResultSet resultado = consultaExistePersonalDuplicado.executeQuery()){
                return resultado.next() && resultado.getBoolean(1);
            }
        
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error al comprobar consulta de si existe personal duplicado",
                    excepcionSQL
            );
            
            throw new RuntimeException("Error al comprobar registros duplicados", excepcionSQL);
        }
    }
    
    @Override
    public boolean isPersonalEditadoDuplicado(PersonalDTO personalDTO) throws RuntimeException{
        Personal personal = personalDTO.getPersonal();
        
        try(Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consultaExistePersonalEditadoDuplicado = 
                        conexion.prepareStatement(CONSULTA_EXISTE_PERSONAL_EDITADO_DUPLICADO)){
            
            consultaExistePersonalEditadoDuplicado.setString(1, personal.getTelefono());
            consultaExistePersonalEditadoDuplicado.setString(2, personal.getCorreo());
            consultaExistePersonalEditadoDuplicado.setString(3, Estado.ACTIVO.getValorBaseDatos());
            consultaExistePersonalEditadoDuplicado.setInt(4, personal.getIdPersonal());
            
            try(ResultSet resultado = consultaExistePersonalEditadoDuplicado.executeQuery()){
                return resultado.next() && resultado.getBoolean(1);
            }
            
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error al comprobar consulta de si existe personal duplicado",
                    excepcionSQL
            );
            
            throw new RuntimeException("Error al comprobar registros duplicados", excepcionSQL);
        }
    }

    @Override
    public int registrarPersonal(PersonalDTO personalDTO) throws RuntimeException {

        Usuario usuario = personalDTO.getUsuario();
        Personal personal = personalDTO.getPersonal();

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement sentenciaRegistrarUsuario
                        = conexion.prepareStatement(
                                REGISTRO_USUARIO,
                                Statement.RETURN_GENERATED_KEYS)) {

                    sentenciaRegistrarUsuario.setString(1, usuario.getNombreUsuario());
                    sentenciaRegistrarUsuario.setString(2, usuario.getContrasenia());
                    sentenciaRegistrarUsuario.setInt(3, usuario.getIdRol());

                    int filasAfectadas = sentenciaRegistrarUsuario.executeUpdate();

                    if (filasAfectadas != 1) {
                        throw new SQLException("Error al registrar al usuario");
                    }

                    // Personal tiene un usuario, necesita recuperar el ID generado.
                    try (ResultSet idUsuarioGenerado
                            = sentenciaRegistrarUsuario.getGeneratedKeys()) {

                        if (!idUsuarioGenerado.next()) {
                            throw new SQLException("Error al obtener el ID del usuario.");
                        }

                        usuario.setIdUsuario(idUsuarioGenerado.getInt(1));
                    }
                }

                personal.setIdUsuario(usuario.getIdUsuario());

                try (PreparedStatement sentenciaRegistrarPersonal
                        = conexion.prepareStatement(REGISTRO_PERSONAL)) {

                    sentenciaRegistrarPersonal.setString(1, personal.getNombre());
                    sentenciaRegistrarPersonal.setString(2, personal.getApellidoPaterno());
                    sentenciaRegistrarPersonal.setString(3, personal.getApellidoMaterno());
                    sentenciaRegistrarPersonal.setString(4, personal.getCorreo());
                    sentenciaRegistrarPersonal.setString(5, personal.getTelefono());
                    sentenciaRegistrarPersonal.setString(6, personal.getNumeroPersonal());
                    sentenciaRegistrarPersonal.setString(
                            7, personal.getEstado().getValorBaseDatos());
                    sentenciaRegistrarPersonal.setInt(8, personal.getIdUsuario());

                    int filasAfectadas = sentenciaRegistrarPersonal.executeUpdate();

                    if (filasAfectadas != 1) {
                        throw new SQLException("Error al registrar al personal.");
                    }
                }

                conexion.commit();
                return 1;

            } catch (SQLException excepcionSQL) {

                try {
                    conexion.rollback();
                } catch (SQLException excepcionRollback) {
                    excepcionSQL.addSuppressed(excepcionRollback);
                }

                REGISTRADOR.log(
                        Level.SEVERE,
                        "Error al registrar el personal y su usuario.",
                        excepcionSQL
                );

                throw new RuntimeException(
                        "Error al registrar el personal y su usuario.",
                        excepcionSQL
                );
            }

        } catch (SQLException excepcionSQL) {

            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error de conexión al registrar el personal.",
                    excepcionSQL
            );

            throw new RuntimeException(
                    "Error al registrar el personal.",
                    excepcionSQL
            );
        }
    }

    @Override
    public PersonalDTO consultarPersonal(int idPersonal) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consultarPersonalPorId =
                        conexion.prepareStatement(CONSULTA_PERSONAL_POR_ID)) {

            consultarPersonalPorId.setInt(1, idPersonal);
            consultarPersonalPorId.setString(2, Estado.ACTIVO.getValorBaseDatos());

            try (ResultSet resultado = consultarPersonalPorId.executeQuery()) {
                if (resultado.next()) {
                    
                    Personal personal = new Personal();
                    personal.setIdPersonal(resultado.getInt("id_personal"));
                    personal.setNombre(resultado.getString("nombre"));
                    personal.setApellidoPaterno(resultado.getString("apellido_paterno"));
                    personal.setApellidoMaterno(
                        (resultado.getString("apellido_materno") != null) ? resultado.getString("apellido_materno") : "");
                    personal.setNumeroPersonal(resultado.getString("numero_personal"));
                    personal.setCorreo(resultado.getString("correo"));
                    personal.setTelefono(resultado.getString("telefono"));
                    personal.setEstado(Estado.obtenerPorValorBaseDatos(resultado.getString("estado")));
                    personal.setIdUsuario(resultado.getInt("id_usuario"));
                    
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(resultado.getInt("id_usuario"));
                    usuario.setNombreUsuario(resultado.getString("nombre_usuario"));
                    usuario.setIdRol(resultado.getInt("id_rol"));
                    
                    Rol rol = new Rol();
                    rol.setIdRol(resultado.getInt("id_rol"));
                    rol.setNombreRol(resultado.getString("nombre_rol"));
                    
                    PersonalDTO personalDTO = new PersonalDTO(personal, usuario, rol);
                    
                    return personalDTO;
                }
                return null;
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error al consultar el personal por ID",
                    excepcionSQL);
            
            throw new RuntimeException(
                    "Error al obtener al personal", excepcionSQL);
        }
    }

    @Override
    public List<PersonalDTO> consultarPersonal() throws RuntimeException {
        return consultarListaPersonal("");
    }

    @Override
    public List<PersonalDTO> buscarPersonal(String criterio) throws RuntimeException {
        return consultarListaPersonal(FILTRAR_PERSONAL_POR_CRITERIO,
                criterio, criterio, criterio, criterio);
    }

    @Override
    public List<PersonalDTO> filtrarPersonalPorRol(String nombreRol)
            throws RuntimeException {
        return consultarListaPersonal(FILTRAR_PERSONAL_POR_ROL, nombreRol);
    }

    private List<PersonalDTO> consultarListaPersonal(String filtro, String... parametros) {
        String consulta = CONSULTAR_PERSONAL_ACTIVO + filtro + ORDENAR_PERSONAL;
        List<PersonalDTO> listaPersonal = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, Estado.ACTIVO.getValorBaseDatos());
            sentencia.setString(2, Rol.NOMBRE_PERSONAL_ADMINISTRATIVO);
            sentencia.setString(3, Rol.NOMBRE_COORDINADOR);

            for (int indice = 0; indice < parametros.length; indice++) {
                sentencia.setString(indice + 4, parametros[indice]);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    listaPersonal.add(convertirPersonal(resultado));
                }
            }

            return listaPersonal;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al consultar la lista de personal", excepcionSQL);
            throw new RuntimeException(
                    "Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    private PersonalDTO convertirPersonal(ResultSet resultado) throws SQLException {
        String apellidoMaterno = resultado.getString("apellido_materno");

        Personal personal = new Personal(
                resultado.getInt("id_personal"),
                resultado.getString("nombre"),
                resultado.getString("apellido_paterno"),
                apellidoMaterno == null ? "" : apellidoMaterno,
                resultado.getString("numero_personal"),
                resultado.getString("correo"),
                resultado.getString("telefono"),
                Estado.obtenerPorValorBaseDatos(resultado.getString("estado")),
                resultado.getInt("id_usuario")
        );

        Usuario usuario = new Usuario(
                resultado.getInt("id_usuario"),
                resultado.getString("nombre_usuario"),
                null,
                resultado.getInt("id_rol")
        );

        Rol rol = new Rol(
                resultado.getInt("id_rol"),
                resultado.getString("nombre_rol")
        );

        return new PersonalDTO(personal, usuario, rol);
    }

    @Override
    public int actualizarPersonal(PersonalDTO personalDTO) throws RuntimeException {

        Personal personal = personalDTO.getPersonal();
        Usuario usuario = personalDTO.getUsuario();

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                try (PreparedStatement sentenciaActualizarPersonal =
                        conexion.prepareStatement(ACTUALIZAR_PERSONAL)) {

                    sentenciaActualizarPersonal.setString(1, personal.getNombre());
                    sentenciaActualizarPersonal.setString(2, personal.getApellidoPaterno());
                    String apellidoMaterno = personal.getApellidoMaterno();
                    sentenciaActualizarPersonal.setString(3, apellidoMaterno == null
                                                    ? null : apellidoMaterno);
                    sentenciaActualizarPersonal.setString(4, personal.getCorreo());
                    sentenciaActualizarPersonal.setString(5, personal.getTelefono());
                    sentenciaActualizarPersonal.setInt(6, personal.getIdPersonal());

                    int filasAfectadas = sentenciaActualizarPersonal.executeUpdate();

                    if (filasAfectadas > 1) {
                        throw new SQLException(
                                "Se intentó actualizar más de un registro de personal."
                        );
                    }
                }
                
                if (usuario.getContrasenia() != null) {

                    try (PreparedStatement sentenciaActualizarUsuario =
                            conexion.prepareStatement(ACTUALIZAR_CONTRASENIA_USUARIO)) {

                        sentenciaActualizarUsuario.setString(1, usuario.getContrasenia());
                        sentenciaActualizarUsuario.setInt(2, usuario.getIdUsuario());

                        int filasAfectadas = sentenciaActualizarUsuario.executeUpdate();

                        if (filasAfectadas > 1) {
                            throw new SQLException(
                                    "Se intentó actualizar más de una contraseña de usuario."
                            );
                        }
                    }
                }
                
                conexion.commit();
                return 1;

            } catch (SQLException excepcionSQL) {

                try {
                    conexion.rollback();
                } catch (SQLException excepcionRollback) {
                    excepcionSQL.addSuppressed(excepcionRollback);
                }

                REGISTRADOR.log(
                        Level.SEVERE,
                        "Error al actualizar el personal y su contraseña.",
                        excepcionSQL
                );

                throw new RuntimeException(
                        "Error al actualizar el personal.",
                        excepcionSQL
                );
            }

        } catch (SQLException excepcionSQL) {

            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error de conexión al actualizar el personal.",
                    excepcionSQL
            );

            throw new RuntimeException(
                    "Error al actualizar el personal.",
                    excepcionSQL
            );
        }
    }

    @Override
    public int inactivarPersonal(int idPersonal) throws RuntimeException {

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentenciaInactivarPersonal =
                conexion.prepareStatement(INACTIVAR_PERSONAL)) {

            sentenciaInactivarPersonal.setString(
                    1, Estado.INACTIVO.getValorBaseDatos()
            );

            sentenciaInactivarPersonal.setInt(2, idPersonal);

            int filasAfectadas = sentenciaInactivarPersonal.executeUpdate();
            
            if (filasAfectadas > 1) {
                throw new SQLException(
                    "Se intentó inactivar más de un personal"
                );
            }
            return filasAfectadas;
            
        } catch (SQLException excepcionSQL) {

            REGISTRADOR.log(
                    Level.SEVERE,
                    "Error al inactivar el personal.",
                    excepcionSQL
            );

            throw new RuntimeException(
                    "Error al inactivar el personal.",
                    excepcionSQL
            );
        }
    }

}
