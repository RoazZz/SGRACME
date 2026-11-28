package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import sgracme.dominio.contrato.IHorarioCursoRepositorio;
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
            "DELETE FROM horario_curso WHERE id_horario_curso = ?";

    @Override
    public List<HorarioCurso> obtenerHorariosPorCurso(int idCurso) throws SQLException {
        List<HorarioCurso> horarios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_HORARIOS)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(convertirHorario(resultado));
                }
            }
        }
        return horarios;
    }

    @Override
    public int registrarHorario(HorarioCurso horario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_HORARIO,
                        Statement.RETURN_GENERATED_KEYS)) {
            asignarDatosHorario(sentencia, horario);
            sentencia.setInt(4, horario.getIdCurso());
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

    @Override
    public boolean editarHorario(HorarioCurso horario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(EDITAR_HORARIO)) {
            asignarDatosHorario(sentencia, horario);
            sentencia.setInt(4, horario.getIdHorarioCurso());
            return sentencia.executeUpdate() == 1;
        }
    }

    private HorarioCurso convertirHorario(ResultSet resultado) throws SQLException {
        String diaGuardado = resultado.getString("dia_semana");
        HorarioCurso.DiaSemana diaSemana;
        try {
            diaSemana = HorarioCurso.DiaSemana.valueOf(diaGuardado.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException excepcion) {
            throw new SQLException("El día de la semana del horario no se reconoce.", excepcion);
        }

        return new HorarioCurso(
                resultado.getInt("id_horario_curso"),
                diaSemana,
                resultado.getTime("hora_inicio").toLocalTime(),
                resultado.getTime("hora_fin").toLocalTime(),
                resultado.getInt("id_curso")
        );
    }

    private void asignarDatosHorario(PreparedStatement sentencia, HorarioCurso horario)
            throws SQLException {
        sentencia.setString(1, horario.getDiaSemana().name().toLowerCase(Locale.ROOT));
        sentencia.setTime(2, Time.valueOf(horario.getHoraInicio()));
        sentencia.setTime(3, Time.valueOf(horario.getHoraFin()));
    }
}
