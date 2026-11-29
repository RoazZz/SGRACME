package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla estudiante.
 *
 * @author Ignacio Calixto León
 */
public class EstudianteDAO implements IEstudianteRepositorio {

    private static final String MENSAJE_SIN_IMPLEMENTAR =
            "Esta operación de acceso a estudiantes todavía no está implementada.";

    private static final String CONSULTAR_ESTUDIANTES =
            "SELECT id_estudiante, nombre, apellido_paterno, apellido_materno, matricula, "
            + "correo, telefono, genero, estado, id_usuario, id_personal "
            + "FROM estudiante";

    private static final String FILTRAR_DUPLICADOS =
            " WHERE (matricula = ? OR correo = ? OR telefono = ?) AND id_estudiante <> ?";

    private static final String ORDENAR_ESTUDIANTES = " ORDER BY matricula, id_estudiante";

    private static final String FILTRAR_SIN_AREA_CLINICA =
            " WHERE estado = 'activo' AND NOT EXISTS ("
            + "SELECT 1 FROM residencia "
            + "WHERE residencia.id_estudiante = estudiante.id_estudiante)";

    private static final String EDITAR_ESTUDIANTE =
            "UPDATE estudiante "
            + "SET nombre = ?, apellido_paterno = ?, apellido_materno = ?, correo = ?, "
            + "telefono = ?, genero = ? "
            + "WHERE id_estudiante = ?";

    private static final String INACTIVAR_ESTUDIANTE =
            "UPDATE estudiante SET estado = 'inactivo' "
            + "WHERE id_estudiante = ? AND estado = 'activo'";

    private static final String REGISTRAR_USUARIO =
            "INSERT INTO usuario (nombre_usuario, contrasenia, id_rol) VALUES (?, ?, ?)";

