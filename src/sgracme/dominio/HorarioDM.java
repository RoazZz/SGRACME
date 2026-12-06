package sgracme.dominio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.contrato.IHorarioCursoRepositorio;
import sgracme.dominio.contrato.IInscripcionRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.BloqueHorario;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.dominio.pojo.Inscripcion;
import sgracme.modelo.dao.CursoDAO;
import sgracme.modelo.dao.GuardiaDAO;
import sgracme.modelo.dao.HorarioCursoDAO;
import sgracme.modelo.dao.InscripcionDAO;

/**
 * Arma el horario general de un estudiante con los bloques de las guardias y de
 * los cursos que todavía lo obligan a presentarse.
 *
 * @author Ignacio Calixto León
 */
public class HorarioDM {

    private static final String ESTADO_INSCRIPCION_CURSANDO = "cursando";

    private final IGuardiaRepositorio guardiaRepositorio;
    private final IInscripcionRepositorio inscripcionRepositorio;
    private final ICursoRepositorio cursoRepositorio;
    private final IHorarioCursoRepositorio horarioCursoRepositorio;

    public HorarioDM() {
        this(new GuardiaDAO(), new InscripcionDAO(), new CursoDAO(), new HorarioCursoDAO());
    }

    public HorarioDM(IGuardiaRepositorio guardiaRepositorio,
            IInscripcionRepositorio inscripcionRepositorio,
            ICursoRepositorio cursoRepositorio,
            IHorarioCursoRepositorio horarioCursoRepositorio) {
        this.guardiaRepositorio = guardiaRepositorio;
        this.inscripcionRepositorio = inscripcionRepositorio;
        this.cursoRepositorio = cursoRepositorio;
        this.horarioCursoRepositorio = horarioCursoRepositorio;
    }

    public List<BloqueHorario> obtenerHorarioGeneral(int idEstudiante) throws RuntimeException {
        if (idEstudiante <= 0) {
            throw new IllegalArgumentException("El identificador del estudiante no es válido.");
        }

        List<BloqueHorario> bloques = new ArrayList<>(armarBloquesDeGuardias(idEstudiante));
        bloques.addAll(armarBloquesDeCursos(idEstudiante));
        bloques.sort(Comparator.comparing(BloqueHorario::getDia)
                .thenComparing(BloqueHorario::getHoraInicio));
        return bloques;
    }

    private List<BloqueHorario> armarBloquesDeGuardias(int idEstudiante) {
        Map<Integer, String> tiposPorGuardia = new HashMap<>();
        for (Guardia guardia : guardiaRepositorio.obtenerGuardiasPorEstudiante(idEstudiante)) {
            tiposPorGuardia.put(guardia.getIdGuardia(), guardia.getTipo());
        }

        List<BloqueHorario> bloques = new ArrayList<>();
        for (HorarioGuardia horario
                : guardiaRepositorio.obtenerHorariosPorEstudiante(idEstudiante)) {
            bloques.add(new BloqueHorario(
                    BloqueHorario.Dia.valueOf(horario.getDiaSemana().name()),
                    horario.getHoraInicio(),
                    horario.getHoraFin(),
                    BloqueHorario.Tipo.GUARDIA,
                    tiposPorGuardia.get(horario.getIdGuardia())));
        }
        return bloques;
    }

    private List<BloqueHorario> armarBloquesDeCursos(int idEstudiante) {
        List<BloqueHorario> bloques = new ArrayList<>();
        for (Inscripcion inscripcion
                : inscripcionRepositorio.obtenerInscripcionesPorEstudiante(idEstudiante)) {
            if (!ESTADO_INSCRIPCION_CURSANDO.equals(inscripcion.getEstado())) {
                continue;
            }
            Optional<Curso> curso = cursoRepositorio.obtenerCursoPorId(inscripcion.getIdCurso());
            if (!curso.isPresent() || curso.get().getEstado() != Estado.ACTIVO) {
                continue;
            }
            bloques.addAll(armarBloquesDelCurso(curso.get()));
        }
        return bloques;
    }

    private List<BloqueHorario> armarBloquesDelCurso(Curso curso) {
        List<BloqueHorario> bloques = new ArrayList<>();
        for (HorarioCurso horario
                : horarioCursoRepositorio.obtenerHorariosPorCurso(curso.getIdCurso())) {
            bloques.add(new BloqueHorario(
                    BloqueHorario.Dia.valueOf(horario.getDiaSemana().name()),
                    horario.getHoraInicio(),
                    horario.getHoraFin(),
                    BloqueHorario.Tipo.CURSO,
                    curso.getNombre()));
        }
        return bloques;
    }
}