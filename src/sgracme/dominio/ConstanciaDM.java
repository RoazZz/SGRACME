package sgracme.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.contrato.IAsistenciaRepositorio;
import sgracme.dominio.contrato.IConstanciaRepositorio;
import sgracme.dominio.contrato.IConstanciaRepositorio.DatosConstancia;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.contrato.IHorarioCursoRepositorio;
import sgracme.dominio.contrato.IInscripcionRepositorio;
import sgracme.dominio.dto.AsistenciaSesionDTO;
import sgracme.dominio.dto.DetalleConstanciaDTO;
import sgracme.dominio.dto.InscripcionEstudianteDTO;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Asistencia;
import sgracme.dominio.pojo.Constancia;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.dominio.pojo.Inscripcion;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.SesionUsuario;
import sgracme.utilidad.Sesion;

/**
 * Aplica las reglas de negocio para generar y validar constancias de curso.
 *
 * @author Alejandro González Lara
 */
public class ConstanciaDM {

    private static final String CONCLUIDO = "concluido";
    private static final String PENDIENTE = "pendiente";
    private static final String VALIDADA = "validada";
    private static final String NO_VALIDADA = "no validada";
    private static final String COINCIDE = "Coincide";
    private static final String NO_COINCIDE = "No coincide";
    private static final String REGISTRO_INCOMPLETO = "Registro incompleto";
    private static final String SIN_REGISTRO = "Sin registro";

    private final IConstanciaRepositorio constanciaRepositorio;
    private final ICursoRepositorio cursoRepositorio;
    private final IInscripcionRepositorio inscripcionRepositorio;
    private final IEstudianteRepositorio estudianteRepositorio;
    private final IHorarioCursoRepositorio horarioCursoRepositorio;
    private final IAsistenciaRepositorio asistenciaRepositorio;

    public ConstanciaDM(IConstanciaRepositorio constanciaRepositorio,
            ICursoRepositorio cursoRepositorio, IInscripcionRepositorio inscripcionRepositorio,
            IEstudianteRepositorio estudianteRepositorio,
            IHorarioCursoRepositorio horarioCursoRepositorio,
            IAsistenciaRepositorio asistenciaRepositorio) {
        this.constanciaRepositorio = constanciaRepositorio;
        this.cursoRepositorio = cursoRepositorio;
        this.inscripcionRepositorio = inscripcionRepositorio;
        this.estudianteRepositorio = estudianteRepositorio;
        this.horarioCursoRepositorio = horarioCursoRepositorio;
        this.asistenciaRepositorio = asistenciaRepositorio;
    }

    public List<Curso> obtenerCursosConcluidos() throws RuntimeException {
        List<Curso> cursosConcluidos = new ArrayList<>();
        for (Curso curso : cursoRepositorio.obtenerCursos()) {
            if (curso.getEstado() == Estado.INACTIVO) {
                cursosConcluidos.add(curso);
            }
        }
        return cursosConcluidos;
    }

    public List<InscripcionEstudianteDTO> obtenerInscripcionesParaConstancia(int idCurso)
            throws RuntimeException {
        obtenerCursoConcluido(idCurso);
        List<InscripcionEstudianteDTO> inscripciones = new ArrayList<>();
        for (Inscripcion inscripcion : inscripcionRepositorio.obtenerInscripcionesPorCurso(idCurso)) {
            if (CONCLUIDO.equals(inscripcion.getEstado())) {
                inscripciones.add(obtenerDatosInscripcion(inscripcion));
            }
        }
        return inscripciones;
    }

    public DetalleConstanciaDTO obtenerDetalleParaGeneracion(int idInscripcion)
            throws RuntimeException {
        return obtenerDetallePorInscripcion(idInscripcion);
    }

    public boolean generarConstancia(int idInscripcion) throws RuntimeException {
        Inscripcion inscripcion = obtenerInscripcion(idInscripcion);
        obtenerCursoConcluido(inscripcion.getIdCurso());
        verificarInscripcionConcluida(inscripcion);

        Optional<Constancia> existente =
                constanciaRepositorio.obtenerConstanciaPorInscripcion(idInscripcion);
        if (existente.isPresent()) {
            throw new IllegalStateException("Ya existe una constancia para esta inscripción "
                    + "con estado: " + existente.get().getEstadoValidacion());
        }

        Constancia constancia = new Constancia(PENDIENTE, 0, idInscripcion);
        return constanciaRepositorio.registrarConstancia(constancia);
    }

    public List<DatosConstancia> obtenerConstanciasPendientes() throws RuntimeException {
        verificarCoordinador();
        return constanciaRepositorio.obtenerConstanciasPendientes();
    }

    public List<DatosConstancia> buscarConstanciasPendientes(String criterio)
            throws RuntimeException {
        verificarCoordinador();
        String criterioLimpio = criterio == null ? "" : criterio.trim();
        if (criterioLimpio.isEmpty()) {
            return constanciaRepositorio.obtenerConstanciasPendientes();
        }
        return constanciaRepositorio.buscarConstanciasPendientes(criterioLimpio);
    }

    public DetalleConstanciaDTO obtenerDetalleParaValidacion(int idConstancia)
            throws RuntimeException {
        verificarCoordinador();
        Constancia constancia = obtenerConstanciaPendiente(idConstancia);
        return obtenerDetallePorInscripcion(constancia.getIdInscripcion());
    }

