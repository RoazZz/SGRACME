package sgracme.dominio.dto;

import java.util.List;
import sgracme.dominio.pojo.BloqueHorario;
import sgracme.dominio.pojo.HorarioResidencia;

/**
 * Transporta a la pantalla todo lo que necesita para dibujar el horario general
 * de un estudiante: los bloques de sus actividades, los horarios de su
 * residencia y el rango de horas que abarca la cuadrícula.
 *
 * @author Ignacio Calixto León
 */
public class HorarioGeneralDTO {

    private final List<BloqueHorario> bloques;
    private final List<HorarioResidencia> horariosDeResidencia;
    private final int horaInicial;
    private final int horaFinal;

    public HorarioGeneralDTO(List<BloqueHorario> bloques,
            List<HorarioResidencia> horariosDeResidencia, int horaInicial, int horaFinal) {
        this.bloques = bloques;
        this.horariosDeResidencia = horariosDeResidencia;
        this.horaInicial = horaInicial;
        this.horaFinal = horaFinal;
    }

    public List<BloqueHorario> getBloques() {
        return bloques;
    }

    public List<HorarioResidencia> getHorariosDeResidencia() {
        return horariosDeResidencia;
    }

    public int getHoraInicial() {
        return horaInicial;
    }

    public int getHoraFinal() {
        return horaFinal;
    }
}