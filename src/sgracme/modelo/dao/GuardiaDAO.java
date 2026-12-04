package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.TreeMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.dto.GuardiaDTO;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a las tablas guardia y horario_guardia.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Ignacio Calixto León
 */
public class GuardiaDAO implements IGuardiaRepositorio {
    private static final Logger REGISTRADOR =
            Logger.getLogger(GuardiaDAO.class.getName());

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
    
    private static final String CONSULTAR_GUARDIA_POR_ID =
            "SELECT id_guardia, tipo, estado, fecha_inicio, fecha_fin "
            + "FROM guardia "
            + "WHERE id_guardia = ?";

    private static final String CONSULTAR_HORARIOS_POR_GUARDIA =
            "SELECT id_horario_guardia, dia_semana, hora_inicio, hora_fin, id_guardia "
            + "FROM horario_guardia "
            + "WHERE id_guardia = ? "
            + "ORDER BY dia_semana, hora_inicio";

    private static final String CONSULTAR_GUARDIAS_DUPLICADAS =
            "SELECT id_guardia "
            + "FROM guardia "
            + "WHERE tipo = ? "
            + "AND fecha_inicio = ? "
            + "AND fecha_fin = ? "
            + "AND estado = 'activo'";
    
    private static final String ACTUALIZAR_GUARDIA =
            "UPDATE guardia "
            + "SET tipo = ?, fecha_inicio = ?, fecha_fin = ? "
            + "WHERE id_guardia = ?";

    private static final String ACTUALIZAR_HORARIO_GUARDIA
            = "UPDATE horario_guardia "
            + "SET hora_inicio = ?, hora_fin = ? "
            + "WHERE id_horario_guardia = ? "
            + "AND id_guardia = ?";

    private static final String CONSULTAR_CANTIDAD_HORARIOS_POR_GUARDIA
            = "SELECT COUNT(*) "
            + "FROM horario_guardia "
            + "WHERE id_guardia = ?";

    private static final String CONSULTAR_HORARIO_POR_ID
            = "SELECT 1 "
            + "FROM horario_guardia "
            + "WHERE id_horario_guardia = ? "
            + "AND id_guardia = ? "
            + "LIMIT 1";

    private static final String CONSULTAR_ESTUDIANTES_ASIGNADOS
            = "SELECT 1 "
            + "FROM estudiante_guardia "
            + "WHERE id_guardia = ? "
            + "LIMIT 1";

    private static final String INACTIVAR_GUARDIA
            = "UPDATE guardia "
            + "SET estado = 'inactivo' "
            + "WHERE id_guardia = ? "
            + "AND estado = 'activo' "
            + "AND NOT EXISTS ("
            + "SELECT 1 FROM estudiante_guardia "
            + "WHERE estudiante_guardia.id_guardia = guardia.id_guardia"
            + ")";

    
    

