package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla curso.
 *
 * @author Alejandro González Lara
 */
public class CursoDAO implements ICursoRepositorio {
    
    private static final ZoneId ZONA_CURSOS = ZoneId.of("America/Mexico_City");

    private static final String CONSULTAR_CURSOS = 
            "SELECT id_curso, codigo, nombre, descripcion, creditos, limite_estudiantes, " +
            "fecha_inicio, capacitador, fecha_fin, estado " +
            "FROM curso";

    private static final String ORDENAR_CURSOS = " ORDER BY nombre, id_curso";

    private static final String REGISTRAR_CURSO =
            "INSERT INTO curso (nombre, descripcion, creditos, limite_estudiantes, " +
            "fecha_inicio, capacitador, fecha_fin, codigo, estado) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String EDITAR_CURSO =
            "UPDATE curso " +
            "SET nombre = ?, descripcion = ?, creditos = ?, limite_estudiantes = ?, " +
            "fecha_inicio = ?, capacitador = ?, fecha_fin = ? " +
            "WHERE id_curso = ?";

    private static final String BLOQUEAR_CURSO_ACTIVO =
            CONSULTAR_CURSOS + " WHERE id_curso = ? AND estado = ? FOR UPDATE";
    
    private static final String CONCLUIR_CURSO =
            "UPDATE curso " +
            "SET estado = 'inactivo' " +
            "WHERE id_curso = ? AND estado = 'activo' AND fecha_fin < ? ";

    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final HorarioCursoDAO horarioCursoDAO = new HorarioCursoDAO();

