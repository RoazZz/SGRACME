package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IResidenciaRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.dominio.pojo.Residencia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa el acceso a la tabla residencia y la asignación en grupo de
 * estudiantes a un área clínica.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Ignacio Calixto León
 */
public class ResidenciaDAO implements IResidenciaRepositorio {

    private static final Logger REGISTRADOR = Logger.getLogger(ResidenciaDAO.class.getName());

    private static final String CONTAR_RESIDENCIAS_DEL_AREA =
            "SELECT COUNT(DISTINCT id_estudiante) "
            + "FROM residencia WHERE id_area_clinica = ?";

    private static final String BLOQUEAR_AREA_CLINICA_ACTIVA =
            "SELECT limite_estudiantes FROM area_clinica WHERE id_area_clinica = ? "
            + "AND estado = 'activo' FOR UPDATE";

    private static final String CONSULTAR_ESTUDIANTES_REGISTRADOS =
            "SELECT id_estudiante FROM residencia";

    private static final String REGISTRAR_RESIDENCIA =
            "INSERT INTO residencia "
            + "(fecha_inicio, fecha_fin, calificacion, id_estudiante, id_area_clinica) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String REGISTRAR_HORARIO_RESIDENCIA =
            "INSERT INTO horario_residencia "
            + "(dia_semana, hora_entrada, hora_salida, id_residencia) "
            + "VALUES (?, ?, ?, ?)";

    private static final String CONSULTAR_HORARIO_RESIDENCIA_VIGENTE =
            "SELECT horario_residencia.id_horario_residencia, horario_residencia.dia_semana, "
            + "horario_residencia.hora_entrada, horario_residencia.hora_salida, "
            + "horario_residencia.id_residencia "
            + "FROM horario_residencia "
            + "INNER JOIN residencia "
            + "ON residencia.id_residencia = horario_residencia.id_residencia "
            + "WHERE residencia.id_estudiante = ? "
            + "AND ? BETWEEN residencia.fecha_inicio AND residencia.fecha_fin "
            + "ORDER BY horario_residencia.dia_semana, horario_residencia.hora_entrada";

    private static final String CONSULTAR_ESTUDIANTES_ASIGNADOS =
        "SELECT 1 FROM residencia "
        + "WHERE id_area_clinica = ? "
        + "LIMIT 1";

