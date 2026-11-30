package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.contrato.IConstanciaRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Constancia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa el registro y la consulta de constancias de curso.
 *
 * @author Alejandro González Lara
 */
public class ConstanciaDAO implements IConstanciaRepositorio {

    private static final String PENDIENTE = "Pendiente";
    private static final String VALIDADA = "Validada";
    private static final String NO_VALIDADA = "No validada";

    private static final String CONSULTAR_POR_INSCRIPCION =
            "SELECT id_constancia, estado_validacion, id_inscripcion "
            + "FROM constancia WHERE id_inscripcion = ? ORDER BY id_constancia LIMIT 1";

    private static final String BLOQUEAR_INSCRIPCION_DE_CURSO_CONCLUIDO =
            "SELECT i.id_inscripcion FROM inscripcion i "
            + "INNER JOIN curso c ON c.id_curso = i.id_curso "
            + "WHERE i.id_inscripcion = ? AND c.estado = ? FOR UPDATE";

    private static final String REGISTRAR_CONSTANCIA =
            "INSERT INTO constancia (estado_validacion, id_inscripcion) VALUES (?, ?)";

    private static final String CONSULTAR_PENDIENTES =
            "SELECT co.id_constancia, co.estado_validacion, co.id_inscripcion, "
            + "e.id_estudiante, e.matricula, "
            + "CONCAT_WS(' ', e.nombre, e.apellido_paterno, e.apellido_materno) "
            + "AS nombre_estudiante, "
            + "c.id_curso, c.nombre AS nombre_curso, c.fecha_inicio, c.fecha_fin "
            + "FROM constancia co "
            + "INNER JOIN inscripcion i ON i.id_inscripcion = co.id_inscripcion "
            + "INNER JOIN estudiante e ON e.id_estudiante = i.id_estudiante "
            + "INNER JOIN curso c ON c.id_curso = i.id_curso "
            + "WHERE co.estado_validacion = ?";

    private static final String FILTRAR_PENDIENTES =
            " AND (LOCATE(?, e.matricula) > 0 OR LOCATE(?, c.nombre) > 0)";

    private static final String ORDENAR_PENDIENTES =
            " ORDER BY c.fecha_fin DESC, co.id_constancia DESC";

    private static final String REGISTRAR_VALIDACION =
            "UPDATE constancia SET estado_validacion = ? "
            + "WHERE id_constancia = ? AND estado_validacion = ?";

    @Override
    public Optional<Constancia> obtenerConstanciaPorInscripcion(int idInscripcion)
            throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return consultarPorInscripcion(conexion, idInscripcion);
        }
    }

    @Override
    public boolean registrarConstanciaPendiente(int idInscripcion) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                // El bloqueo de la inscripción mantiene juntas la revisión y el alta.
                if (!bloquearInscripcionDeCursoConcluido(conexion, idInscripcion)
                        || consultarPorInscripcion(conexion, idInscripcion).isPresent()) {
                    conexion.rollback();
                    return false;
                }

                try (PreparedStatement sentencia = conexion.prepareStatement(
                        REGISTRAR_CONSTANCIA)) {
                    sentencia.setString(1, PENDIENTE);
                    sentencia.setInt(2, idInscripcion);
                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException("No se pudo registrar la constancia.");
                    }
                }
                conexion.commit();
                return true;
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

    @Override
    public List<DatosConstancia> obtenerConstanciasPendientes() throws SQLException {
        return buscarConstanciasPendientes("");
    }

    @Override
    public List<DatosConstancia> buscarConstanciasPendientes(String criterio) throws SQLException {
        String texto = criterio == null ? "" : criterio.trim();
        boolean aplicarFiltro = !texto.isEmpty();
        String consulta = CONSULTAR_PENDIENTES
                + (aplicarFiltro ? FILTRAR_PENDIENTES : "") + ORDENAR_PENDIENTES;
        List<DatosConstancia> constancias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, PENDIENTE);
            if (aplicarFiltro) {
                sentencia.setString(2, texto);
                sentencia.setString(3, texto);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    constancias.add(convertirDatosConstancia(resultado));
                }
            }
        }
        return constancias;
    }

    @Override
    public Optional<DatosConstancia> obtenerDetalleConstanciaPendiente(int idConstancia)
            throws SQLException {
        String consulta = CONSULTAR_PENDIENTES + " AND co.id_constancia = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, PENDIENTE);
            sentencia.setInt(2, idConstancia);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirDatosConstancia(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public boolean registrarValidacion(int idConstancia, boolean validada) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_VALIDACION)) {
            sentencia.setString(1, validada ? VALIDADA : NO_VALIDADA);
            sentencia.setInt(2, idConstancia);
            sentencia.setString(3, PENDIENTE);
            return sentencia.executeUpdate() == 1;
        }
    }

    private Optional<Constancia> consultarPorInscripcion(Connection conexion, int idInscripcion)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_POR_INSCRIPCION)) {
            sentencia.setInt(1, idInscripcion);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirConstancia(resultado));
                }
                return Optional.empty();
            }
        }
    }

    private boolean bloquearInscripcionDeCursoConcluido(Connection conexion, int idInscripcion)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                BLOQUEAR_INSCRIPCION_DE_CURSO_CONCLUIDO)) {
            sentencia.setInt(1, idInscripcion);
            sentencia.setString(2, Estado.INACTIVO.getValorBaseDatos());
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private Constancia convertirConstancia(ResultSet resultado) throws SQLException {
        return new Constancia(resultado.getString("estado_validacion"),
                resultado.getInt("id_constancia"), resultado.getInt("id_inscripcion"));
    }

    private DatosConstancia convertirDatosConstancia(ResultSet resultado) throws SQLException {
        return new DatosConstancia(
                convertirConstancia(resultado),
                resultado.getInt("id_estudiante"),
                resultado.getString("matricula"),
                resultado.getString("nombre_estudiante"),
                resultado.getInt("id_curso"),
                resultado.getString("nombre_curso"),
                resultado.getObject("fecha_inicio", LocalDate.class),
                resultado.getObject("fecha_fin", LocalDate.class));
    }
}
