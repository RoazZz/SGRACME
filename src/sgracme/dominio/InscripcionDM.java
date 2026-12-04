package sgracme.dominio;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.contrato.IInscripcionRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Inscripcion;

/**
 * Aplica las reglas de negocio para asignar estudiantes a cursos.
 *
 * @author Alejandro González Lara
 */
public class InscripcionDM {

    private static final ZoneId ZONA_CURSOS = ZoneId.of("America/Mexico_City");
    private static final String CURSANDO = "cursando";

    private final ICursoRepositorio cursoRepositorio;
    private final IEstudianteRepositorio estudianteRepositorio;
    private final IInscripcionRepositorio inscripcionRepositorio;

    public InscripcionDM(ICursoRepositorio cursoRepositorio,
            IEstudianteRepositorio estudianteRepositorio,
            IInscripcionRepositorio inscripcionRepositorio) {
        this.cursoRepositorio = cursoRepositorio;
        this.estudianteRepositorio = estudianteRepositorio;
        this.inscripcionRepositorio = inscripcionRepositorio;
    }

    public Curso obtenerCursoParaAsignacion(int idCurso) throws RuntimeException {
        return obtenerCursoParaAsignacion(idCurso, LocalDate.now(ZONA_CURSOS));
    }

    public int obtenerCuposDisponibles(int idCurso) throws RuntimeException {
        Curso curso = obtenerCursoParaAsignacion(idCurso);
        int cuposOcupados = inscripcionRepositorio.contarInscripcionesCursandoPorCurso(idCurso);
        return Math.max(0, curso.getLimiteEstudiantes() - cuposOcupados);
    }

    public List<Estudiante> obtenerEstudiantesDisponiblesParaCurso(int idCurso)
            throws RuntimeException {
        obtenerCursoParaAsignacion(idCurso);
        return estudianteRepositorio.obtenerEstudiantesDisponiblesParaCurso(idCurso);
    }

    public List<Estudiante> buscarEstudiantesDisponiblesParaCurso(int idCurso, String criterio)
            throws RuntimeException {
        obtenerCursoParaAsignacion(idCurso);
        String criterioLimpio = criterio == null ? "" : criterio.trim();
        if (criterioLimpio.isEmpty()) {
            return estudianteRepositorio.obtenerEstudiantesDisponiblesParaCurso(idCurso);
        }
        return estudianteRepositorio.buscarEstudiantesDisponiblesParaCurso(idCurso, criterioLimpio);
    }

    public void validarAsignacion(int idCurso, List<Integer> idsEstudiantes)
            throws RuntimeException {
        Set<Integer> seleccion = validarSeleccion(idsEstudiantes);
        validarAsignacion(idCurso, seleccion, LocalDate.now(ZONA_CURSOS));
    }

    public void asignarEstudiantesACurso(int idCurso, List<Integer> idsEstudiantes)
            throws RuntimeException {
        Set<Integer> seleccion = validarSeleccion(idsEstudiantes);
        LocalDate fechaInscripcion = LocalDate.now(ZONA_CURSOS);
        validarAsignacion(idCurso, seleccion, fechaInscripcion);

        inscripcionRepositorio.registrarInscripciones(idCurso, new ArrayList<>(seleccion),
                fechaInscripcion, (estado, fechaFin, limite, inscripciones) -> {
                    validarCurso(estado, fechaFin, fechaInscripcion);
                    validarCuposYDuplicados(limite, inscripciones, seleccion);
                });
    }

    private Curso obtenerCursoParaAsignacion(int idCurso, LocalDate fechaActual) {
        if (idCurso <= 0) {
            throw new IllegalArgumentException("El ID del curso debe ser válido.");
        }

        Optional<Curso> curso = cursoRepositorio.obtenerCursoPorId(idCurso);
        if (!curso.isPresent()) {
            throw new IllegalStateException("El curso seleccionado no existe.");
        }

        Curso cursoSeleccionado = curso.get();
        validarCurso(cursoSeleccionado.getEstado(), cursoSeleccionado.getFechaFin(), fechaActual);
        return cursoSeleccionado;
    }

    private void validarCurso(Estado estado, LocalDate fechaFin, LocalDate fechaActual) {
        if (estado != Estado.ACTIVO || fechaFin == null || fechaActual.isAfter(fechaFin)) {
            throw new IllegalStateException("El curso no está disponible para inscripciones.");
        }
    }

    private Set<Integer> validarSeleccion(List<Integer> idsEstudiantes) {
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un estudiante.");
        }

        Set<Integer> seleccion = new LinkedHashSet<>();
        for (Integer idEstudiante : idsEstudiantes) {
            if (idEstudiante == null || idEstudiante <= 0 || !seleccion.add(idEstudiante)) {
                throw new IllegalArgumentException(
                        "Hay IDs de estudiantes inválidos o repetidos.");
            }
        }
        return seleccion;
    }

    private void validarAsignacion(int idCurso, Set<Integer> seleccion, LocalDate fechaActual) {
        Curso curso = obtenerCursoParaAsignacion(idCurso, fechaActual);
        List<Inscripcion> inscripciones =
                inscripcionRepositorio.obtenerInscripcionesPorCurso(idCurso);
        validarCuposYDuplicados(curso.getLimiteEstudiantes(), inscripciones, seleccion);

        List<Estudiante> estudiantesDisponibles =
                estudianteRepositorio.obtenerEstudiantesDisponiblesParaCurso(idCurso);
        Set<Integer> disponibles = new HashSet<>();
        for (Estudiante estudiante : estudiantesDisponibles) {
            disponibles.add(estudiante.getIdEstudiante());
        }
        for (Integer idEstudiante : seleccion) {
            if (!disponibles.contains(idEstudiante)) {
                throw new IllegalStateException(
                        "El estudiante con ID " + idEstudiante + " no está disponible.");
            }
        }
    }

    private void validarCuposYDuplicados(int limite, List<Inscripcion> inscripciones,
            Set<Integer> seleccion) {
        int cuposOcupados = 0;
        for (Inscripcion inscripcion : inscripciones) {
            if (seleccion.contains(inscripcion.getIdEstudiante())) {
                throw new IllegalStateException("Ya está inscrito el estudiante con ID "
                        + inscripcion.getIdEstudiante() + ".");
            }
            if (CURSANDO.equalsIgnoreCase(inscripcion.getEstado())) {
                cuposOcupados++;
            }
        }
        if (seleccion.size() > limite - cuposOcupados) {
            throw new IllegalStateException("El curso no tiene cupos suficientes.");
        }
    }
}
