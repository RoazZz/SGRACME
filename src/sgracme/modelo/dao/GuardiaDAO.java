package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

    // DISTINCT porque estudiante_guardia no impide ligar dos veces al mismo estudiante
    // con la misma guardia, y eso repetiria los renglones al unir las tablas.
    private static final String CONSULTAR_GUARDIAS_DEL_ESTUDIANTE =
            "SELECT DISTINCT guardia.id_guardia, guardia.tipo, guardia.estado, "
            + "guardia.fecha_inicio, guardia.fecha_fin "
            + "FROM guardia "
            + "INNER JOIN estudiante_guardia "
            + "ON estudiante_guardia.id_guardia = guardia.id_guardia "
            + "WHERE estudiante_guardia.id_estudiante = ? AND guardia.estado = 'activo' "
            + "ORDER BY guardia.id_guardia";

    private static final String CONSULTAR_HORARIOS_DEL_ESTUDIANTE =
            "SELECT DISTINCT horario_guardia.id_horario_guardia, horario_guardia.dia_semana, "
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
                    guardias.add(convertirGuardia(resultado));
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
