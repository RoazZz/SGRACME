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
import sgracme.dominio.pojo.Constancia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa el registro y la consulta de constancias de curso.
 *
 * @author Alejandro González Lara
 */
public class ConstanciaDAO implements IConstanciaRepositorio {

    private static final String PENDIENTE = "pendiente";

    private static final String CONSULTAR_POR_INSCRIPCION =
            "SELECT id_constancia, estado_validacion, id_inscripcion "
            + "FROM constancia WHERE id_inscripcion = ? ORDER BY id_constancia LIMIT 1";

    private static final String REGISTRAR_CONSTANCIA =
            "INSERT INTO constancia (estado_validacion, id_inscripcion) VALUES (?, ?)";

    private static final String CONSULTAR_PENDIENTES =
            "SELECT co.id_constancia, co.estado_validacion, co.id_inscripcion, "
            + "e.id_estudiante, e.matricula, "
            + "TRIM(CONCAT_WS(' ', e.nombre, e.apellido_paterno, e.apellido_materno)) "
            + "AS nombre_estudiante, "
            + "c.id_curso, c.nombre AS nombre_curso, c.fecha_inicio, c.fecha_fin "
            + "FROM constancia co "
            + "INNER JOIN inscripcion i ON i.id_inscripcion = co.id_inscripcion "
            + "INNER JOIN estudiante e ON e.id_estudiante = i.id_estudiante "
            + "INNER JOIN curso c ON c.id_curso = i.id_curso "
            + "WHERE co.estado_validacion = ?";

    private static final String FILTRAR_PENDIENTES =
            " AND (LOCATE(LOWER(?), LOWER(e.matricula)) > 0 "
            + "OR LOCATE(LOWER(?), LOWER(c.nombre)) > 0)";

    private static final String ORDENAR_PENDIENTES =
            " ORDER BY c.fecha_fin DESC, co.id_constancia DESC";

    private static final String REGISTRAR_VALIDACION =
            "UPDATE constancia SET estado_validacion = ? "
            + "WHERE id_constancia = ? AND estado_validacion = ?";

    @Override
    public Optional<Constancia> obtenerConstanciaPorInscripcion(int idInscripcion)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_POR_INSCRIPCION)) {
            sentencia.setInt(1, idInscripcion);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirConstancia(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar la constancia de la inscripción.",
                    excepcionSQL);
        }
    }

    @Override
    public boolean registrarConstancia(Constancia constancia) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_CONSTANCIA)) {
            sentencia.setString(1, constancia.getEstadoValidacion());
            sentencia.setInt(2, constancia.getIdInscripcion());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al registrar la constancia.", excepcionSQL);
        }
    }

    @Override
    public List<DatosConstancia> obtenerConstanciasPendientes() throws RuntimeException {
        return buscarConstanciasPendientes("");
    }

    @Override
    public List<DatosConstancia> buscarConstanciasPendientes(String criterio)
            throws RuntimeException {
        boolean aplicarFiltro = criterio != null && !criterio.isEmpty();
        String consulta = CONSULTAR_PENDIENTES
                + (aplicarFiltro ? FILTRAR_PENDIENTES : "") + ORDENAR_PENDIENTES;
        List<DatosConstancia> constancias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, PENDIENTE);
            if (aplicarFiltro) {
                sentencia.setString(2, criterio);
                sentencia.setString(3, criterio);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    constancias.add(convertirDatosConstancia(resultado));
                }
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar las constancias pendientes.",
                    excepcionSQL);
        }
        return constancias;
    }

    @Override
    public Optional<DatosConstancia> obtenerDetalleConstanciaPendiente(int idConstancia)
            throws RuntimeException {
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
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar el detalle de la constancia.",
                    excepcionSQL);
        }
    }

    @Override
    public boolean registrarValidacion(int idConstancia, String estadoValidacion)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_VALIDACION)) {
            sentencia.setString(1, estadoValidacion);
            sentencia.setInt(2, idConstancia);
            sentencia.setString(3, PENDIENTE);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al registrar la validación de la constancia.",
                    excepcionSQL);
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