    public boolean validarConstancia(int idConstancia, boolean validada)
            throws RuntimeException {
        verificarCoordinador();

        Constancia constancia = obtenerConstanciaPendiente(idConstancia);
        Inscripcion inscripcion = obtenerInscripcion(constancia.getIdInscripcion());

        obtenerCursoConcluido(inscripcion.getIdCurso());
        verificarInscripcionConcluida(inscripcion);

        String estadoValidacion = validada ? VALIDADA : NO_VALIDADA;
        return constanciaRepositorio.registrarValidacion(idConstancia, estadoValidacion);
    }

    private void verificarCoordinador() {
        SesionUsuario usuario = Sesion.getUsuarioAutenticado();
        if (usuario == null || !usuario.isActivo() || usuario.getIdPersonal() == null
                || !Rol.NOMBRE_COORDINADOR.equals(usuario.getNombreRol())) {
            throw new IllegalStateException(
                    "Solo el coordinador activo puede validar constancias.");
        }
    }

    private Constancia obtenerConstanciaPendiente(int idConstancia) {
        if (idConstancia <= 0) {
            throw new IllegalArgumentException("El ID de la constancia debe ser válido.");
        }
        return constanciaRepositorio.obtenerDetalleConstanciaPendiente(idConstancia)
                .orElseThrow(() -> new IllegalStateException(
                        "La constancia seleccionada no existe o ya no está pendiente."))
                .getConstancia();
    }

    private DetalleConstanciaDTO obtenerDetallePorInscripcion(int idInscripcion) {
        Inscripcion inscripcion = obtenerInscripcion(idInscripcion);
        Curso curso = obtenerCursoConcluido(inscripcion.getIdCurso());
        verificarInscripcionConcluida(inscripcion);
        InscripcionEstudianteDTO datosInscripcion = obtenerDatosInscripcion(inscripcion);
        List<AsistenciaSesionDTO> sesiones = calcularCruceAsistencia(curso,
                inscripcion.getIdEstudiante());
        return new DetalleConstanciaDTO(datosInscripcion, curso, sesiones);
    }

    private Curso obtenerCursoConcluido(int idCurso) {
        if (idCurso <= 0) {
            throw new IllegalArgumentException("El ID del curso debe ser válido.");
        }
        Curso curso = cursoRepositorio.obtenerCursoPorId(idCurso).orElseThrow(
                () -> new IllegalStateException("El curso seleccionado no existe."));
        if (curso.getEstado() != Estado.INACTIVO) {
            throw new IllegalStateException("El curso seleccionado no ha concluido.");
        }
        return curso;
    }

    private Inscripcion obtenerInscripcion(int idInscripcion) {
        if (idInscripcion <= 0) {
            throw new IllegalArgumentException("El ID de la inscripción debe ser válido.");
        }
        return inscripcionRepositorio.obtenerInscripcionPorId(idInscripcion).orElseThrow(
                () -> new IllegalStateException("La inscripción seleccionada no existe."));
    }

    private void verificarInscripcionConcluida(Inscripcion inscripcion) {
        if (!CONCLUIDO.equals(inscripcion.getEstado())) {
            throw new IllegalStateException("La inscripción seleccionada no ha concluido.");
        }
    }

    private InscripcionEstudianteDTO obtenerDatosInscripcion(Inscripcion inscripcion) {
        Estudiante estudiante =
                estudianteRepositorio.obtenerEstudiantePorId(inscripcion.getIdEstudiante())
                        .orElseThrow(() -> new IllegalStateException(
                                "El estudiante asociado a la inscripción no existe."));
        return new InscripcionEstudianteDTO(inscripcion, estudiante);
    }

    private List<AsistenciaSesionDTO> calcularCruceAsistencia(Curso curso, int idEstudiante) {
        LocalDate fechaInicio = curso.getFechaInicio();
        LocalDate fechaFin = curso.getFechaFin();
        if (fechaInicio == null || fechaFin == null || fechaFin.isBefore(fechaInicio)) {
            throw new IllegalStateException("El periodo del curso no es válido.");
        }

        List<HorarioCurso> horarios =
                horarioCursoRepositorio.obtenerHorariosPorCurso(curso.getIdCurso());
        List<AsistenciaSesionDTO> sesiones = new ArrayList<>();
        for (LocalDate fecha = fechaInicio; !fecha.isAfter(fechaFin); fecha = fecha.plusDays(1)) {
            DiaSemana dia = DiaSemana.values()[fecha.getDayOfWeek().getValue() - 1];
            for (HorarioCurso horario : horarios) {
                if (horario.getDiaSemana() == dia) {
                    List<Asistencia> asistencias =
                            asistenciaRepositorio.obtenerAsistenciasPorEstudianteYFecha(
                                    idEstudiante, fecha);
                    sesiones.add(cruzarSesion(fecha, horario, asistencias));
                }
            }
        }
        return sesiones;
    }

    private AsistenciaSesionDTO cruzarSesion(LocalDate fecha, HorarioCurso horario,
            List<Asistencia> asistencias) {
        LocalTime entrada = null;
        LocalTime salida = null;
        for (Asistencia asistencia : asistencias) {
            if (entrada == null && asistencia.isEntrada()) {
                entrada = asistencia.getHora();
            }
            if (salida == null && asistencia.isSalida()) {
                salida = asistencia.getHora();
            }
        }

        String resultado;
        if (entrada == null && salida == null) {
            resultado = SIN_REGISTRO;
        } else if (entrada == null || salida == null) {
            resultado = REGISTRO_INCOMPLETO;
        } else if (!entrada.isAfter(horario.getHoraInicio())
                && !salida.isBefore(horario.getHoraFin())) {
            resultado = COINCIDE;
        } else {
            resultado = NO_COINCIDE;
        }

        return new AsistenciaSesionDTO(fecha, horario.getHoraInicio(), horario.getHoraFin(),
                entrada, salida, resultado);
    }
}
