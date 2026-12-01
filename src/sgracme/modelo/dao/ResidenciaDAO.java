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
import sgracme.dominio.contrato.IResidenciaRepositorio;
import sgracme.dominio.pojo.Residencia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa el acceso a la tabla residencia y la asignación en grupo de
 * estudiantes a un área clínica.
 *
 * @author Ignacio Calixto León
 */
public class ResidenciaDAO implements IResidenciaRepositorio {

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
    public int contarEstudiantesPorAreaClinica(int idAreaClinica) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONTAR_RESIDENCIAS_DEL_AREA)) {
            sentencia.setInt(1, idAreaClinica);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }

    @Override
    public void registrarResidencias(List<Integer> idsEstudiantes, Residencia residencia)
            throws SQLException {
        validarResidencia(residencia);
        Set<Integer> seleccion = validarSeleccion(idsEstudiantes);
        int idAreaClinica = residencia.getIdAreaClinica();

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                // El bloqueo serializa las asignaciones que usan este DAO para la misma área.
                int limite = obtenerLimiteConBloqueo(conexion, idAreaClinica);
                validarCuposYDuplicados(conexion, idAreaClinica, seleccion, limite);
                insertarResidencias(conexion, seleccion, residencia);
                conexion.commit();
            } catch (SQLException | RuntimeException excepcion) {
                try {
                    conexion.rollback();
                } catch (SQLException excepcionReversion) {
                    excepcion.addSuppressed(excepcionReversion);
                }
                throw excepcion;
            }
        }
    }

    private void validarResidencia(Residencia residencia) {
        if (residencia == null || residencia.getIdAreaClinica() <= 0
                || residencia.getFechaInicio() == null || residencia.getFechaFin() == null) {
            throw new IllegalArgumentException(
                    "Se requiere un área clínica y las fechas de la residencia.");
        }
        if (!residencia.getFechaFin().isAfter(residencia.getFechaInicio())) {
            throw new IllegalArgumentException(
                    "La fecha de fin debe ser posterior a la fecha de inicio.");
        }
    }

    private Set<Integer> validarSeleccion(List<Integer> idsEstudiantes) {
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un estudiante.");
        }
        Set<Integer> seleccion = new LinkedHashSet<>();
        for (Integer idEstudiante : idsEstudiantes) {
            if (idEstudiante == null || idEstudiante <= 0 || !seleccion.add(idEstudiante)) {
                throw new IllegalArgumentException("Hay IDs inválidos o repetidos.");
            }
        }
        return seleccion;
    }

    private int obtenerLimiteConBloqueo(Connection conexion, int idAreaClinica)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(BLOQUEAR_AREA_CLINICA_ACTIVA)) {
            sentencia.setInt(1, idAreaClinica);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalStateException("El área clínica no existe o está inactiva.");
                }
                return resultado.getInt("limite_estudiantes");
            }
        }
    }

    private void validarCuposYDuplicados(Connection conexion, int idAreaClinica,
            Set<Integer> seleccion, int limite) throws SQLException {
        int cuposOcupados;
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONTAR_RESIDENCIAS_DEL_AREA)) {
            sentencia.setInt(1, idAreaClinica);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                cuposOcupados = resultado.getInt(1);
            }
        }
        if (seleccion.size() > limite - cuposOcupados) {
            throw new IllegalStateException("El área clínica no tiene cupos suficientes.");
        }

        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTAR_ESTUDIANTES_REGISTRADOS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                int idEstudiante = resultado.getInt("id_estudiante");
                if (seleccion.contains(idEstudiante)) {
                    throw new IllegalStateException("Ya tiene un área asignada el estudiante "
                            + "con ID " + idEstudiante + ".");
                }
            }
        }
    }

    private void insertarResidencias(Connection conexion, Set<Integer> seleccion,
            Residencia residencia) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_RESIDENCIA,
                Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setDate(1, Date.valueOf(residencia.getFechaInicio()));
            sentencia.setDate(2, Date.valueOf(residencia.getFechaFin()));
            sentencia.setBigDecimal(3, residencia.getCalificacion());
            sentencia.setInt(5, residencia.getIdAreaClinica());
            for (int idEstudiante : seleccion) {
                sentencia.setInt(4, idEstudiante);
                sentencia.addBatch();
            }

            int[] resultados = sentencia.executeBatch();
            if (resultados.length != seleccion.size()) {
                throw new SQLException("No se registraron todos los estudiantes seleccionados.");
            }
            for (int filas : resultados) {
                if (filas != 1 && filas != Statement.SUCCESS_NO_INFO) {
                    throw new SQLException("No se pudo guardar una de las residencias.");
                }
            }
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
