package sgracme.dominio.pojo;

import java.time.LocalTime;

/**
 * Representa los datos del horario de una guardia registrada en el sistema.
 *
 * @author Ignacio Calixto León
 */
public class HorarioGuardia {

    public enum DiaSemana {
        LUNES,
        MARTES,
        MIERCOLES,
        JUEVES,
        VIERNES,
        SABADO,
        DOMINGO
    }

    private int idHorarioGuardia;
    private DiaSemana diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int idGuardia;

    public HorarioGuardia() {
    }

    public HorarioGuardia(int idHorarioGuardia, DiaSemana diaSemana, LocalTime horaInicio,
            LocalTime horaFin, int idGuardia) {
        this.idHorarioGuardia = idHorarioGuardia;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idGuardia = idGuardia;
    }

    public int getIdHorarioGuardia() {
        return idHorarioGuardia;
    }

    public void setIdHorarioGuardia(int idHorarioGuardia) {
        this.idHorarioGuardia = idHorarioGuardia;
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

    public int getIdGuardia() {
        return idGuardia;
    }

    public void setIdGuardia(int idGuardia) {
        this.idGuardia = idGuardia;
    }
}
