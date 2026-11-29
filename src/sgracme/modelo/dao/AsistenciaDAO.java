package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sgracme.dominio.contrato.IAsistenciaRepositorio;
import sgracme.dominio.pojo.Asistencia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla asistencia.
 *
 * @author Ignacio Calixto León
 */
public class AsistenciaDAO implements IAsistenciaRepositorio {

    private static final String CONSULTAR_ASISTENCIAS =
            "SELECT id_asistencia, fecha, hora, tipo, id_estudiante "
            + "FROM asistencia WHERE id_estudiante = ? AND fecha = ? "
            + "ORDER BY hora, id_asistencia";

    private static final String REGISTRAR_ASISTENCIA =
            "INSERT INTO asistencia (fecha, hora, tipo, id_estudiante) VALUES (?, ?, ?, ?)";

    @Override
    public List<Asistencia> obtenerAsistenciasPorEstudianteYFecha(int idEstudiante,
            LocalDate fecha) throws SQLException {
        List<Asistencia> asistencias = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_ASISTENCIAS)) {
            sentencia.setInt(1, idEstudiante);
            sentencia.setDate(2, Date.valueOf(fecha));
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    asistencias.add(convertirAsistencia(resultado));
                }
            }
        }
        return asistencias;
    }

    @Override
    public int registrarAsistencia(Asistencia asistencia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_ASISTENCIA,
                        Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setDate(1, Date.valueOf(asistencia.getFecha()));
            sentencia.setTime(2, Time.valueOf(asistencia.getHora()));
            sentencia.setString(3, asistencia.getTipo());
            sentencia.setInt(4, asistencia.getIdEstudiante());
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar la asistencia.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("No se obtuvo el identificador de la asistencia.");
                }
                return claves.getInt(1);
            }
        }
    }

    private Asistencia convertirAsistencia(ResultSet resultado) throws SQLException {
        return new Asistencia(
                resultado.getInt("id_asistencia"),
                resultado.getDate("fecha").toLocalDate(),
                resultado.getTime("hora").toLocalTime(),
                resultado.getString("tipo"),
                resultado.getInt("id_estudiante")
        );
    }
}
