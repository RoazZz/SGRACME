package sgracme.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import sgracme.dominio.contrato.IResidenciaRepositorio;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.modelo.dao.ResidenciaDAO;

/**
 * Concentra las reglas de la residencia de un estudiante: la vigencia de su
 * periodo y la correspondencia entre una fecha y su horario de cumplimiento.
 *
 * @author Ignacio Calixto León
 */
public class ResidenciaDM {

    private final IResidenciaRepositorio residenciaRepositorio;

    public ResidenciaDM() {
        this(new ResidenciaDAO());
    }

    public ResidenciaDM(IResidenciaRepositorio residenciaRepositorio) {
        this.residenciaRepositorio = residenciaRepositorio;
    }

    public List<HorarioResidencia> obtenerHorariosDeResidenciaVigente(int idEstudiante,
            LocalDate fecha) throws RuntimeException {
        if (idEstudiante <= 0) {
            throw new IllegalArgumentException("El identificador del estudiante no es válido.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de consulta es obligatoria.");
        }
        return residenciaRepositorio.obtenerHorariosDeResidenciaVigente(idEstudiante, fecha);
    }

    public HorarioResidencia buscarHorarioDelDia(List<HorarioResidencia> horarios,
            LocalDate fecha) {
        if (horarios == null || fecha == null) {
            throw new IllegalArgumentException("Se requieren los horarios y la fecha.");
        }

        DiaSemana dia = obtenerDiaSemana(fecha);
        for (HorarioResidencia horario : horarios) {
            if (horario.getDiaSemana() == dia) {
                return horario;
            }
        }
        return null;
    }

    public boolean estaDentroDelHorario(HorarioResidencia horario, LocalTime hora) {
        if (horario == null || hora == null) {
            throw new IllegalArgumentException("Se requieren el horario y la hora.");
        }
        return !hora.isBefore(horario.getHoraEntrada())
                && !hora.isAfter(horario.getHoraSalida());
    }

    private DiaSemana obtenerDiaSemana(LocalDate fecha) {
        return DiaSemana.values()[fecha.getDayOfWeek().getValue() - 1];
    }
}