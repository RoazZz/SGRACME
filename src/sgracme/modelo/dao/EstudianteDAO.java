package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.dto.EstudianteDTO;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla estudiante.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Ignacio Calixto León
 */
public class EstudianteDAO implements IEstudianteRepositorio {

    private static final Logger REGISTRADOR = Logger.getLogger(EstudianteDAO.class.getName());

    private static final String CONSULTAR_ESTUDIANTE_POR_ID =
            "SELECT id_estudiante, nombre, apellido_paterno, apellido_materno, matricula, "
            + "correo, telefono, genero, estado, id_usuario, id_personal "
            + "FROM estudiante "
            + "WHERE id_estudiante = ?";

    private static final String BUSCAR_ESTUDIANTES_POR_MATRICULA =
            "SELECT id_estudiante, nombre, apellido_paterno, apellido_materno, matricula, "
            + "correo, telefono, genero, estado, id_usuario, id_personal "
            + "FROM estudiante "
            + "WHERE LOCATE(?, matricula) > 0 "
            + "ORDER BY matricula, id_estudiante";

    private static final String CONSULTAR_ESTUDIANTES_DUPLICADOS =
            "SELECT id_estudiante, nombre, apellido_paterno, apellido_materno, matricula, "
            + "correo, telefono, genero, estado, id_usuario, id_personal "
            + "FROM estudiante "
            + "WHERE (matricula = ? OR correo = ? OR telefono = ?) AND id_estudiante <> ?";

    private static final String CONSULTAR_ESTUDIANTES_SIN_AREA_CLINICA =
            "SELECT id_estudiante, nombre, apellido_paterno, apellido_materno, matricula, "
            + "correo, telefono, genero, estado, id_usuario, id_personal "
            + "FROM estudiante "
            + "WHERE estado = 'activo' AND NOT EXISTS ("
            + "SELECT 1 FROM residencia "
            + "WHERE residencia.id_estudiante = estudiante.id_estudiante) "
            + "ORDER BY matricula, id_estudiante";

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
    
    private static final String CONSULTAR_ESTUDIANTES
            = "SELECT e.matricula, e.nombre, e.apellido_paterno, "
            + "e.apellido_materno, e.correo, ac.nombre AS area_clinica, "
            + "p.nombre AS nombre_tutor, "
            + "p.apellido_paterno AS apellido_paterno_tutor, "
            + "p.apellido_materno AS apellido_materno_tutor "
            + "FROM estudiante e "
            + "LEFT JOIN personal p ON e.id_personal = p.id_personal "
            + "LEFT JOIN residencia r ON e.id_estudiante = r.id_estudiante "
            + "LEFT JOIN area_clinica ac ON r.id_area_clinica = ac.id_area_clinica "
            + "AND ac.estado = 'activo' "
            + "WHERE e.estado = 'activo'";
    
    private static final String CONSULTAR_AREAS_CLINICAS_DISPONIBLES_PARA_FILTRO
            = "SELECT ac.id_area_clinica, ac.nombre "
            + "FROM area_clinica ac "
            + "WHERE ac.estado = 'activo' "
            + "AND EXISTS ("
            + "SELECT 1 "
            + "FROM residencia r "
            + "INNER JOIN estudiante e ON e.id_estudiante = r.id_estudiante "
            + "WHERE r.id_area_clinica = ac.id_area_clinica "
            + "AND e.estado = 'activo'"
            + ")";

    private static final String CONSULTAR_ESTUDIANTES_POR_AREA_CLINICA
            = "SELECT e.matricula, e.nombre, e.apellido_paterno, "
            + "e.apellido_materno, e.correo, ac.nombre AS area_clinica, "
            + "p.nombre AS nombre_tutor, "
            + "p.apellido_paterno AS apellido_paterno_tutor, "
            + "p.apellido_materno AS apellido_materno_tutor "
            + "FROM estudiante e "
            + "LEFT JOIN personal p ON e.id_personal = p.id_personal "
            + "INNER JOIN residencia r ON e.id_estudiante = r.id_estudiante "
            + "INNER JOIN area_clinica ac ON r.id_area_clinica = ac.id_area_clinica "
            + "WHERE e.estado = 'activo' "
            + "AND ac.estado = 'activo' "
            + "AND ac.id_area_clinica = ?";
    
