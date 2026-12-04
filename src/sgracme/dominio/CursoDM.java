package sgracme.dominio;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import sgracme.dominio.contrato.ICursoRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.HorarioCurso;

/** Aplica las reglas de registro, edición y conclusión de cursos. */
public class CursoDM {

    private static final ZoneId ZONA_CURSOS = ZoneId.of("America/Mexico_City");
    private final ICursoRepositorio contrato;

    public CursoDM(ICursoRepositorio contrato) {
        this.contrato = contrato;
    }

    public int registrarCursoConHorarios(Curso curso, List<HorarioCurso> horarios)
            throws RuntimeException {
        Map<DiaSemana, HorarioCurso> porDia = validarCursoYHorarios(curso, horarios);
        return contrato.registrarCursoConHorarios(curso, new ArrayList<>(porDia.values()));
    }

    public boolean editarCursoConHorarios(Curso curso, List<HorarioCurso> horarios)
            throws RuntimeException {
        Map<DiaSemana, HorarioCurso> porDia = validarCursoYHorarios(curso, horarios);
        return contrato.editarCursoConHorarios(curso, porDia, (anterior, guardados, inscritos) -> {
            validarEdicion(anterior, curso, guardados, porDia);
            int cupo = curso.getLimiteEstudiantes();
            if (cupo < anterior.getLimiteEstudiantes() && cupo < inscritos) {
                throw new IllegalStateException("El cupo es menor que la cantidad de inscritos.");
            }
        });
    }

    public boolean concluirCurso(int idCurso, LocalDate fechaActual) throws RuntimeException {
        if (fechaActual == null || fechaActual.isAfter(LocalDate.now(ZONA_CURSOS))) {
            throw new IllegalArgumentException("La fecha de conclusión no puede ser futura.");
        }
        Optional<Curso> curso = contrato.obtenerCursoPorId(idCurso);
        if (!curso.isPresent() || curso.get().getEstado() != Estado.ACTIVO
                || curso.get().getFechaFin() == null
                || !fechaActual.isAfter(curso.get().getFechaFin())) {
            return false;
        }
        return contrato.concluirCurso(idCurso, fechaActual);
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
}
