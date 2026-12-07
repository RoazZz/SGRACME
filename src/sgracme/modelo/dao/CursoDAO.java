package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla curso.
 *
 * @author Alejandro González Lara
 */
public class CursoDAO implements ICursoRepositorio {
    
    private static final String CONSULTAR_ULTIMO_CODIGO =
            "SELECT codigo FROM curso WHERE CHAR_LENGTH(codigo) = 5 "
            + "AND UPPER(codigo) REGEXP '^CU[0-9]{3}$' "
            + "ORDER BY CAST(RIGHT(codigo, 3) AS UNSIGNED) DESC LIMIT 1";

    private static final String CONSULTAR_CURSOS = 
            "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, " +
            "fecha_inicio, capacitador, fecha_fin, estado " +
            "FROM curso";
    
    private static final String CONSULTAR_CURSOS_ACTIVOS =
            "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, "
            + "fecha_inicio, capacitador, fecha_fin, estado "
            + "FROM curso "
            + "WHERE estado = ? "
            + "ORDER BY nombre, id_curso";

    private static final String BUSCAR_CURSOS_ACTIVOS_POR_NOMBRE =
            "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, "
            + "fecha_inicio, capacitador, fecha_fin, estado "
            + "FROM curso "
            + "WHERE estado = ? AND LOCATE(?, nombre) > 0 "
            + "ORDER BY nombre, id_curso";

    private static final String ORDENAR_CURSOS = " ORDER BY nombre, id_curso";

    private static final String REGISTRAR_CURSO =
            "INSERT INTO curso (nombre, descripcion, creditos, limite_estudiantes, " +
            "fecha_inicio, capacitador, fecha_fin, codigo, estado) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String EDITAR_CURSO =
            "UPDATE curso " +
            "SET nombre = ?, descripcion = ?, creditos = ?, limite_estudiantes = ?, " +
            "fecha_inicio = ?, capacitador = ?, fecha_fin = ? " +
            "WHERE id_curso = ?";

    private static final String BLOQUEAR_CURSO_ACTIVO =
            CONSULTAR_CURSOS + " WHERE id_curso = ? AND estado = ? FOR UPDATE";
    
    private static final String CONCLUIR_CURSO =
            "UPDATE curso " +
            "SET estado = 'inactivo' " +
            "WHERE id_curso = ? AND estado = 'activo' AND fecha_fin < ? ";

    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final HorarioCursoDAO horarioCursoDAO = new HorarioCursoDAO();

