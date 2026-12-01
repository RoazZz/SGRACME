package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a las tablas guardia y horario_guardia.
 *
 * @author Ignacio Calixto León
 */
public class GuardiaDAO implements IGuardiaRepositorio {

    private static final String CONSULTAR_GUARDIAS_DEL_ESTUDIANTE =
            "SELECT guardia.id_guardia, guardia.tipo, guardia.estado, "
            + "guardia.fecha_inicio, guardia.fecha_fin "
            + "FROM guardia "
            + "INNER JOIN estudiante_guardia "
            + "ON estudiante_guardia.id_guardia = guardia.id_guardia "
            + "WHERE estudiante_guardia.id_estudiante = ? AND guardia.estado = 'activo' "
            + "ORDER BY guardia.id_guardia";

    private static final String CONSULTAR_HORARIOS_DEL_ESTUDIANTE =
            "SELECT horario_guardia.id_horario_guardia, horario_guardia.dia_semana, "
            + "horario_guardia.hora_inicio, horario_guardia.hora_fin, "
            + "horario_guardia.id_guardia "
            + "FROM horario_guardia "
            + "INNER JOIN guardia ON guardia.id_guardia = horario_guardia.id_guardia "
            + "INNER JOIN estudiante_guardia "
            + "ON estudiante_guardia.id_guardia = guardia.id_guardia "
            + "WHERE estudiante_guardia.id_estudiante = ? AND guardia.estado = 'activo' "
            + "ORDER BY horario_guardia.dia_semana, horario_guardia.hora_inicio";

    @Override
    public List<Guardia> obtenerGuardiasPorEstudiante(int idEstudiante) throws SQLException {
        List<Guardia> guardias = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTAR_GUARDIAS_DEL_ESTUDIANTE)) {
            sentencia.setInt(1, idEstudiante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    guardias.add(new Guardia(
                            resultado.getInt("id_guardia"),
                            resultado.getString("tipo"),
                            Estado.obtenerPorValorBaseDatos(resultado.getString("estado")),
                            resultado.getObject("fecha_inicio", LocalDate.class),
                            resultado.getObject("fecha_fin", LocalDate.class)
                    ));
                }
            }
        }
        return guardias;
    }

    @Override
    public List<HorarioGuardia> obtenerHorariosPorEstudiante(int idEstudiante)
            throws SQLException {
        List<HorarioGuardia> horarios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTAR_HORARIOS_DEL_ESTUDIANTE)) {
            sentencia.setInt(1, idEstudiante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(new HorarioGuardia(
                            resultado.getInt("id_horario_guardia"),
                            DiaSemana.obtenerPorValorBaseDatos(resultado.getString("dia_semana")),
                            resultado.getTime("hora_inicio").toLocalTime(),
                            resultado.getTime("hora_fin").toLocalTime(),
                            resultado.getInt("id_guardia")
                    ));
                }
            }
        }
        return horarios;
    }
}
