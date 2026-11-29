package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a las tablas guardia y horario_guardia.
 *
 * @author Ignacio Calixto León
 */
public class GuardiaDAO implements IGuardiaRepositorio {

    private static final String CONSULTAR_GUARDIA_DEL_ESTUDIANTE =
            "SELECT guardia.id_guardia, guardia.tipo, guardia.estado, guardia.fecha_inicio, "
            + "guardia.fecha_fin "
            + "FROM guardia "
            + "INNER JOIN estudiante_guardia "
            + "ON estudiante_guardia.id_guardia = guardia.id_guardia "
            + "WHERE estudiante_guardia.id_estudiante = ? AND guardia.estado = 'activo' "
            + "ORDER BY guardia.id_guardia";

    private static final String CONSULTAR_HORARIOS =
            "SELECT id_horario_guardia, dia_semana, hora_inicio, hora_fin, id_guardia "
            + "FROM horario_guardia WHERE id_guardia = ? "
            + "ORDER BY dia_semana, hora_inicio, id_horario_guardia";

    @Override
    public Optional<Guardia> obtenerGuardiaPorEstudiante(int idEstudiante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_GUARDIA_DEL_ESTUDIANTE)) {
            sentencia.setInt(1, idEstudiante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirGuardia(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<HorarioGuardia> obtenerHorariosPorGuardia(int idGuardia) throws SQLException {
        List<HorarioGuardia> horarios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_HORARIOS)) {
            sentencia.setInt(1, idGuardia);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(convertirHorario(resultado));
                }
            }
        }
        return horarios;
    }

    private Guardia convertirGuardia(ResultSet resultado) throws SQLException {
        Guardia.Estado estado;
        switch (resultado.getString("estado")) {
            case "activo":
                estado = Guardia.Estado.ACTIVO;
                break;
            case "inactivo":
                estado = Guardia.Estado.INACTIVO;
                break;
            default:
                throw new SQLException("La guardia tiene un estado no reconocido.");
        }

        return new Guardia(
                resultado.getInt("id_guardia"),
                resultado.getString("tipo"),
                estado,
                resultado.getObject("fecha_inicio", LocalDate.class),
                resultado.getObject("fecha_fin", LocalDate.class)
        );
    }

    private HorarioGuardia convertirHorario(ResultSet resultado) throws SQLException {
        String diaGuardado = resultado.getString("dia_semana");
        HorarioGuardia.DiaSemana diaSemana;
        try {
            diaSemana = HorarioGuardia.DiaSemana.valueOf(diaGuardado.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException excepcion) {
            throw new SQLException("El día de la semana del horario no se reconoce.", excepcion);
        }

        return new HorarioGuardia(
                resultado.getInt("id_horario_guardia"),
                diaSemana,
                resultado.getTime("hora_inicio").toLocalTime(),
                resultado.getTime("hora_fin").toLocalTime(),
                resultado.getInt("id_guardia")
        );
    }
}