    @Override
    public int contarEstudiantesPorAreaClinica(int idAreaClinica) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONTAR_RESIDENCIAS_DEL_AREA)) {
            sentencia.setInt(1, idAreaClinica);

            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al contar las residencias del área clínica",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public void registrarResidencias(List<Integer> idsEstudiantes, Residencia residencia,
            List<HorarioResidencia> horarios) throws RuntimeException {
        Set<Integer> seleccion = new LinkedHashSet<>(idsEstudiantes);
        int idAreaClinica = residencia.getIdAreaClinica();

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                int limite;
                try (PreparedStatement sentenciaBloqueo =
                        conexion.prepareStatement(BLOQUEAR_AREA_CLINICA_ACTIVA)) {
                    sentenciaBloqueo.setInt(1, idAreaClinica);

                    try (ResultSet resultado = sentenciaBloqueo.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalStateException(
                                    "El área clínica no existe o está inactiva.");
                        }
                        limite = resultado.getInt("limite_estudiantes");
                    }
                }

                int cuposOcupados;
                try (PreparedStatement sentenciaConteo =
                        conexion.prepareStatement(CONTAR_RESIDENCIAS_DEL_AREA)) {
                    sentenciaConteo.setInt(1, idAreaClinica);

                    try (ResultSet resultado = sentenciaConteo.executeQuery()) {
                        resultado.next();
                        cuposOcupados = resultado.getInt(1);
                    }
                }
                if (seleccion.size() > limite - cuposOcupados) {
                    throw new IllegalStateException(
                            "La cantidad de estudiantes seleccionados excede el cupo "
                            + "disponible del área. Por favor, reduzca su selección.");
                }

                try (PreparedStatement sentenciaRegistrados =
                        conexion.prepareStatement(CONSULTAR_ESTUDIANTES_REGISTRADOS);
                        ResultSet resultado = sentenciaRegistrados.executeQuery()) {
                    while (resultado.next()) {
                        int idEstudiante = resultado.getInt("id_estudiante");
                        if (seleccion.contains(idEstudiante)) {
                            throw new IllegalStateException(
                                    "Uno de los estudiantes seleccionados ya tiene un "
                                    + "área asignada.");
                        }
                    }
                }

                try (PreparedStatement sentenciaResidencia = conexion.prepareStatement(
                                REGISTRAR_RESIDENCIA, Statement.RETURN_GENERATED_KEYS);
                        PreparedStatement sentenciaHorario =
                                conexion.prepareStatement(REGISTRAR_HORARIO_RESIDENCIA)) {
                    sentenciaResidencia.setObject(1, residencia.getFechaInicio());
                    sentenciaResidencia.setObject(2, residencia.getFechaFin());
                    sentenciaResidencia.setBigDecimal(3, residencia.getCalificacion());
                    sentenciaResidencia.setInt(5, idAreaClinica);

                    for (int idEstudiante : seleccion) {
                        sentenciaResidencia.setInt(4, idEstudiante);
                        if (sentenciaResidencia.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudo guardar una de las residencias.");
                        }

                        int idResidencia;
                        try (ResultSet idGenerado = sentenciaResidencia.getGeneratedKeys()) {
                            if (!idGenerado.next()) {
                                throw new SQLException(
                                        "No se pudo recuperar el ID de la residencia.");
                            }
                            idResidencia = idGenerado.getInt(1);
                        }

                        for (HorarioResidencia horario : horarios) {
                            sentenciaHorario.setString(1,
                                    horario.getDiaSemana().getValorBaseDatos());
                            sentenciaHorario.setObject(2, horario.getHoraEntrada());
                            sentenciaHorario.setObject(3, horario.getHoraSalida());
                            sentenciaHorario.setInt(4, idResidencia);
                            sentenciaHorario.addBatch();
                        }

                        int[] filasPorHorario = sentenciaHorario.executeBatch();
                        if (filasPorHorario.length != horarios.size()) {
                            throw new SQLException(
                                    "No se registraron todos los días del horario.");
                        }
                        for (int filasAfectadas : filasPorHorario) {
                            if (filasAfectadas != 1
                                    && filasAfectadas != Statement.SUCCESS_NO_INFO) {
                                throw new SQLException(
                                        "No se pudo guardar uno de los días del horario.");
                            }
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | IllegalStateException excepcion) {
                try {
                    conexion.rollback();
                } catch (SQLException excepcionReversion) {
                    excepcion.addSuppressed(excepcionReversion);
                }
                throw excepcion;
            }
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al registrar las residencias del área clínica",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public List<HorarioResidencia> obtenerHorariosDeResidenciaVigente(int idEstudiante,
            LocalDate fecha) throws RuntimeException {
        List<HorarioResidencia> horarios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_HORARIO_RESIDENCIA_VIGENTE)) {
            sentencia.setInt(1, idEstudiante);
            sentencia.setObject(2, fecha);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(new HorarioResidencia(
                            resultado.getInt("id_horario_residencia"),
                            DiaSemana.obtenerPorValorBaseDatos(
                                    resultado.getString("dia_semana")),
                            resultado.getObject("hora_entrada", LocalTime.class),
                            resultado.getObject("hora_salida", LocalTime.class),
                            resultado.getInt("id_residencia")
                    ));
                }
            }
            return horarios;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al consultar el horario de residencia del estudiante", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public boolean hasEstudiantesAsignados(int idAreaClinica) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentenciaConsultaEstudiantes
                = conexion.prepareStatement(CONSULTAR_ESTUDIANTES_ASIGNADOS)) {

            sentenciaConsultaEstudiantes.setInt(1, idAreaClinica);

            try (ResultSet resultado = sentenciaConsultaEstudiantes.executeQuery()) {
                return resultado.next();
            }
        }
    }
}