    @Override
    public List<Curso> obtenerCursos() throws RuntimeException {
         String consulta = CONSULTAR_CURSOS + ORDENAR_CURSOS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            return leerCursos(sentencia);
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar los cursos.", excepcionSQL);
        }
    }
    
    @Override
    public List<Curso> obtenerCursosActivos() throws RuntimeException {

        List<Curso> cursos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentencia
                = conexion.prepareStatement(CONSULTAR_CURSOS_ACTIVOS)) {

            sentencia.setString(1, Estado.ACTIVO.getValorBaseDatos());

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Curso curso = new Curso();

                    curso.setIdCurso(resultado.getInt("id_curso"));
                    curso.setCodigo(resultado.getString("codigo"));
                    curso.setNombre(resultado.getString("nombre"));
                    curso.setDescripcion(resultado.getString("descripcion"));
                    curso.setCreditos(resultado.getInt("creditos"));
                    curso.setLimiteEstudiantes(resultado.getInt("limite_estudiantes"));
                    curso.setFechaInicio(resultado.getDate("fecha_inicio").toLocalDate());
                    curso.setCapacitador(resultado.getString("capacitador"));
                    curso.setFechaFin(resultado.getDate("fecha_fin").toLocalDate());
                    curso.setEstado(Estado.obtenerPorValorBaseDatos(resultado.getString("estado")));
                    cursos.add(curso);
                }
            }
            return cursos;
            
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar los cursos activos.", excepcionSQL);
        }
    }

    @Override
    public List<Curso> buscarCursosActivosPorNombre(String nombre) throws RuntimeException {

        List<Curso> cursos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentencia
                = conexion.prepareStatement(BUSCAR_CURSOS_ACTIVOS_POR_NOMBRE)) {

            sentencia.setString(1, Estado.ACTIVO.getValorBaseDatos());
            sentencia.setString(2, nombre);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Curso curso = new Curso();

                    curso.setIdCurso(resultado.getInt("id_curso"));
                    curso.setCodigo(resultado.getString("codigo"));
                    curso.setNombre(resultado.getString("nombre"));
                    curso.setDescripcion(resultado.getString("descripcion"));
                    curso.setCreditos(resultado.getInt("creditos"));
                    curso.setLimiteEstudiantes(resultado.getInt("limite_estudiantes"));
                    curso.setFechaInicio(resultado.getDate("fecha_inicio").toLocalDate());
                    curso.setCapacitador(resultado.getString("capacitador"));
                    curso.setFechaFin(resultado.getDate("fecha_fin").toLocalDate());
                    curso.setEstado(Estado.obtenerPorValorBaseDatos(resultado.getString("estado")));
                    cursos.add(curso);
                }
            }

            return cursos;

        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al buscar cursos activos.", excepcionSQL);
        }
    }

    @Override
    public Optional<Curso> obtenerCursoPorId(int idCurso) throws RuntimeException {
        String consulta = CONSULTAR_CURSOS + " WHERE id_curso = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirCurso(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar el curso.", excepcionSQL);
        }
    }

    @Override
    public int registrarCursoConHorarios(Curso curso, List<HorarioCurso> horarios)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idCurso = registrarCurso(conexion, curso);
                for (HorarioCurso horario : horarios) {
                    horarioCursoDAO.registrarHorario(conexion, idCurso, horario);
                }
                conexion.commit();
                return idCurso;
            } catch (SQLException | RuntimeException excepcion) {
                revertirTransaccion(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al registrar el curso y sus horarios.", excepcionSQL);
        }
    }

    private int registrarCurso(Connection conexion, Curso curso) throws SQLException {
        String codigo = generarCodigo(conexion);
        try (PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_CURSO,
                Statement.RETURN_GENERATED_KEYS)) {
            asignarDatosEditables(sentencia, curso);
            sentencia.setString(8, codigo);
            sentencia.setString(9, Estado.ACTIVO.getValorBaseDatos());
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el curso.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("No se obtuvo el identificador del curso registrado.");
                }
                return claves.getInt(1);
            }
        }
    }

    private String generarCodigo(Connection conexion) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(CONSULTAR_ULTIMO_CODIGO);
                ResultSet resultado = consulta.executeQuery()) {
            if (resultado.getMetaData().getColumnDisplaySize(1) < 5) {
                throw new SQLException("La columna curso.codigo debe admitir cinco caracteres.");
            }
            int ultimo = resultado.next() ? Integer.parseInt(resultado.getString("codigo").substring(2)) : 0;
            if (ultimo == 999) {
                throw new IllegalStateException("Se agotaron los códigos de curso al llegar a CU999.");
            }
            return String.format(Locale.ROOT, "CU%03d", ultimo + 1);
        }
    }

    @Override
    public boolean editarCursoConHorarios(Curso curso, Map<DiaSemana, HorarioCurso> horariosPorDia,
            ValidadorEdicion validador) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                Optional<Curso> anterior = bloquearCursoActivo(conexion, curso.getIdCurso());
                if (!anterior.isPresent()) {
                    conexion.rollback();
                    return false;
                }

                List<HorarioCurso> guardados =
                        horarioCursoDAO.obtenerHorariosPorCurso(conexion, curso.getIdCurso());
                int inscritos = inscripcionDAO.contarInscripcionesCursandoPorCurso(
                        conexion, curso.getIdCurso());
                validador.validar(anterior.get(), guardados, inscritos);
                editarCurso(conexion, curso);
                horarioCursoDAO.sincronizarHorarios(conexion, curso.getIdCurso(), guardados,
                        horariosPorDia);
                conexion.commit();
                return true;
            } catch (SQLException | RuntimeException excepcion) {
                revertirTransaccion(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al editar el curso y sus horarios.", excepcionSQL);
        }
    }

    private boolean editarCurso(Connection conexion, Curso curso) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(EDITAR_CURSO)) {
            asignarDatosEditables(sentencia, curso);
            sentencia.setInt(8, curso.getIdCurso());
            return sentencia.executeUpdate() == 1;
        }
    }

    @Override
    public boolean concluirCurso(int idCurso, LocalDate fechaActual) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(CONCLUIR_CURSO)) {
                sentencia.setInt(1, idCurso);
                sentencia.setObject(2, fechaActual, Types.DATE);
                if (sentencia.executeUpdate() != 1) {
                    conexion.rollback();
                    return false;
                }
                inscripcionDAO.concluirInscripciones(conexion, idCurso);
                conexion.commit();
                return true;
            } catch (SQLException | RuntimeException excepcion) {
                revertirTransaccion(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al concluir el curso.", excepcionSQL);
        }
    }

    private Optional<Curso> bloquearCursoActivo(Connection conexion, int idCurso) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(BLOQUEAR_CURSO_ACTIVO)) {
            sentencia.setInt(1, idCurso);
            sentencia.setString(2, Estado.ACTIVO.getValorBaseDatos());
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(convertirCurso(resultado)) : Optional.empty();
            }
        }
    }

    private void revertirTransaccion(Connection conexion, Exception excepcion) {
        try {
            conexion.rollback();
        } catch (SQLException excepcionReversion) {
            excepcion.addSuppressed(excepcionReversion);
        }
    }
    
    private List<Curso> leerCursos(PreparedStatement sentencia) throws SQLException {
        List<Curso> cursos = new ArrayList<>();
        try (ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                cursos.add(convertirCurso(resultado));
            }
        }
        return cursos;
    }
    
    private Curso convertirCurso(ResultSet resultado) throws SQLException {
        Estado estado;
            try {
                estado = Estado.obtenerPorValorBaseDatos(resultado.getString("estado"));
            } catch (IllegalArgumentException excepcion) {
                throw new SQLException("El curso tiene un estado no reconocido.", excepcion);
            }

        return new Curso(
                resultado.getInt("id_curso"),
                resultado.getString("codigo"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"),
                resultado.getInt("creditos"),
                resultado.getInt("limite_estudiantes"),
                resultado.getObject("fecha_inicio", LocalDate.class),
                resultado.getString("capacitador"),
                resultado.getObject("fecha_fin", LocalDate.class),
                estado
        );
    }

    private void asignarDatosEditables(PreparedStatement sentencia, Curso curso)
            throws SQLException {
        sentencia.setString(1, curso.getNombre());
        sentencia.setString(2, curso.getDescripcion());
        sentencia.setInt(3, curso.getCreditos());
        sentencia.setInt(4, curso.getLimiteEstudiantes());
        sentencia.setObject(5, curso.getFechaInicio(), Types.DATE);
        sentencia.setString(6, curso.getCapacitador());
        sentencia.setObject(7, curso.getFechaFin(), Types.DATE);
    }
}
