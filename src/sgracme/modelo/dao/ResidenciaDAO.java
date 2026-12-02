package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IResidenciaRepositorio;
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
    int CREDENCIALES_INCORRECTAS = -1;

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
    public void registrarResidencias(List<Integer> idsEstudiantes, Residencia residencia)
            throws RuntimeException {
        if (residencia == null || residencia.getIdAreaClinica() <= 0
                || residencia.getFechaInicio() == null || residencia.getFechaFin() == null) {
            throw new IllegalArgumentException(
                    "Se requiere un área clínica y las fechas de la residencia.");
        }
        if (!residencia.getFechaFin().isAfter(residencia.getFechaInicio())) {
            throw new IllegalArgumentException(
                    "La fecha de fin debe ser posterior a la fecha de inicio.");
        }
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un estudiante.");
        }

        Set<Integer> seleccion = new LinkedHashSet<>();
        for (Integer idEstudiante : idsEstudiantes) {
            if (idEstudiante == null || idEstudiante <= 0 || !seleccion.add(idEstudiante)) {
                throw new IllegalArgumentException("Hay IDs inválidos o repetidos.");
            }
        }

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
                            "El área clínica no tiene cupos suficientes.");
                }

                try (PreparedStatement sentenciaRegistrados =
                        conexion.prepareStatement(CONSULTAR_ESTUDIANTES_REGISTRADOS);
                        ResultSet resultado = sentenciaRegistrados.executeQuery()) {
                    while (resultado.next()) {
                        int idEstudiante = resultado.getInt("id_estudiante");
                        if (seleccion.contains(idEstudiante)) {
                            throw new IllegalStateException(
                                    "Ya tiene un área asignada el estudiante con ID "
                                            + idEstudiante + ".");
                        }
                    }
                }

                try (PreparedStatement sentenciaResidencia =
                        conexion.prepareStatement(REGISTRAR_RESIDENCIA)) {
                    sentenciaResidencia.setDate(1, Date.valueOf(residencia.getFechaInicio()));
                    sentenciaResidencia.setDate(2, Date.valueOf(residencia.getFechaFin()));
                    sentenciaResidencia.setBigDecimal(3, residencia.getCalificacion());
                    sentenciaResidencia.setInt(5, idAreaClinica);
                    for (int idEstudiante : seleccion) {
                        sentenciaResidencia.setInt(4, idEstudiante);
                        sentenciaResidencia.addBatch();
                    }

                    int[] filasPorResidencia = sentenciaResidencia.executeBatch();
                    if (filasPorResidencia.length != seleccion.size()) {
                        throw new SQLException(
                                "No se registraron todos los estudiantes seleccionados.");
                    }
                    for (int filasAfectadas : filasPorResidencia) {
                        if (filasAfectadas != 1
                                && filasAfectadas != Statement.SUCCESS_NO_INFO) {
                            throw new SQLException(
                                    "No se pudo guardar una de las residencias.");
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