package sgracme.dominio;

import java.time.LocalTime;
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
import sgracme.dominio.dto.HorarioGeneralDTO;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.BloqueHorario;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioCurso;
import sgracme.dominio.pojo.HorarioGuardia;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.dominio.pojo.Inscripcion;
import sgracme.modelo.dao.CursoDAO;
import sgracme.modelo.dao.GuardiaDAO;
import sgracme.modelo.dao.HorarioCursoDAO;
import sgracme.modelo.dao.InscripcionDAO;
import sgracme.utilidad.FechaHoraSistema;

/**
 * Arma el horario general de un estudiante con los bloques de las guardias y de
 * los cursos que todavía lo obligan a presentarse, junto con el horario de su
 * residencia vigente y el rango de horas que abarcan.
 *
 * @author Ignacio Calixto León
 */
public class HorarioDM {

    private static final String ESTADO_INSCRIPCION_CURSANDO = "cursando";
    private static final int PRIMERA_HORA_DEL_DIA = 0;
    private static final int HORAS_DEL_DIA = 24;
    private static final int DIAS_DE_LA_SEMANA = 7;

    private final IGuardiaRepositorio guardiaRepositorio;
    private final IInscripcionRepositorio inscripcionRepositorio;
    private final ICursoRepositorio cursoRepositorio;
    private final IHorarioCursoRepositorio horarioCursoRepositorio;
    private final ResidenciaDM residenciaDM;

    public HorarioDM() {
        this(new GuardiaDAO(), new InscripcionDAO(), new CursoDAO(), new HorarioCursoDAO(),
                new ResidenciaDM());
    }

    public HorarioDM(IGuardiaRepositorio guardiaRepositorio,
            IInscripcionRepositorio inscripcionRepositorio,
            ICursoRepositorio cursoRepositorio,
            IHorarioCursoRepositorio horarioCursoRepositorio,
            ResidenciaDM residenciaDM) {
        this.guardiaRepositorio = guardiaRepositorio;
        this.inscripcionRepositorio = inscripcionRepositorio;
        this.cursoRepositorio = cursoRepositorio;
        this.horarioCursoRepositorio = horarioCursoRepositorio;
        this.residenciaDM = residenciaDM;
    }

    public HorarioGeneralDTO obtenerHorarioGeneral(int idEstudiante) throws RuntimeException {
        if (idEstudiante <= 0) {
            throw new IllegalArgumentException("El identificador del estudiante no es válido.");
        }

        List<HorarioResidencia> horariosDeResidencia =
                residenciaDM.obtenerHorariosDeResidenciaVigente(idEstudiante,
                        FechaHoraSistema.hoy());

        List<BloqueHorario> bloques = new ArrayList<>(armarBloquesDeGuardias(idEstudiante));
        bloques.addAll(armarBloquesDeCursos(idEstudiante));
        bloques.sort(Comparator.comparing(BloqueHorario::getDia)
                .thenComparing(BloqueHorario::getHoraInicio));

        return new HorarioGeneralDTO(bloques, horariosDeResidencia,
                calcularHoraInicial(bloques, horariosDeResidencia),
                calcularHoraFinal(bloques, horariosDeResidencia));
    }

    private List<BloqueHorario> armarBloquesDeGuardias(int idEstudiante) {
        Map<Integer, String> tiposPorGuardia = new HashMap<>();
        for (Guardia guardia : guardiaRepositorio.obtenerGuardiasPorEstudiante(idEstudiante)) {
            tiposPorGuardia.put(guardia.getIdGuardia(), guardia.getTipo());
        }

        List<BloqueHorario> bloques = new ArrayList<>();
        for (HorarioGuardia horario
                : guardiaRepositorio.obtenerHorariosPorEstudiante(idEstudiante)) {
            BloqueHorario.Dia dia = BloqueHorario.Dia.valueOf(horario.getDiaSemana().name());
            String tipo = tiposPorGuardia.get(horario.getIdGuardia());
            bloques.add(new BloqueHorario(dia, horario.getHoraInicio(), horario.getHoraFin(),
                    BloqueHorario.Tipo.GUARDIA, tipo));

            if (!horario.getHoraFin().isAfter(horario.getHoraInicio())) {
                bloques.add(new BloqueHorario(siguienteDia(dia), horario.getHoraInicio(),
                        horario.getHoraFin(), BloqueHorario.Tipo.GUARDIA, tipo, true));
            }
        }
        return bloques;
    }

    private BloqueHorario.Dia siguienteDia(BloqueHorario.Dia dia) {
        return BloqueHorario.Dia.values()[(dia.ordinal() + 1) % DIAS_DE_LA_SEMANA];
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

    private int calcularHoraInicial(List<BloqueHorario> bloques,
            List<HorarioResidencia> horariosDeResidencia) {
        if (bloques.isEmpty() && horariosDeResidencia.isEmpty()) {
            return PRIMERA_HORA_DEL_DIA;
        }
        if (hayGuardiaQueCruzaLaMedianoche(bloques)) {
            return PRIMERA_HORA_DEL_DIA;
        }

        int horaInicial = HORAS_DEL_DIA;
        for (BloqueHorario bloque : bloques) {
            horaInicial = Math.min(horaInicial, bloque.getHoraInicio().getHour());
        }
        for (HorarioResidencia horario : horariosDeResidencia) {
            horaInicial = Math.min(horaInicial, horario.getHoraEntrada().getHour());
        }
        return horaInicial;
    }

    private int calcularHoraFinal(List<BloqueHorario> bloques,
            List<HorarioResidencia> horariosDeResidencia) {
        if (bloques.isEmpty() && horariosDeResidencia.isEmpty()) {
            return PRIMERA_HORA_DEL_DIA;
        }
        if (hayGuardiaQueCruzaLaMedianoche(bloques)) {
            return HORAS_DEL_DIA;
        }

        int horaFinal = PRIMERA_HORA_DEL_DIA;
        for (BloqueHorario bloque : bloques) {
            horaFinal = Math.max(horaFinal, redondearHaciaArriba(bloque.getHoraFin()));
        }
        for (HorarioResidencia horario : horariosDeResidencia) {
            horaFinal = Math.max(horaFinal, redondearHaciaArriba(horario.getHoraSalida()));
        }
        return horaFinal;
    }

    private boolean hayGuardiaQueCruzaLaMedianoche(List<BloqueHorario> bloques) {
        for (BloqueHorario bloque : bloques) {
            if (bloque.getTipo() == BloqueHorario.Tipo.GUARDIA && bloque.cruzaLaMedianoche()) {
                return true;
            }
        }
        return false;
    }

    private int redondearHaciaArriba(LocalTime hora) {
        return hora.getMinute() > 0 ? hora.getHour() + 1 : hora.getHour();
    }
}