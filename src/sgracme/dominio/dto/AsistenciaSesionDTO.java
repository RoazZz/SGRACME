package sgracme.dominio.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Representa el resultado del cruce de asistencia de una sesión de curso.
 *
 * @author Alejandro González Lara
 */
public class AsistenciaSesionDTO {

    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private final LocalTime horaEntrada;
    private final LocalTime horaSalida;
    private final String resultado;

    public AsistenciaSesionDTO(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
            LocalTime horaEntrada, LocalTime horaSalida, String resultado) {
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.resultado = resultado;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public String getResultado() {
        return resultado;
    }
}