    private static final String CONSULTAR_ESTUDIANTES_DISPONIBLES_PARA_TUTOR =
            "SELECT id_estudiante, nombre, apellido_paterno, apellido_materno, matricula, "
            + "correo, telefono, genero, estado, id_usuario, id_personal "
            + "FROM estudiante "
            + "WHERE estado = ? AND (id_personal IS NULL OR id_personal <> ?) "
            + "ORDER BY matricula, id_estudiante";

    private static final String ASIGNAR_TUTOR =
            "UPDATE estudiante e "
            + "JOIN personal p ON p.id_personal = ? "
            + "JOIN usuario u ON u.id_usuario = p.id_usuario "
            + "JOIN rol r ON r.id_rol = u.id_rol "
            + "SET e.id_personal = p.id_personal "
            + "WHERE e.id_estudiante = ? AND e.estado = ? "
            + "AND p.estado = ? AND r.nombre_rol = ? "
            + "AND e.id_personal <=> ? "
            + "AND (e.id_personal IS NULL OR e.id_personal <> p.id_personal)";
    
    private static final String CONSULTAR_ESTUDIANTES_DISPONIBLES_PARA_CURSO =
            "SELECT e.id_estudiante, e.nombre, e.apellido_paterno, e.apellido_materno, "
            + "e.matricula, e.correo, e.telefono, e.genero, e.estado, e.id_usuario, e.id_personal "
            + "FROM estudiante e "
            + "WHERE e.estado = ? AND NOT EXISTS ("
            + "SELECT 1 FROM inscripcion i "
            + "WHERE i.id_estudiante = e.id_estudiante AND i.id_curso = ?)";

    private static final String FILTRAR_ESTUDIANTES_DISPONIBLES_PARA_CURSO =
            " AND (LOCATE(LOWER(?), LOWER(e.matricula)) > 0 "
            + "OR LOCATE(LOWER(?), LOWER(CONCAT_WS(' ', e.nombre, "
            + "e.apellido_paterno, e.apellido_materno))) > 0)";

    private static final String ORDENAR_ESTUDIANTES_DISPONIBLES_PARA_CURSO =
            " ORDER BY e.matricula, e.id_estudiante";

