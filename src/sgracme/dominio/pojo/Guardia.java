package sgracme.dominio.pojo;

import java.time.LocalDate;

/**
 * Representa los datos de una guardia registrada en el sistema.
 *
 * @author Ignacio Calixto León
 */
public class Guardia {

    public enum Estado {
        ACTIVO,
        INACTIVO
    }

    private int idGuardia;
    private String tipo;
    private Estado estado = Estado.ACTIVO;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    public Guardia() {
    }

    public Guardia(int idGuardia, String tipo, Estado estado, LocalDate fechaInicio,
            LocalDate fechaFin) {
        this.idGuardia = idGuardia;
        this.tipo = tipo;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public int getIdGuardia() {
        return idGuardia;
    }

    public void setIdGuardia(int idGuardia) {
        this.idGuardia = idGuardia;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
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
}
