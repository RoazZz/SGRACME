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
import java.util.Optional;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Curso;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla curso.
 *
 * @author Alejandro González Lara
 */
public class CursoDAO implements ICursoRepositorio {
    
    private static final String CONSULTAR_CURSOS_ACTIVOS
            = "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, "
            + "fecha_inicio, capacitador, fecha_fin, estado "
            + "FROM curso "
            + "WHERE estado = 'activo' "
            + "ORDER BY nombre, id_curso";

    private static final String BUSCAR_CURSOS_ACTIVOS
            = "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, "
            + "fecha_inicio, capacitador, fecha_fin, estado "
            + "FROM curso "
            + "WHERE estado = 'activo' AND LOCATE(?, nombre) > 0 "
            + "ORDER BY nombre, id_curso";

    private static final String CONSULTAR_CURSO_POR_ID
            = "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, "
            + "fecha_inicio, capacitador, fecha_fin, estado "
            + "FROM curso "
            + "WHERE id_curso = ?";

    private static final String REGISTRAR_CURSO =
            "INSERT INTO curso (nombre, descripcion, creditos, limite_estudiantes, " +
            "fecha_inicio, capacitador, fecha_fin, codigo) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String EDITAR_CURSO =
            "UPDATE curso " +
            "SET nombre = ?, descripcion = ?, creditos = ?, limite_estudiantes = ?, " +
            "fecha_inicio = ?, capacitador = ?, fecha_fin = ? " +
            "WHERE id_curso = ?";
    
    private static final String CONCLUIR_CURSO =
            "UPDATE curso " +
            "SET estado = 'inactivo' " +
            "WHERE id_curso = ? AND estado = 'activo' AND fecha_fin < ? ";

    @Override
    public List<Curso> consultarCursos() throws SQLException {
        List<Curso> cursos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTAR_CURSOS_ACTIVOS);
                ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Estado estado;

                try {
                    estado = Estado.obtenerPorValorBaseDatos(
                            resultado.getString("estado"));
                } catch (IllegalArgumentException excepcion) {
                    throw new SQLException(
                            "El curso tiene un estado no reconocido.", excepcion);
                }

                Curso curso = new Curso(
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

                cursos.add(curso);
            }
        }

        return cursos;
    }

    @Override
    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException {
        List<Curso> cursos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentenciaConsultarCursosPorNombre
                = conexion.prepareStatement(BUSCAR_CURSOS_ACTIVOS)) {

            sentenciaConsultarCursosPorNombre.setString(1, nombre);

            try (ResultSet resultado = sentenciaConsultarCursosPorNombre.executeQuery()) {
                while (resultado.next()) {
                    Estado estado;

                    try {
                        estado = Estado.obtenerPorValorBaseDatos(
                                resultado.getString("estado"));
                    } catch (IllegalArgumentException excepcion) {
                        throw new SQLException(
                                "El curso tiene un estado no reconocido.", excepcion);
                    }

                    Curso curso = new Curso(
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

                    cursos.add(curso);
                }
            }
        }

        return cursos;
    }

    @Override
    public Optional<Curso> obtenerCursoPorId(int idCurso) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentencia
                = conexion.prepareStatement(CONSULTAR_CURSO_POR_ID)) {

            sentencia.setInt(1, idCurso);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Estado estado;

                    try {
                        estado = Estado.obtenerPorValorBaseDatos(
                                resultado.getString("estado"));
                    } catch (IllegalArgumentException excepcion) {
                        throw new SQLException(
                                "El curso tiene un estado no reconocido.", excepcion);
                    }

                    Curso curso = new Curso(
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

                    return Optional.of(curso);
                }

                return Optional.empty();
            }
        }
    }

    @Override
    public int registrarCurso(Curso curso) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_CURSO,
                Statement.RETURN_GENERATED_KEYS)) {
            
            sentencia.setString(1, curso.getNombre());
            sentencia.setString(2, curso.getDescripcion());
            sentencia.setInt(3, curso.getCreditos());
            sentencia.setInt(4, curso.getLimiteEstudiantes());
            sentencia.setObject(5, curso.getFechaInicio(), Types.DATE);
            sentencia.setString(6, curso.getCapacitador());
            sentencia.setObject(7, curso.getFechaFin(), Types.DATE);
            sentencia.setString(8, curso.getCodigo());
            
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

    @Override
    public boolean editarCurso(Curso curso) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(EDITAR_CURSO)) {
            
            sentencia.setString(1, curso.getNombre());
            sentencia.setString(2, curso.getDescripcion());
            sentencia.setInt(3, curso.getCreditos());
            sentencia.setInt(4, curso.getLimiteEstudiantes());
            sentencia.setObject(5, curso.getFechaInicio(), Types.DATE);
            sentencia.setString(6, curso.getCapacitador());
            sentencia.setObject(7, curso.getFechaFin(), Types.DATE);
            sentencia.setInt(8, curso.getIdCurso());
            
            return sentencia.executeUpdate() == 1;
        }
    }

    @Override
    public boolean concluirCurso(int idCurso, LocalDate fechaActual) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONCLUIR_CURSO)) {
            sentencia.setInt(1, idCurso);
            sentencia.setObject(2, fechaActual, Types.DATE);
            return sentencia.executeUpdate() == 1;
        }
    }
}
