package sgracme.dominio.pojo;

import java.time.LocalTime;

/**
 * Representa un bloque del horario general del estudiante, ya sea de una guardia
 * o de un curso, con el día y las horas en las que debe presentarse.
 *
 * @author Ignacio Calixto León
 */
public class BloqueHorario {

    public enum Dia {
        LUNES("Lunes"),
        MARTES("Martes"),
        MIERCOLES("Miércoles"),
        JUEVES("Jueves"),
        VIERNES("Viernes"),
        SABADO("Sábado"),
        DOMINGO("Domingo");

        private final String etiqueta;

        Dia(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public enum Tipo {
        GUARDIA("Guardia"),
        CURSO("Curso");

        private final String etiqueta;

        Tipo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private Dia dia;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Tipo tipo;
    private String actividad;

    public BloqueHorario() {
    }

    public BloqueHorario(Dia dia, LocalTime horaInicio, LocalTime horaFin, Tipo tipo,
            String actividad) {
        this.dia = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.tipo = tipo;
        this.actividad = actividad;
    }

    public Dia getDia() {
        return dia;
    }

    public void setDia(Dia dia) {
        this.dia = dia;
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

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }
}