    @Override
    public Optional<Estudiante> obtenerEstudiantePorId(int idEstudiante)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_ESTUDIANTE_POR_ID)) {
            sentencia.setInt(1, idEstudiante);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }

                Integer idPersonal = resultado.getInt("id_personal");
                if (resultado.wasNull()) {
                    idPersonal = null;
                }

                return Optional.of(new Estudiante(
                        resultado.getInt("id_estudiante"),
                        resultado.getString("nombre"),
                        resultado.getString("apellido_paterno"),
                        resultado.getString("apellido_materno"),
                        resultado.getString("matricula"),
                        resultado.getString("correo"),
                        resultado.getString("telefono"),
                        resultado.getString("genero"),
                        Estado.obtenerPorValorBaseDatos(resultado.getString("estado")),
                        resultado.getInt("id_usuario"),
                        idPersonal
                ));
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar el estudiante por ID",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public List<Estudiante> buscarEstudiantesPorMatricula(String matricula)
            throws RuntimeException {
        List<Estudiante> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(BUSCAR_ESTUDIANTES_POR_MATRICULA)) {
            sentencia.setString(1, matricula);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Integer idPersonal = resultado.getInt("id_personal");
                    if (resultado.wasNull()) {
                        idPersonal = null;
                    }

                    estudiantes.add(new Estudiante(
                            resultado.getInt("id_estudiante"),
                            resultado.getString("nombre"),
                            resultado.getString("apellido_paterno"),
                            resultado.getString("apellido_materno"),
                            resultado.getString("matricula"),
                            resultado.getString("correo"),
                            resultado.getString("telefono"),
                            resultado.getString("genero"),
                            Estado.obtenerPorValorBaseDatos(resultado.getString("estado")),
                            resultado.getInt("id_usuario"),
                            idPersonal
                    ));
                }
            }
            return estudiantes;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al buscar estudiantes por matrícula",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public List<Estudiante> obtenerEstudiantesDuplicados(Estudiante estudiante)
            throws RuntimeException {
        List<Estudiante> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_ESTUDIANTES_DUPLICADOS)) {
            sentencia.setString(1, estudiante.getMatricula());
            sentencia.setString(2, estudiante.getCorreo());
            sentencia.setString(3, estudiante.getTelefono());
            sentencia.setInt(4, estudiante.getIdEstudiante());

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Integer idPersonal = resultado.getInt("id_personal");
                    if (resultado.wasNull()) {
                        idPersonal = null;
                    }

                    estudiantes.add(new Estudiante(
                            resultado.getInt("id_estudiante"),
                            resultado.getString("nombre"),
                            resultado.getString("apellido_paterno"),
                            resultado.getString("apellido_materno"),
                            resultado.getString("matricula"),
                            resultado.getString("correo"),
                            resultado.getString("telefono"),
                            resultado.getString("genero"),
                            Estado.obtenerPorValorBaseDatos(resultado.getString("estado")),
                            resultado.getInt("id_usuario"),
                            idPersonal
                    ));
                }
            }
            return estudiantes;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar los estudiantes duplicados",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public List<Estudiante> obtenerEstudiantesDisponiblesParaAreaClinica()
            throws RuntimeException {
        List<Estudiante> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_ESTUDIANTES_SIN_AREA_CLINICA);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Integer idPersonal = resultado.getInt("id_personal");
                if (resultado.wasNull()) {
                    idPersonal = null;
                }

                estudiantes.add(new Estudiante(
                        resultado.getInt("id_estudiante"),
                        resultado.getString("nombre"),
                        resultado.getString("apellido_paterno"),
                        resultado.getString("apellido_materno"),
                        resultado.getString("matricula"),
                        resultado.getString("correo"),
                        resultado.getString("telefono"),
                        resultado.getString("genero"),
                        Estado.obtenerPorValorBaseDatos(resultado.getString("estado")),
                        resultado.getInt("id_usuario"),
                        idPersonal
                ));
            }
            return estudiantes;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al consultar los estudiantes sin área clínica", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public int registrarEstudiante(Estudiante estudiante, Usuario usuario)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement sentenciaUsuario = conexion.prepareStatement(
                        REGISTRAR_USUARIO, Statement.RETURN_GENERATED_KEYS)) {
                    sentenciaUsuario.setString(1, usuario.getNombreUsuario());
                    sentenciaUsuario.setString(2, usuario.getContrasenia());
                    sentenciaUsuario.setInt(3, usuario.getIdRol());

                    int filasAfectadas = sentenciaUsuario.executeUpdate();
                    if (filasAfectadas != 1) {
                        throw new SQLException("No se pudo registrar la cuenta del estudiante.");
                    }

                    try (ResultSet idUsuarioGenerado = sentenciaUsuario.getGeneratedKeys()) {
                        if (!idUsuarioGenerado.next()) {
                            throw new SQLException("No se pudo recuperar el ID del usuario.");
                        }
                        usuario.setIdUsuario(idUsuarioGenerado.getInt(1));
                    }
                }

                estudiante.setIdUsuario(usuario.getIdUsuario());

                int idEstudiante;
                try (PreparedStatement sentenciaEstudiante = conexion.prepareStatement(
                        REGISTRAR_ESTUDIANTE, Statement.RETURN_GENERATED_KEYS)) {
                    sentenciaEstudiante.setString(1, estudiante.getNombre());
                    sentenciaEstudiante.setString(2, estudiante.getApellidoPaterno());
                    sentenciaEstudiante.setString(3, estudiante.getApellidoMaterno());
                    sentenciaEstudiante.setString(4, estudiante.getMatricula());
                    sentenciaEstudiante.setString(5, estudiante.getCorreo());
                    sentenciaEstudiante.setString(6, estudiante.getTelefono());
                    sentenciaEstudiante.setString(7, estudiante.getGenero());
                    sentenciaEstudiante.setInt(8, estudiante.getIdUsuario());

                    int filasAfectadas = sentenciaEstudiante.executeUpdate();
                    if (filasAfectadas != 1) {
                        throw new SQLException("No se pudo registrar el estudiante.");
                    }

                    try (ResultSet idEstudianteGenerado =
                            sentenciaEstudiante.getGeneratedKeys()) {
                        if (!idEstudianteGenerado.next()) {
                            throw new SQLException("No se pudo recuperar el ID del estudiante.");
                        }
                        idEstudiante = idEstudianteGenerado.getInt(1);
                    }
                }

                conexion.commit();
                return idEstudiante;

            } catch (SQLException excepcionSQL) {
                try {
                    conexion.rollback();
                } catch (SQLException excepcionReversion) {
                    excepcionSQL.addSuppressed(excepcionReversion);
                }
                throw excepcionSQL;
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al registrar al estudiante y su usuario",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public boolean editarEstudiante(Estudiante estudiante) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(EDITAR_ESTUDIANTE)) {
            sentencia.setString(1, estudiante.getNombre());
            sentencia.setString(2, estudiante.getApellidoPaterno());
            sentencia.setString(3, estudiante.getApellidoMaterno());
            sentencia.setString(4, estudiante.getCorreo());
            sentencia.setString(5, estudiante.getTelefono());
            sentencia.setString(6, estudiante.getGenero());
            sentencia.setInt(7, estudiante.getIdEstudiante());

            int filasAfectadas = sentencia.executeUpdate();
            return filasAfectadas == 1;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al editar al estudiante", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public boolean inactivarEstudiante(int idEstudiante) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(INACTIVAR_ESTUDIANTE)) {
            sentencia.setInt(1, idEstudiante);

            int filasAfectadas = sentencia.executeUpdate();
            return filasAfectadas == 1;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al inactivar al estudiante", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }
    
    
    @Override
    public List<EstudianteDTO> consultarEstudiantes() throws RuntimeException {
        List<EstudianteDTO> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentenciaConsultarEstudiantes =
                conexion.prepareStatement(CONSULTAR_ESTUDIANTES);
                ResultSet resultado = sentenciaConsultarEstudiantes.executeQuery()) {

            while (resultado.next()) {
                EstudianteDTO estudianteDTO = new EstudianteDTO(
                        resultado.getString("matricula"),
                        resultado.getString("nombre"),
                        resultado.getString("apellido_paterno"),
                        resultado.getString("apellido_materno"),
                        resultado.getString("correo"),
                        resultado.getString("area_clinica"),
                        resultado.getString("nombre_tutor"),
                        resultado.getString("apellido_paterno_tutor"),
                        resultado.getString("apellido_materno_tutor")
                );
                estudiantes.add(estudianteDTO);
            }

            return estudiantes;

        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar los estudiantes",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento",
                    excepcionSQL);
        }
    }
    
    @Override
    public List<AreaClinica> obtenerAreasClinicasDisponiblesParaFiltro()
            throws RuntimeException {
        List<AreaClinica> areasClinicas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentenciaConsultarAreas =
                conexion.prepareStatement(
                        CONSULTAR_AREAS_CLINICAS_DISPONIBLES_PARA_FILTRO);
                ResultSet resultado = sentenciaConsultarAreas.executeQuery()) {

            while (resultado.next()) {
                AreaClinica areaClinica = new AreaClinica();
                areaClinica.setIdAreaClinica(resultado.getInt("id_area_clinica"));
                areaClinica.setNombre(resultado.getString("nombre"));

                areasClinicas.add(areaClinica);
            }

            return areasClinicas;

        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al consultar las áreas clínicas disponibles para el filtro",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento",
                    excepcionSQL);
        }
    }
    
    @Override
    public List<EstudianteDTO> consultarEstudiantesPorAreaClinica(int idAreaClinica)
            throws RuntimeException {
        List<EstudianteDTO> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentenciaConsultarEstudiantes
                = conexion.prepareStatement(CONSULTAR_ESTUDIANTES_POR_AREA_CLINICA)) {

            sentenciaConsultarEstudiantes.setInt(1, idAreaClinica);

            try (ResultSet resultado = sentenciaConsultarEstudiantes.executeQuery()) {
                while (resultado.next()) {
                    EstudianteDTO estudianteDTO = new EstudianteDTO(
                            resultado.getString("matricula"),
                            resultado.getString("nombre"),
                            resultado.getString("apellido_paterno"),
                            resultado.getString("apellido_materno"),
                            resultado.getString("correo"),
                            resultado.getString("area_clinica"),
                            resultado.getString("nombre_tutor"),
                            resultado.getString("apellido_paterno_tutor"),
                            resultado.getString("apellido_materno_tutor")
                    );

                    estudiantes.add(estudianteDTO);
                }
            }

            return estudiantes;

        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al consultar los estudiantes por área clínica",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento",
                    excepcionSQL);
        }
    }


    @Override
    public List<Estudiante> obtenerEstudiantesDisponiblesParaTutor(int idPersonal)
            throws RuntimeException {
        List<Estudiante> estudiantes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(
                        CONSULTAR_ESTUDIANTES_DISPONIBLES_PARA_TUTOR)) {
            sentencia.setString(1, Estado.ACTIVO.getValorBaseDatos());
            sentencia.setInt(2, idPersonal);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    estudiantes.add(convertirEstudiante(resultado));
                }
            }
            return estudiantes;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al consultar estudiantes disponibles para el tutor", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public void asignarTutor(int idPersonal, Map<Integer, Integer> tutoresAnteriores)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement sentencia = conexion.prepareStatement(ASIGNAR_TUTOR)) {
                    sentencia.setInt(1, idPersonal);
                    sentencia.setString(3, Estado.ACTIVO.getValorBaseDatos());
                    sentencia.setString(4, Estado.ACTIVO.getValorBaseDatos());
                    sentencia.setString(5, Rol.NOMBRE_TUTOR);

                    for (Map.Entry<Integer, Integer> estudiante : tutoresAnteriores.entrySet()) {
                        int idEstudiante = estudiante.getKey();
                        sentencia.setInt(2, idEstudiante);
                        sentencia.setObject(6, estudiante.getValue(), Types.INTEGER);
                        int filasAfectadas = sentencia.executeUpdate();
                        if (filasAfectadas != 1) {
                            throw new IllegalStateException(
                                    "El tutor o el estudiante con ID " + idEstudiante
                                    + " ya no está disponible para la asignación.");
                        }
                    }
                }

                conexion.commit();
            } catch (SQLException | RuntimeException excepcion) {
                try {
                    conexion.rollback();
                } catch (SQLException excepcionReversion) {
                    excepcion.addSuppressed(excepcionReversion);
                }
                throw excepcion;
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al asignar estudiantes a un tutor", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public List<Estudiante> obtenerEstudiantesDisponiblesParaCurso(int idCurso)
            throws RuntimeException {
        return consultarEstudiantesDisponiblesParaCurso(idCurso, "");
    }

    @Override
    public List<Estudiante> buscarEstudiantesDisponiblesParaCurso(int idCurso, String criterio)
            throws RuntimeException {
        return consultarEstudiantesDisponiblesParaCurso(idCurso, criterio);
    }

    private List<Estudiante> consultarEstudiantesDisponiblesParaCurso(int idCurso,
            String criterio) {
        boolean aplicarFiltro = criterio != null && !criterio.isEmpty();
        String consulta = CONSULTAR_ESTUDIANTES_DISPONIBLES_PARA_CURSO
                + (aplicarFiltro ? FILTRAR_ESTUDIANTES_DISPONIBLES_PARA_CURSO : "")
                + ORDENAR_ESTUDIANTES_DISPONIBLES_PARA_CURSO;
        List<Estudiante> estudiantes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, Estado.ACTIVO.getValorBaseDatos());
            sentencia.setInt(2, idCurso);
            if (aplicarFiltro) {
                sentencia.setString(3, criterio);
                sentencia.setString(4, criterio);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    estudiantes.add(convertirEstudiante(resultado));
                }
            }
            return estudiantes;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al consultar estudiantes disponibles para el curso", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    private Estudiante convertirEstudiante(ResultSet resultado) throws SQLException {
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
                Estado.obtenerPorValorBaseDatos(resultado.getString("estado")),
                resultado.getInt("id_usuario"),
                idPersonal
        );
    }
}
