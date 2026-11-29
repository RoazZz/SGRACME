package sgracme.dominio.pojo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa la residencia que un estudiante cursa en un área clínica.
 *
 * @author Ignacio Calixto León
 */
public class Residencia {

    private int idResidencia;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal calificacion;
    private int idEstudiante;
    private int idAreaClinica;

    public Residencia() {
    }

    public int getIdResidencia() {
        return idResidencia;
    }

    public void setIdResidencia(int idResidencia) {
        this.idResidencia = idResidencia;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public BigDecimal getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(BigDecimal calificacion) {
        this.calificacion = calificacion;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public int getIdAreaClinica() {
        return idAreaClinica;
    }

    public void setIdAreaClinica(int idAreaClinica) {
        this.idAreaClinica = idAreaClinica;
    }
}