    private static final String REGISTRAR_ESTUDIANTE =
            "INSERT INTO estudiante (nombre, apellido_paterno, apellido_materno, matricula, "
            + "correo, telefono, genero, id_usuario) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    @Override
    public List<Estudiante> obtenerEstudiantesDuplicados(Estudiante estudiante)
            throws SQLException {
        String consulta = CONSULTAR_ESTUDIANTES + FILTRAR_DUPLICADOS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, estudiante.getMatricula());
            sentencia.setString(2, estudiante.getCorreo());
            sentencia.setString(3, estudiante.getTelefono());
            sentencia.setInt(4, estudiante.getIdEstudiante());
            return leerEstudiantes(sentencia);
        }
    }

    @Override
    public int registrarEstudiante(Estudiante estudiante, Usuario usuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                // El usuario y el estudiante se guardan juntos porque el ERS prohíbe
                // que un formulario interrumpido deje registros huérfanos.
                usuario.setIdUsuario(insertarUsuario(conexion, usuario));
                estudiante.setIdUsuario(usuario.getIdUsuario());
                int idEstudiante = insertarEstudiante(conexion, estudiante);
                conexion.commit();
                return idEstudiante;
            } catch (SQLException | RuntimeException excepcion) {
                try {
                    conexion.rollback();
                } catch (SQLException excepcionReversion) {
                    excepcion.addSuppressed(excepcionReversion);
                }
                throw excepcion;
            }
        }
    }

    @Override
    public Optional<Estudiante> obtenerEstudiantePorId(int idEstudiante) throws SQLException {
        String consulta = CONSULTAR_ESTUDIANTES + " WHERE id_estudiante = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idEstudiante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirEstudiante(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Estudiante> obtenerEstudiantes() throws SQLException {
        throw new UnsupportedOperationException(MENSAJE_SIN_IMPLEMENTAR);
    }

    @Override
    public List<Estudiante> buscarEstudiantesPorMatricula(String matricula) throws SQLException {
        String consulta = CONSULTAR_ESTUDIANTES + " WHERE LOCATE(?, matricula) > 0"
                + ORDENAR_ESTUDIANTES;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, matricula);
            return leerEstudiantes(sentencia);
        }
    }

    @Override
    public List<Estudiante> obtenerEstudiantesDisponiblesParaCurso(int idCurso)
            throws SQLException {
        throw new UnsupportedOperationException(MENSAJE_SIN_IMPLEMENTAR);
    }

    @Override
    public List<Estudiante> obtenerEstudiantesDisponiblesParaTutor(int idPersonal)
            throws SQLException {
        throw new UnsupportedOperationException(MENSAJE_SIN_IMPLEMENTAR);
    }

    @Override
    public List<Estudiante> obtenerEstudiantesDisponiblesParaAreaClinica() throws SQLException {
        String consulta = CONSULTAR_ESTUDIANTES + FILTRAR_SIN_AREA_CLINICA + ORDENAR_ESTUDIANTES;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            return leerEstudiantes(sentencia);
        }
    }

    @Override
    public int registrarEstudiante(Estudiante estudiante) throws SQLException {
        throw new UnsupportedOperationException(MENSAJE_SIN_IMPLEMENTAR);
    }

    @Override
    public boolean editarEstudiante(Estudiante estudiante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(EDITAR_ESTUDIANTE)) {
            sentencia.setString(1, estudiante.getNombre());
            sentencia.setString(2, estudiante.getApellidoPaterno());
            sentencia.setString(3, estudiante.getApellidoMaterno());
            sentencia.setString(4, estudiante.getCorreo());
            sentencia.setString(5, estudiante.getTelefono());
            sentencia.setString(6, estudiante.getGenero());
            sentencia.setInt(7, estudiante.getIdEstudiante());
            return sentencia.executeUpdate() == 1;
        }
    }

    @Override
    public boolean inactivarEstudiante(int idEstudiante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(INACTIVAR_ESTUDIANTE)) {
            sentencia.setInt(1, idEstudiante);
            return sentencia.executeUpdate() == 1;
        }
    }

    @Override
    public void asignarTutor(int idPersonal, List<Integer> idsEstudiantes) throws SQLException {
        throw new UnsupportedOperationException(MENSAJE_SIN_IMPLEMENTAR);
    }

    private int insertarUsuario(Connection conexion, Usuario usuario) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_USUARIO,
                Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, usuario.getNombreUsuario());
            sentencia.setString(2, usuario.getContrasenia());
            sentencia.setInt(3, usuario.getIdRol());
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar la cuenta del estudiante.");
            }
            return obtenerClaveGenerada(sentencia);
        }
    }

    private int insertarEstudiante(Connection conexion, Estudiante estudiante)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_ESTUDIANTE,
                Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, estudiante.getNombre());
            sentencia.setString(2, estudiante.getApellidoPaterno());
            sentencia.setString(3, estudiante.getApellidoMaterno());
            sentencia.setString(4, estudiante.getMatricula());
            sentencia.setString(5, estudiante.getCorreo());
            sentencia.setString(6, estudiante.getTelefono());
            sentencia.setString(7, estudiante.getGenero());
            sentencia.setInt(8, estudiante.getIdUsuario());
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el estudiante.");
            }
            return obtenerClaveGenerada(sentencia);
        }
    }

    private int obtenerClaveGenerada(PreparedStatement sentencia) throws SQLException {
        try (ResultSet claves = sentencia.getGeneratedKeys()) {
            if (!claves.next()) {
                throw new SQLException("No se obtuvo el identificador del registro guardado.");
            }
            return claves.getInt(1);
        }
    }

    private List<Estudiante> leerEstudiantes(PreparedStatement sentencia) throws SQLException {
        List<Estudiante> estudiantes = new ArrayList<>();
        try (ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                estudiantes.add(convertirEstudiante(resultado));
            }
        }
        return estudiantes;
    }

    private Estudiante convertirEstudiante(ResultSet resultado) throws SQLException {
        Estudiante.Estado estado;
        switch (resultado.getString("estado")) {
            case "activo":
                estado = Estudiante.Estado.ACTIVO;
                break;
            case "inactivo":
                estado = Estudiante.Estado.INACTIVO;
                break;
            default:
                throw new SQLException("El estudiante tiene un estado no reconocido.");
        }

        Integer idPersonal = resultado.getInt("id_personal");
        if (resultado.wasNull()) {
            idPersonal = null;
        }

        return new Estudiante(
                resultado.getInt("id_estudiante"),
                resultado.getString("nombre"),
                resultado.getString("apellido_paterno"),
                resultado.getString("apellido_materno"),
                resultado.getString("matricula"),
                resultado.getString("correo"),
                resultado.getString("telefono"),
                resultado.getString("genero"),
                estado,
                resultado.getInt("id_usuario"),
                idPersonal
        );
    }
}
