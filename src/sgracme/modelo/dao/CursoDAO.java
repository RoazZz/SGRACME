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
import sgracme.dominio.pojo.Curso;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla curso.
 *
 * @author Alejandro González Lara
 */
public class CursoDAO implements ICursoRepositorio {
    
    private static final String CONSULTAR_CURSOS = 
            "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, " +
            "fecha_inicio, capacitador, fecha_fin, estado " +
            "FROM curso";

    private static final String ORDENAR_CURSOS = " ORDER BY nombre, id_curso";

    private static final String REGISTRAR_CURSO =
            "INSERT INTO curso (nombre, descripcion, creditos, limite_estudiantes, " +
            "fecha_inicio, capacitador, fecha_fin, codigo)" +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String EDITAR_CURSO =
            "UPDATE curso " +
            "SET nombre = ?, descripcion = ?, creditos = ?, limite_estudiantes = ?, " +
            "fecha_inicio = ?, capacitador = ?, fecha_fin = ?" +
            "WHERE id_curso = ?";
    
    private static final String CONCLUIR_CURSO =
            "UPDATE curso " +
            "SET estado = 'inactivo' " +
            "WHERE id_curso = ? AND estado = 'activo' AND fecha_fin < ? ";

    @Override
    public List<Curso> obtenerCursos() throws SQLException {
         String consulta = CONSULTAR_CURSOS + ORDENAR_CURSOS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            return leerCursos(sentencia);
        }
    }

    @Override
    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException {
        String consulta = CONSULTAR_CURSOS + " WHERE LOCATE(?, nombre) > 0" + ORDENAR_CURSOS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, nombre);
            return leerCursos(sentencia);
        }
    }

    @Override
    public Optional<Curso> obtenerCursoPorId(int idCurso) throws SQLException {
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
        }
    }

    @Override
    public int registrarCurso(Curso curso) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_CURSO,
                        Statement.RETURN_GENERATED_KEYS)) {
            asignarDatosEditables(sentencia, curso);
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
            asignarDatosEditables(sentencia, curso);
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
        Curso.Estado estado;
        switch (resultado.getString("estado")) {
            case "activo":
                estado = Curso.Estado.ACTIVO;
                break;
            case "inactivo":
                estado = Curso.Estado.INACTIVO;
                break;
            default:
                throw new SQLException("El curso tiene un estado no reconocido.");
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
