package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IInscripcionRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Inscripcion;
import sgracme.modelo.ConexionBD;

/**
 * Implementa el acceso a la tabla inscripcion y el registro en grupo.
 *
 * @author Alejandro González Lara
 */
public class InscripcionDAO implements IInscripcionRepositorio {

    private static final String CURSANDO = "cursando";

    private static final String CONSULTAR_INSCRIPCIONES =
            "SELECT id_inscripcion, fecha_inscripcion, estado, id_estudiante, id_curso "
            + "FROM inscripcion";

    private static final String CONTAR_INSCRIPCIONES_CURSANDO =
            "SELECT COUNT(*) FROM inscripcion WHERE id_curso = ? AND estado = ?";

    private static final String BLOQUEAR_CURSO =
            "SELECT estado, fecha_fin, limite_estudiantes FROM curso WHERE id_curso = ? FOR UPDATE";

    private static final String CONSULTAR_POR_CURSO =
            CONSULTAR_INSCRIPCIONES + " WHERE id_curso = ? ORDER BY id_inscripcion";

    private static final String REGISTRAR_INSCRIPCION =
            "INSERT INTO inscripcion (fecha_inscripcion, estado, id_estudiante, id_curso) "
            + "SELECT ?, ?, id_estudiante, ? FROM estudiante "
            + "WHERE id_estudiante = ? AND estado = ?";

    private static final Logger REGISTRADOR = Logger.getLogger(InscripcionDAO.class.getName());
    
    @Override
    public Optional<Inscripcion> obtenerInscripcionPorId(int idInscripcion)
            throws RuntimeException {
        String consulta = CONSULTAR_INSCRIPCIONES + " WHERE id_inscripcion = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idInscripcion);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirInscripcion(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException excepcion) {
            throw errorAlmacenamiento("Error al consultar la inscripción.", excepcion);
        }
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return consultarInscripciones(conexion, CONSULTAR_POR_CURSO, idCurso);
        } catch (SQLException excepcion) {
            throw errorAlmacenamiento("Error al consultar las inscripciones del curso.", excepcion);
        }
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorEstudiante(int idEstudiante)
            throws RuntimeException {
        String consulta = CONSULTAR_INSCRIPCIONES + " WHERE id_estudiante = ? "
                + "ORDER BY fecha_inscripcion DESC, id_inscripcion DESC";
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return consultarInscripciones(conexion, consulta, idEstudiante);
        } catch (SQLException excepcion) {
            throw errorAlmacenamiento("Error al consultar las inscripciones del estudiante.",
                    excepcion);
        }
    }

    @Override
    public int contarInscripcionesCursandoPorCurso(int idCurso) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return contarInscripcionesCursandoPorCurso(conexion, idCurso);
        } catch (SQLException excepcion) {
            throw errorAlmacenamiento("Error al contar los cupos ocupados.", excepcion);
        }
    }

    int contarInscripcionesCursandoPorCurso(Connection conexion, int idCurso) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(CONTAR_INSCRIPCIONES_CURSANDO)) {
            sentencia.setInt(1, idCurso);
            sentencia.setString(2, CURSANDO);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }

    void concluirInscripciones(Connection conexion, int idCurso) throws SQLException {
        String actualizacion = "UPDATE inscripcion SET estado = ? WHERE id_curso = ? AND estado = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(actualizacion)) {
            sentencia.setString(1, "concluido");
            sentencia.setInt(2, idCurso);
            sentencia.setString(3, CURSANDO);
            sentencia.executeUpdate();
        }
    }

    @Override
    public void registrarInscripciones(int idCurso, List<Integer> idsEstudiantes,
            LocalDate fechaInscripcion, ValidadorAsignacion validador) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                validarConDatosDelCurso(conexion, idCurso, validador);
                insertarInscripciones(conexion, idCurso, idsEstudiantes, fechaInscripcion);
                conexion.commit();
            } catch (SQLException | RuntimeException excepcion) {
                try {
                    conexion.rollback();
                } catch (SQLException excepcionReversion) {
                    excepcion.addSuppressed(excepcionReversion);
                }
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            throw errorAlmacenamiento("Error al registrar las inscripciones.", excepcion);
        }
    }

    private List<Inscripcion> consultarInscripciones(Connection conexion, String consulta,
            int identificador) throws SQLException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, identificador);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    inscripciones.add(convertirInscripcion(resultado));
                }
            }
        }
        return inscripciones;
    }

    private Inscripcion convertirInscripcion(ResultSet resultado) throws SQLException {
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setIdInscripcion(resultado.getInt("id_inscripcion"));
        inscripcion.setFechaInscripcion(resultado.getDate("fecha_inscripcion").toLocalDate());
        inscripcion.setEstado(resultado.getString("estado"));
        inscripcion.setIdEstudiante(resultado.getInt("id_estudiante"));
        inscripcion.setIdCurso(resultado.getInt("id_curso"));
        return inscripcion;
    }

    private void validarConDatosDelCurso(Connection conexion, int idCurso,
            ValidadorAsignacion validador) throws SQLException {
        Estado estado;
        LocalDate fechaFin;
        int limite;
        try (PreparedStatement sentencia = conexion.prepareStatement(BLOQUEAR_CURSO)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalStateException("El curso seleccionado ya no existe.");
                }
                estado = Estado.obtenerPorValorBaseDatos(resultado.getString("estado"));
                Date fecha = resultado.getDate("fecha_fin");
                fechaFin = fecha == null ? null : fecha.toLocalDate();
                limite = resultado.getInt("limite_estudiantes");
            }
        }
        validador.validar(estado, fechaFin, limite,
                consultarInscripciones(conexion, CONSULTAR_POR_CURSO, idCurso));
    }

    private RuntimeException errorAlmacenamiento(String mensaje, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        return new RuntimeException(mensaje, excepcion);
    }

    private void insertarInscripciones(Connection conexion, int idCurso, List<Integer> seleccion,
            LocalDate fechaInscripcion) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_INSCRIPCION)) {
            sentencia.setDate(1, Date.valueOf(fechaInscripcion));
            sentencia.setString(2, CURSANDO);
            sentencia.setInt(3, idCurso);
            sentencia.setString(5, Estado.ACTIVO.getValorBaseDatos());

            for (int idEstudiante : seleccion) {
                sentencia.setInt(4, idEstudiante);
                if (sentencia.executeUpdate() != 1) {
                    throw new IllegalStateException(
                            "El estudiante con ID " + idEstudiante + " ya no está disponible.");
                }
            }
        }
    }
}