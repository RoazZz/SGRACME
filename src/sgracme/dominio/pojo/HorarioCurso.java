package sgracme.dominio.pojo;
import java.time.LocalTime;

/**
 * Representa los datos del horario de un curso registrado en el sistema.
 *
 * @author Alejandro González Lara
 */
public class HorarioCurso {

    public enum DiaSemana {
        LUNES,
        MARTES,
        MIERCOLES,
        JUEVES,
        VIERNES,
        SABADO,
        DOMINGO
    }

    private int idHorarioCurso;
    private DiaSemana diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int idCurso;

    public HorarioCurso() {
    }

    public HorarioCurso(int idHorarioCurso, DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin, int idCurso) {
        this.idHorarioCurso = idHorarioCurso;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idCurso = idCurso;
    }

    public int getIdHorarioCurso() {
        return idHorarioCurso;
    }

    public void setIdHorarioCurso(int idHorarioCurso) {
        this.idHorarioCurso = idHorarioCurso;
    }

    public DiaSemana getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(DiaSemana diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }
    
    
}
