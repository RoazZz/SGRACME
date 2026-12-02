package sgracme.dominio.pojo;

import java.time.LocalTime;
import sgracme.dominio.enumeracion.DiaSemana;

/**
 * Representa el horario que un estudiante debe cumplir durante su residencia
 * en un área clínica.
 *
 * @author Ignacio Calixto León
 */
public class HorarioResidencia {

    private int idHorarioResidencia;
    private DiaSemana diaSemana;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private int idResidencia;

    public HorarioResidencia() {
    }

    public HorarioResidencia(int idHorarioResidencia, DiaSemana diaSemana,
            LocalTime horaEntrada, LocalTime horaSalida, int idResidencia) {
        this.idHorarioResidencia = idHorarioResidencia;
        this.diaSemana = diaSemana;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.idResidencia = idResidencia;
    }

    public int getIdHorarioResidencia() {
        return idHorarioResidencia;
    }

    public void setIdHorarioResidencia(int idHorarioResidencia) {
        this.idHorarioResidencia = idHorarioResidencia;
    }

    public DiaSemana getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(DiaSemana diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public int getIdResidencia() {
        return idResidencia;
    }

    public void setIdResidencia(int idResidencia) {
        this.idResidencia = idResidencia;
    }
}