    @Override
    public List<Curso> obtenerCursos() throws SQLException {
         String consulta = CONSULTAR_CURSOS + ORDENAR_CURSOS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            return leerCursos(sentencia);
        }
    }

    @Override
    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException {
        String consulta = CONSULTAR_CURSOS + " WHERE LOCATE(?, nombre) > 0" + ORDENAR_CURSOS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, nombre);
            return leerCursos(sentencia);
        }
    }

    @Override
    public Optional<Curso> obtenerCursoPorId(int idCurso) throws SQLException {
        String consulta = CONSULTAR_CURSOS + " WHERE id_curso = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(convertirCurso(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public int registrarCursoConHorarios(Curso curso, List<HorarioCurso> horarios)
            throws SQLException {
        Map<DiaSemana, HorarioCurso> horariosPorDia = validarCursoYHorarios(curso, horarios);
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idCurso = registrarCurso(conexion, curso);
                for (HorarioCurso horario : horariosPorDia.values()) {
                    horarioCursoDAO.registrarHorario(conexion, idCurso, horario);
                }
                conexion.commit();
                return idCurso;
            } catch (SQLException | RuntimeException excepcion) {
                revertirTransaccion(conexion, excepcion);
                throw excepcion;
            }
        }
    }

    private int registrarCurso(Connection conexion, Curso curso) throws SQLException {
        String codigo = generarCodigo(conexion);
        try (PreparedStatement sentencia = conexion.prepareStatement(REGISTRAR_CURSO,
                Statement.RETURN_GENERATED_KEYS)) {
            asignarDatosEditables(sentencia, curso);
            sentencia.setString(8, codigo);
            sentencia.setString(9, Estado.ACTIVO.getValorBaseDatos());
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el curso.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("No se obtuvo el identificador del curso registrado.");
                }
                return claves.getInt(1);
            }
        }
    }

    private String generarCodigo(Connection conexion) throws SQLException {
        try (PreparedStatement incrementar = conexion.prepareStatement(
                "UPDATE secuencia_codigo_curso SET ultimo = ultimo + 1 WHERE id = 1 AND ultimo < 999")) {
            if (incrementar.executeUpdate() != 1) {
                throw new SQLException("No se pudo asignar el código. Revisa la secuencia y el límite CU999.");
            }
        }
        try (PreparedStatement consulta = conexion.prepareStatement(
                "SELECT ultimo FROM secuencia_codigo_curso WHERE id = 1");
                ResultSet resultado = consulta.executeQuery()) {
            if (!resultado.next()) {
                throw new SQLException("No se pudo leer la secuencia de cursos.");
            }
            return String.format(Locale.ROOT, "CU%03d", resultado.getLong("ultimo"));
        }
    }

    @Override
    public boolean editarCursoConHorarios(Curso curso, List<HorarioCurso> horarios)
            throws SQLException {
        Map<DiaSemana, HorarioCurso> horariosPorDia = validarCursoYHorarios(curso, horarios);
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                Optional<Curso> anterior = bloquearCursoActivo(conexion, curso.getIdCurso());
                if (!anterior.isPresent()) {
                    conexion.rollback();
                    return false;
                }

                List<HorarioCurso> guardados =
                        horarioCursoDAO.obtenerHorariosPorCurso(conexion, curso.getIdCurso());
                validarEdicion(anterior.get(), curso, guardados, horariosPorDia);
                if (curso.getLimiteEstudiantes() < anterior.get().getLimiteEstudiantes()) {
                    validarCupo(conexion, curso);
                }
                editarCurso(conexion, curso);
                horarioCursoDAO.sincronizarHorarios(conexion, curso.getIdCurso(), guardados,
                        horariosPorDia);
                conexion.commit();
                return true;
            } catch (SQLException | RuntimeException excepcion) {
                revertirTransaccion(conexion, excepcion);
                throw excepcion;
            }
        }
    }

    private boolean editarCurso(Connection conexion, Curso curso) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(EDITAR_CURSO)) {
            asignarDatosEditables(sentencia, curso);
            sentencia.setInt(8, curso.getIdCurso());
            return sentencia.executeUpdate() == 1;
        }
    }

    @Override
    public boolean concluirCurso(int idCurso, LocalDate fechaActual) throws SQLException {
        if (fechaActual == null || fechaActual.isAfter(LocalDate.now(ZONA_CURSOS))) {
            throw new IllegalArgumentException("La fecha de conclusión no puede ser futura.");
        }
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(CONCLUIR_CURSO)) {
                sentencia.setInt(1, idCurso);
                sentencia.setObject(2, fechaActual, Types.DATE);
                if (sentencia.executeUpdate() != 1) {
                    conexion.rollback();
                    return false;
                }
                inscripcionDAO.concluirInscripciones(conexion, idCurso);
                conexion.commit();
                return true;
            } catch (SQLException | RuntimeException excepcion) {
                revertirTransaccion(conexion, excepcion);
                throw excepcion;
            }
        }
    }

    private Optional<Curso> bloquearCursoActivo(Connection conexion, int idCurso) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(BLOQUEAR_CURSO_ACTIVO)) {
            sentencia.setInt(1, idCurso);
            sentencia.setString(2, Estado.ACTIVO.getValorBaseDatos());
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(convertirCurso(resultado)) : Optional.empty();
            }
        }
    }

    private void validarEdicion(Curso anterior, Curso nuevo, List<HorarioCurso> guardados,
            Map<DiaSemana, HorarioCurso> seleccionados) {
        LocalDateTime ahora = LocalDateTime.now(ZONA_CURSOS);
        boolean iniciado = anterior.getFechaInicio() != null && guardados.stream().anyMatch(horario ->
                !primeraFecha(anterior.getFechaInicio(), horario.getDiaSemana())
                        .atTime(horario.getHoraInicio()).isAfter(ahora));
        if (!iniciado) {
            return;
        }
        if (!anterior.getFechaInicio().equals(nuevo.getFechaInicio())
                || !anterior.getFechaFin().equals(nuevo.getFechaFin())
                || anterior.getLimiteEstudiantes() != nuevo.getLimiteEstudiantes()
                || guardados.size() != seleccionados.size()) {
            throw new IllegalStateException("El curso ya inició. Su calendario y cupo están cerrados.");
        }
        for (HorarioCurso guardado : guardados) {
            HorarioCurso seleccionado = seleccionados.get(guardado.getDiaSemana());
            if (seleccionado == null
                    || !guardado.getHoraInicio().equals(seleccionado.getHoraInicio())
                    || !guardado.getHoraFin().equals(seleccionado.getHoraFin())) {
                throw new IllegalStateException("El curso ya inició. Su horario está cerrado.");
            }
        }
    }

    private void validarCupo(Connection conexion, Curso curso) throws SQLException {
        int ocupados = inscripcionDAO.contarInscripcionesCursandoPorCurso(conexion, curso.getIdCurso());
        if (curso.getLimiteEstudiantes() < ocupados) {
            throw new IllegalStateException("El cupo es menor que la cantidad de inscritos.");
        }
    }

    private Map<DiaSemana, HorarioCurso> validarCursoYHorarios(Curso curso,
            List<HorarioCurso> horarios) {
        if (curso == null) {
            throw new IllegalArgumentException("Faltan los datos del curso.");
        }
        validarTexto(curso.getNombre(), 200, "nombre");
        validarTexto(curso.getDescripcion(), 255, "descripción");
        validarTexto(curso.getCapacitador(), 255, "capacitador");
        if (curso.getCreditos() < 0 || curso.getLimiteEstudiantes() < 1) {
            throw new IllegalArgumentException("Revisa los créditos y el límite de estudiantes.");
        }
        if (curso.getFechaInicio() == null || curso.getFechaFin() == null
                || curso.getFechaFin().isBefore(curso.getFechaInicio())) {
            throw new IllegalArgumentException("Revisa las fechas del curso.");
        }
        if (horarios == null || horarios.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un día para el curso.");
        }

        Map<DiaSemana, HorarioCurso> horariosPorDia = new EnumMap<>(DiaSemana.class);
        for (HorarioCurso horario : horarios) {
            if (horario == null || horario.getDiaSemana() == null
                    || horario.getHoraInicio() == null || horario.getHoraFin() == null) {
                throw new IllegalArgumentException("Cada horario requiere un día y ambas horas.");
            }
            if (!horario.getHoraFin().isAfter(horario.getHoraInicio())) {
                throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio.");
            }
            if (horario.getHoraInicio().getNano() != 0 || horario.getHoraFin().getNano() != 0) {
                throw new IllegalArgumentException("Las horas deben tener precisión de segundos.");
            }
            if (primeraFecha(curso.getFechaInicio(), horario.getDiaSemana())
                    .isAfter(curso.getFechaFin())) {
                throw new IllegalArgumentException("El día seleccionado queda fuera del periodo.");
            }
            if (horariosPorDia.put(horario.getDiaSemana(), horario) != null) {
                throw new IllegalArgumentException("Cada día del curso solo puede aparecer una vez.");
            }
        }
        return horariosPorDia;
    }

    private void validarTexto(String texto, int longitudMaxima, String campo) {
        if (texto == null || texto.trim().isEmpty()
                || texto.codePointCount(0, texto.length()) > longitudMaxima) {
            throw new IllegalArgumentException("Revisa el campo " + campo + ".");
        }
    }

    private LocalDate primeraFecha(LocalDate inicio, DiaSemana dia) {
        // DiaSemana está ordenado de lunes a domingo, igual que DayOfWeek.
        return inicio.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(dia.ordinal() + 1)));
    }

    private void revertirTransaccion(Connection conexion, Exception excepcion) {
        try {
            conexion.rollback();
        } catch (SQLException excepcionReversion) {
            excepcion.addSuppressed(excepcionReversion);
        }
    }
    
    private List<Curso> leerCursos(PreparedStatement sentencia) throws SQLException {
        List<Curso> cursos = new ArrayList<>();
        try (ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                cursos.add(convertirCurso(resultado));
            }
        }
        return cursos;
    }
    
    private Curso convertirCurso(ResultSet resultado) throws SQLException {
        Estado estado;
            try {
                estado = Estado.obtenerPorValorBaseDatos(resultado.getString("estado"));
            } catch (IllegalArgumentException excepcion) {
                throw new SQLException("El curso tiene un estado no reconocido.", excepcion);
            }

        return new Curso(
                resultado.getInt("id_curso"),
                resultado.getString("codigo"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"),
                resultado.getInt("creditos"),
                resultado.getInt("limite_estudiantes"),
                resultado.getObject("fecha_inicio", LocalDate.class),
                resultado.getString("capacitador"),
                resultado.getObject("fecha_fin", LocalDate.class),
                estado
        );
    }

    private void asignarDatosEditables(PreparedStatement sentencia, Curso curso)
            throws SQLException {
        sentencia.setString(1, curso.getNombre());
        sentencia.setString(2, curso.getDescripcion());
        sentencia.setInt(3, curso.getCreditos());
        sentencia.setInt(4, curso.getLimiteEstudiantes());
        sentencia.setObject(5, curso.getFechaInicio(), Types.DATE);
        sentencia.setString(6, curso.getCapacitador());
        sentencia.setObject(7, curso.getFechaFin(), Types.DATE);
    }
}
