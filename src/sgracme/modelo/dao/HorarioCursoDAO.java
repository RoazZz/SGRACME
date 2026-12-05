package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import sgracme.dominio.contrato.IHorarioCursoRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla horario_curso.
 *
 * @author Alejandro González Lara
 */
public class HorarioCursoDAO implements IHorarioCursoRepositorio {

    private static final String CONSULTAR_HORARIOS =
            "SELECT id_horario_curso, dia_semana, hora_inicio, hora_fin, id_curso "
            + "FROM horario_curso WHERE id_curso = ? "
            + "ORDER BY dia_semana, hora_inicio, id_horario_curso";

    private static final String REGISTRAR_HORARIO =
            "INSERT INTO horario_curso (dia_semana, hora_inicio, hora_fin, id_curso) "
            + "VALUES (?, ?, ?, ?)";

    private static final String EDITAR_HORARIO =
            "UPDATE horario_curso SET dia_semana = ?, hora_inicio = ?, hora_fin = ? "
            + "WHERE id_horario_curso = ?";

    private static final String ELIMINAR_HORARIO =
            "DELETE FROM horario_curso WHERE id_horario_curso = ? AND id_curso = ?";

    @Override
    public List<HorarioCurso> obtenerHorariosPorCurso(int idCurso)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return obtenerHorariosPorCurso(conexion, idCurso);
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException(
                    "Error al consultar los horarios del curso.", excepcionSQL);
        }
    }

    List<HorarioCurso> obtenerHorariosPorCurso(Connection conexion, int idCurso)
            throws SQLException {
        List<HorarioCurso> horarios = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_HORARIOS)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(convertirHorario(resultado));
                }
            }
        }
        return horarios;
    }

    int registrarHorario(Connection conexion, int idCurso, HorarioCurso horario)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_HORARIO,
                Statement.RETURN_GENERATED_KEYS)) {
            asignarDatosHorario(sentencia, horario);
            sentencia.setInt(4, idCurso);
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el horario del curso.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("No se obtuvo el ID del horario registrado.");
                }
                return claves.getInt(1);
            }
        }
    }

    private boolean editarHorario(Connection conexion, int idHorario, HorarioCurso horario)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(EDITAR_HORARIO)) {
            asignarDatosHorario(sentencia, horario);
            sentencia.setInt(4, idHorario);
            return sentencia.executeUpdate() == 1;
        }
    }

    void sincronizarHorarios(Connection conexion, int idCurso, List<HorarioCurso> guardados,
            Map<DiaSemana, HorarioCurso> horariosPorDia) throws SQLException {
        Map<DiaSemana, HorarioCurso> pendientes = new EnumMap<>(DiaSemana.class);
        pendientes.putAll(horariosPorDia);

        for (HorarioCurso registrado : guardados) {
            HorarioCurso horario = pendientes.remove(registrado.getDiaSemana());
            if (horario == null) {
                eliminarHorario(conexion, idCurso, registrado.getIdHorarioCurso());
            } else if (!horario.getHoraInicio().equals(registrado.getHoraInicio())
                    || !horario.getHoraFin().equals(registrado.getHoraFin())) {
                editarHorario(conexion, registrado.getIdHorarioCurso(), horario);
            }
        }

        for (HorarioCurso horario : pendientes.values()) {
            registrarHorario(conexion, idCurso, horario);
        }
    }

    private void eliminarHorario(Connection conexion, int idCurso, int idHorario)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(ELIMINAR_HORARIO)) {
            sentencia.setInt(1, idHorario);
            sentencia.setInt(2, idCurso);
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo quitar un día del horario del curso.");
            }
        }
    }

    private HorarioCurso convertirHorario(ResultSet resultado) throws SQLException {
        DiaSemana diaSemana;
        try {
            diaSemana = DiaSemana.obtenerPorValorBaseDatos(resultado.getString("dia_semana"));
        } catch (IllegalArgumentException excepcion) {
            throw new SQLException("El día de la semana del horario no se reconoce.", excepcion);
        }

        return new HorarioCurso(
                resultado.getInt("id_horario_curso"),
                diaSemana,
                resultado.getObject("hora_inicio", LocalTime.class),
                resultado.getObject("hora_fin", LocalTime.class),
                resultado.getInt("id_curso")
        );
    }

    private void asignarDatosHorario(PreparedStatement sentencia, HorarioCurso horario)
            throws SQLException {
        sentencia.setString(1, horario.getDiaSemana().getValorBaseDatos());
        sentencia.setString(2, horario.getHoraInicio().format(DateTimeFormatter.ISO_LOCAL_TIME));
        sentencia.setString(3, horario.getHoraFin().format(DateTimeFormatter.ISO_LOCAL_TIME));
    }
}
