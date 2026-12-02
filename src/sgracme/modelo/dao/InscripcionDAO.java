package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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

    private static final String BLOQUEAR_CURSO_ACTIVO =
            "SELECT limite_estudiantes FROM curso WHERE id_curso = ? "
            + "AND estado = ? AND fecha_fin >= ? FOR UPDATE";

    private static final String CONSULTAR_INSCRITOS =
            "SELECT id_estudiante, estado = ? AS ocupa_cupo "
            + "FROM inscripcion WHERE id_curso = ?";

    private static final String REGISTRAR_INSCRIPCION =
            "INSERT INTO inscripcion (fecha_inscripcion, estado, id_estudiante, id_curso) "
            + "SELECT ?, ?, id_estudiante, ? FROM estudiante "
            + "WHERE id_estudiante = ? AND estado = ?";

    private static final ZoneId ZONA_CURSOS = ZoneId.of("America/Mexico_City");
    
    @Override
    public Optional<Inscripcion> obtenerInscripcionPorId(int idInscripcion) throws SQLException {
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
        }
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso) throws SQLException {
        String consulta = CONSULTAR_INSCRIPCIONES + " WHERE id_curso = ? ORDER BY id_inscripcion";
        return consultarInscripciones(consulta, idCurso);
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorEstudiante(int idEstudiante)
            throws SQLException {
        String consulta = CONSULTAR_INSCRIPCIONES + " WHERE id_estudiante = ? "
                + "ORDER BY fecha_inscripcion DESC, id_inscripcion DESC";
        return consultarInscripciones(consulta, idEstudiante);
    }

    @Override
    public int contarInscripcionesCursandoPorCurso(int idCurso) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return contarInscripcionesCursandoPorCurso(conexion, idCurso);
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
            LocalDate fechaInscripcion) throws SQLException {
        if (idCurso <= 0 || fechaInscripcion == null) {
            throw new IllegalArgumentException("Se requiere un curso y una fecha de inscripción.");
        }
        Set<Integer> seleccion = validarSeleccion(idsEstudiantes);

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                // El bloqueo serializa las asignaciones que usan este DAO para el mismo curso.
                int limite = obtenerLimiteConBloqueo(conexion, idCurso);
                validarCuposYDuplicados(conexion, idCurso, seleccion, limite);
                insertarInscripciones(conexion, idCurso, seleccion, fechaInscripcion);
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

    private List<Inscripcion> consultarInscripciones(String consulta, int identificador)
            throws SQLException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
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

    private int obtenerLimiteConBloqueo(Connection conexion, int idCurso) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(BLOQUEAR_CURSO_ACTIVO)) {
            sentencia.setInt(1, idCurso);
            sentencia.setString(2, Estado.ACTIVO.getValorBaseDatos());
            sentencia.setDate(3, Date.valueOf(LocalDate.now(ZONA_CURSOS)));

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalStateException("El curso no está disponible para inscripciones.");
                }
                return resultado.getInt("limite_estudiantes");
            }
        }
    }


    private void validarCuposYDuplicados(Connection conexion, int idCurso,
            Set<Integer> seleccion, int limite) throws SQLException {
        int cuposOcupados = 0;
        try (PreparedStatement sentencia = conexion.prepareStatement(CONSULTAR_INSCRITOS)) {
            sentencia.setString(1, CURSANDO);
            sentencia.setInt(2, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    int idEstudiante = resultado.getInt("id_estudiante");
                    if (seleccion.contains(idEstudiante)) {
                        throw new IllegalStateException("Ya está inscrito el estudiante con ID "
                                + idEstudiante + ".");
                    }
                    if (resultado.getBoolean("ocupa_cupo")) {
                        cuposOcupados++;
                    }
                }
            }
        }
        if (seleccion.size() > limite - cuposOcupados) {
            throw new IllegalStateException("El curso no tiene cupos suficientes.");
        }
    }

    private void insertarInscripciones(Connection conexion, int idCurso, Set<Integer> seleccion,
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