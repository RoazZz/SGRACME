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
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IAsistenciaRepositorio;
import sgracme.dominio.pojo.Asistencia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla asistencia.
 *
 * @author Ignacio Calixto León
 */
public class AsistenciaDAO implements IAsistenciaRepositorio {

    private static final Logger REGISTRADOR = Logger.getLogger(AsistenciaDAO.class.getName());

    private static final String CONSULTAR_ASISTENCIAS =
            "SELECT id_asistencia, fecha, hora, tipo, id_estudiante "
            + "FROM asistencia WHERE id_estudiante = ? AND fecha = ? "
            + "ORDER BY hora, id_asistencia";

    private static final String REGISTRAR_ASISTENCIA =
            "INSERT INTO asistencia (fecha, hora, tipo, id_estudiante) VALUES (?, ?, ?, ?)";

    @Override
    public List<Asistencia> obtenerAsistenciasPorEstudianteYFecha(int idEstudiante,
            LocalDate fecha) throws RuntimeException {
        List<Asistencia> asistencias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_ASISTENCIAS)) {
            sentencia.setInt(1, idEstudiante);
            sentencia.setDate(2, Date.valueOf(fecha));

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    asistencias.add(new Asistencia(
                            resultado.getInt("id_asistencia"),
                            resultado.getDate("fecha").toLocalDate(),
                            resultado.getTime("hora").toLocalTime(),
                            resultado.getString("tipo"),
                            resultado.getInt("id_estudiante")
                    ));
                }
            }
            return asistencias;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar las asistencias del día",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public int registrarAsistencia(Asistencia asistencia) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_ASISTENCIA,
                        Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setDate(1, Date.valueOf(asistencia.getFecha()));
            sentencia.setTime(2, Time.valueOf(asistencia.getHora()));
            sentencia.setString(3, asistencia.getTipo());
            sentencia.setInt(4, asistencia.getIdEstudiante());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas != 1) {
                throw new SQLException("No se pudo registrar la asistencia.");
            }

            try (ResultSet idGenerado = sentencia.getGeneratedKeys()) {
                if (!idGenerado.next()) {
                    throw new SQLException("No se pudo recuperar el ID de la asistencia.");
                }
                return idGenerado.getInt(1);
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al registrar la asistencia", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }
}   