 @Override
    public List<Guardia> obtenerGuardiasPorEstudiante(int idEstudiante)
            throws RuntimeException {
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
            return guardias;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar las guardias del estudiante",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public List<HorarioGuardia> obtenerHorariosPorEstudiante(int idEstudiante)
            throws RuntimeException {
        List<HorarioGuardia> horarios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_HORARIOS_DEL_ESTUDIANTE)) {
            sentencia.setInt(1, idEstudiante);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(new HorarioGuardia(
                            resultado.getInt("id_horario_guardia"),
                            DiaSemana.obtenerPorValorBaseDatos(
                                    resultado.getString("dia_semana")),
                            resultado.getObject("hora_inicio", LocalTime.class),
                            resultado.getObject("hora_fin", LocalTime.class),
                            resultado.getInt("id_guardia")
                    ));
                }
            }
            return horarios;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar los horarios del estudiante",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }
      
    @Override
    public GuardiaDTO consultarGuardia(int idGuardia) throws SQLException {
        
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentenciaConsultarGuardia =
                conexion.prepareStatement(CONSULTAR_GUARDIA_POR_ID)) {

            sentenciaConsultarGuardia.setInt(1, idGuardia);

            try (ResultSet resultado = sentenciaConsultarGuardia.executeQuery()) {
                if (resultado.next()) {
                    Guardia guardia = new Guardia(
                            resultado.getInt("id_guardia"),
                            resultado.getString("tipo"),
                            Estado.obtenerPorValorBaseDatos(
                                    resultado.getString("estado")),
                            resultado.getObject("fecha_inicio", LocalDate.class),
                            resultado.getObject("fecha_fin", LocalDate.class)
                    );
                    
                    List<HorarioGuardia> horarios;
                    horarios = consultarHorariosPorGuardia(conexion, idGuardia);
                    
                    if(horarios.isEmpty()){
                        return null;
                    } else {
                        return new GuardiaDTO(guardia, horarios);
                    }
                }
                
                return null;
            }       
        }   
    }
    
    @Override
    public boolean isGuardiaDuplicada(GuardiaDTO guardiaDTO) throws SQLException {

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return existeGuardiaDuplicada(conexion, guardiaDTO, true);
        }
    }

    private boolean existeGuardiaDuplicada(Connection conexion, GuardiaDTO guardiaDTO,
            boolean excluirGuardiaActual) throws SQLException {
        Guardia guardia = guardiaDTO.getGuardia();
        Set<String> horariosSolicitados = clavesHorarios(guardiaDTO.getHorarios());
        String consulta = CONSULTAR_GUARDIAS_DUPLICADAS;
        if (excluirGuardiaActual) {
            consulta += " AND id_guardia <> ?";
        }

        try (PreparedStatement sentenciaConsultarGuardiasDuplicadas =
                conexion.prepareStatement(consulta)) {
            sentenciaConsultarGuardiasDuplicadas.setString(1, guardia.getTipo().trim());
            sentenciaConsultarGuardiasDuplicadas.setObject(2, guardia.getFechaInicio());
            sentenciaConsultarGuardiasDuplicadas.setObject(3, guardia.getFechaFin());
            if (excluirGuardiaActual) {
                sentenciaConsultarGuardiasDuplicadas.setInt(4, guardia.getIdGuardia());
            }

            try (ResultSet resultado = sentenciaConsultarGuardiasDuplicadas.executeQuery()) {
                while (resultado.next()) {

                    int idGuardiaExistente = resultado.getInt("id_guardia");

                    List<HorarioGuardia> horariosExistentes;
                    horariosExistentes = consultarHorariosPorGuardia(
                            conexion, idGuardiaExistente);

                    if (horariosSolicitados.equals(clavesHorarios(horariosExistentes))) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }

    private Set<String> clavesHorarios(List<HorarioGuardia> horarios) {
        Set<String> claves = new HashSet<>();
        for (HorarioGuardia horario : horarios) {
            claves.add(horario.getDiaSemana().name() + "|" + horario.getHoraInicio()
                    + "|" + horario.getHoraFin());
        }
        return claves;
    }

    @Override
    public int actualizarGuardia(GuardiaDTO guardiaDTO) throws SQLException {

        Guardia guardia = guardiaDTO.getGuardia();

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                int cantidadHorariosRegistrados;

                try (PreparedStatement sentenciaConsultarCantidad =
                        conexion.prepareStatement(CONSULTAR_CANTIDAD_HORARIOS_POR_GUARDIA)) {

                    sentenciaConsultarCantidad.setInt(1, guardia.getIdGuardia());

                    try (ResultSet resultado = sentenciaConsultarCantidad.executeQuery()) {
                        resultado.next();
                        cantidadHorariosRegistrados = resultado.getInt(1);
                    }
                }

                if (cantidadHorariosRegistrados != guardiaDTO.getHorarios().size()) {
                    conexion.rollback();
                    return 0;
                }

                boolean guardiaExiste;

                try (PreparedStatement sentenciaConsultarGuardia
                        = conexion.prepareStatement(CONSULTAR_GUARDIA_POR_ID)) {

                    sentenciaConsultarGuardia.setInt(1, guardia.getIdGuardia());

                    try (ResultSet resultado = sentenciaConsultarGuardia.executeQuery()) {
                        guardiaExiste = resultado.next();
                    }
                }

                if (!guardiaExiste) {
                    conexion.rollback();
                    return 0;
                }

                try (PreparedStatement sentenciaActualizarGuardia
                        = conexion.prepareStatement(ACTUALIZAR_GUARDIA)) {

                    sentenciaActualizarGuardia.setString(1, guardia.getTipo());
                    sentenciaActualizarGuardia.setObject(2, guardia.getFechaInicio());
                    sentenciaActualizarGuardia.setObject(3, guardia.getFechaFin());
                    sentenciaActualizarGuardia.setInt(4, guardia.getIdGuardia());

                    sentenciaActualizarGuardia.executeUpdate();
                }

                Set<Integer> identificadoresHorarios = new HashSet<>();

                try (PreparedStatement sentenciaConsultarHorario =
                        conexion.prepareStatement(CONSULTAR_HORARIO_POR_ID);
                        PreparedStatement sentenciaActualizarHorario =
                        conexion.prepareStatement(ACTUALIZAR_HORARIO_GUARDIA)) {

                    for (HorarioGuardia horario : guardiaDTO.getHorarios()) {

                        if (!identificadoresHorarios.add(horario.getIdHorarioGuardia())) {
                            conexion.rollback();
                            return 0;
                        }

                        sentenciaConsultarHorario.setInt(
                                1, horario.getIdHorarioGuardia());

                        sentenciaConsultarHorario.setInt(
                                2, guardia.getIdGuardia());

                        try (ResultSet resultado = sentenciaConsultarHorario.executeQuery()) {

                            if (!resultado.next()) {
                                conexion.rollback();
                                return 0;
                            }
                        }

                        sentenciaActualizarHorario.setTime(
                                1, Time.valueOf(horario.getHoraInicio()));

                        sentenciaActualizarHorario.setTime(
                                2, Time.valueOf(horario.getHoraFin()));

                        sentenciaActualizarHorario.setInt(
                                3, horario.getIdHorarioGuardia());

                        sentenciaActualizarHorario.setInt(
                                4, guardia.getIdGuardia());

                        sentenciaActualizarHorario.executeUpdate();
                    }
                }

                conexion.commit();
                return 1;

            } catch (SQLException excepcionSQL) {

                try {
                    conexion.rollback();
                } catch (SQLException excepcionRollback) {
                    excepcionSQL.addSuppressed(excepcionRollback);
                }
                REGISTRADOR.log(
                        Level.SEVERE,
                        "Error al actualizar la guardia o su horario",
                        excepcionSQL
                );

                throw excepcionSQL;
            }
        }
    }
    
    @Override
    public boolean hasEstudiantesAsignados(int idGuardia) throws SQLException {

        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentenciaConsultarEstudiantesAsignados
                = conexion.prepareStatement(CONSULTAR_ESTUDIANTES_ASIGNADOS)) {

            sentenciaConsultarEstudiantesAsignados.setInt(1, idGuardia);

            try (ResultSet resultado = sentenciaConsultarEstudiantesAsignados.executeQuery()) {
                return resultado.next();
            }
        }
    }
    
    @Override
    public int inactivarGuardia(int idGuardia) throws SQLException {

        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentenciaInactivarGuardia
                = conexion.prepareStatement(INACTIVAR_GUARDIA)) {

            sentenciaInactivarGuardia.setInt(1, idGuardia);

            return sentenciaInactivarGuardia.executeUpdate();
        }
    }
    
    private List<HorarioGuardia> consultarHorariosPorGuardia(
            Connection conexion, int idGuardia) throws SQLException {

        List<HorarioGuardia> horarios = new ArrayList<>();

        try (PreparedStatement sentenciaConsultarHorariosPorGuardia =
                conexion.prepareStatement(CONSULTAR_HORARIOS_POR_GUARDIA)) {

            sentenciaConsultarHorariosPorGuardia.setInt(1, idGuardia);

            try (ResultSet resultado = sentenciaConsultarHorariosPorGuardia.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(new HorarioGuardia(
                            resultado.getInt("id_horario_guardia"),
                            DiaSemana.obtenerPorValorBaseDatos(
                                    resultado.getString("dia_semana")),
                            resultado.getObject("hora_inicio", LocalTime.class),
                            resultado.getObject("hora_fin", LocalTime.class),
                            resultado.getInt("id_guardia")
                    ));
                }
            }
        }

        return horarios;
    }

    @Override
    public int registrarGuardia(GuardiaDTO guardiaDTO) throws SQLException {
        validarAlta(guardiaDTO);
        Guardia guardia = guardiaDTO.getGuardia();
        List<HorarioGuardia> horarios = guardiaDTO.getHorarios();

        String insertarGuardia = "INSERT INTO guardia (tipo, estado, fecha_inicio, fecha_fin) "
                + "VALUES (?, ?, ?, ?)";
        String insertarHorario = "INSERT INTO horario_guardia "
                + "(dia_semana, hora_inicio, hora_fin, id_guardia) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                if (existeGuardiaDuplicada(conexion, guardiaDTO, false)) {
                    throw new IllegalArgumentException("Ya existe una guardia activa con esos datos y horarios.");
                }
                try (PreparedStatement sentenciaGuardia = conexion.prepareStatement(
                            insertarGuardia, Statement.RETURN_GENERATED_KEYS);
                        PreparedStatement sentenciaHorario =
                                conexion.prepareStatement(insertarHorario)) {
                    sentenciaGuardia.setString(1, guardia.getTipo().trim());
                    sentenciaGuardia.setString(2, Estado.ACTIVO.getValorBaseDatos());
                    sentenciaGuardia.setObject(3, guardia.getFechaInicio());
                    sentenciaGuardia.setObject(4, guardia.getFechaFin());

                    if (sentenciaGuardia.executeUpdate() != 1) {
                        throw new SQLException("No se pudo registrar la guardia.");
                    }

                    int idGuardia;
                    try (ResultSet claves = sentenciaGuardia.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("No se obtuvo el identificador de la guardia.");
                        }
                        idGuardia = claves.getInt(1);
                    }

                    for (HorarioGuardia horario : horarios) {
                        sentenciaHorario.setString(1, horario.getDiaSemana().getValorBaseDatos());
                        sentenciaHorario.setString(2, horario.getHoraInicio().format(DateTimeFormatter.ISO_LOCAL_TIME));
                        sentenciaHorario.setString(3, horario.getHoraFin().format(DateTimeFormatter.ISO_LOCAL_TIME));
                        sentenciaHorario.setInt(4, idGuardia);

                        if (sentenciaHorario.executeUpdate() != 1) {
                            throw new SQLException("No se pudo registrar un horario de la guardia.");
                        }
                    }
                }
                conexion.commit();
                return 1;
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

    private void validarAlta(GuardiaDTO datos) {
        if (datos == null || datos.getGuardia() == null) {
            throw new IllegalArgumentException("Faltan los datos de la guardia.");
        }
        Guardia guardia = datos.getGuardia();
        String tipo = guardia.getTipo() == null ? "" : guardia.getTipo().trim();
        if (tipo.isEmpty() || tipo.codePointCount(0, tipo.length()) > 255) {
            throw new IllegalArgumentException("El tipo debe tener entre 1 y 255 caracteres.");
        }
        LocalDate inicio = guardia.getFechaInicio();
        LocalDate fin = guardia.getFechaFin();
        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new IllegalArgumentException("El periodo de la guardia es inválido.");
        }
        if (datos.getHorarios() == null || datos.getHorarios().isEmpty()) {
            throw new IllegalArgumentException("La guardia requiere al menos un horario.");
        }

        Map<LocalDateTime, LocalDateTime> turnos = new TreeMap<>();
        long diasPeriodo = ChronoUnit.DAYS.between(inicio, fin);
        for (HorarioGuardia horario : datos.getHorarios()) {
            if (horario == null || horario.getDiaSemana() == null
                    || horario.getHoraInicio() == null || horario.getHoraFin() == null) {
                throw new IllegalArgumentException("Completa el día y las horas de cada horario.");
            }
            LocalTime entrada = horario.getHoraInicio();
            LocalTime salida = horario.getHoraFin();
            if (entrada.equals(salida) || entrada.getNano() != 0 || salida.getNano() != 0) {
                throw new IllegalArgumentException("Indica horas distintas con precisión de segundos.");
            }
            // DiaSemana está ordenado de lunes a domingo, igual que DayOfWeek.
            int dia = horario.getDiaSemana().ordinal() + 1;
            int primerDia = Math.floorMod(dia - inicio.getDayOfWeek().getValue(), 7);
            boolean nocturno = salida.isBefore(entrada);
            if (primerDia > diasPeriodo || (nocturno && dia == fin.getDayOfWeek().getValue())) {
                throw new IllegalArgumentException("El turno completo debe quedar dentro del periodo.");
            }

            // Ocho días cubren el patrón semanal y el cruce de su última noche.
            for (int offset = primerDia; offset <= Math.min(7L, diasPeriodo); offset += 7) {
                LocalDate fecha = inicio.plusDays(offset);
                LocalDate fechaSalida = nocturno ? fecha.plusDays(1) : fecha;
                if (turnos.put(fecha.atTime(entrada), fechaSalida.atTime(salida)) != null) {
                    throw new IllegalArgumentException("Dos horarios comienzan al mismo tiempo.");
                }
            }
        }
        LocalDateTime salidaAnterior = null;
        for (Map.Entry<LocalDateTime, LocalDateTime> turno : turnos.entrySet()) {
            if (salidaAnterior != null && turno.getKey().isBefore(salidaAnterior)) {
                throw new IllegalArgumentException("Dos horarios de la guardia se traslapan.");
            }
            salidaAnterior = turno.getValue();
        }
    }
}
