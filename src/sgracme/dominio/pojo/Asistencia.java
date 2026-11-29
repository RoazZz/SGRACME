package sgracme.dominio.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Representa un registro de entrada o salida de un estudiante.
 *
 * @author Ignacio Calixto León
 */
public class Asistencia {

    public static final String TIPO_ENTRADA = "entrada";
    public static final String TIPO_SALIDA = "salida";
    public static final String TIPO_ENTRADA_EXTEMPORANEA = "entrada extemporanea";
    public static final String TIPO_SALIDA_EXTEMPORANEA = "salida extemporanea";

    private int idAsistencia;
    private LocalDate fecha;
    private LocalTime hora;
    private String tipo;
    private int idEstudiante;

    public Asistencia() {
    }

    public Asistencia(int idAsistencia, LocalDate fecha, LocalTime hora, String tipo,
            int idEstudiante) {
        this.idAsistencia = idAsistencia;
        this.fecha = fecha;
        this.hora = hora;
        this.tipo = tipo;
        this.idEstudiante = idEstudiante;
    }

    public int getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public boolean isEntrada() {
        return TIPO_ENTRADA.equals(tipo) || TIPO_ENTRADA_EXTEMPORANEA.equals(tipo);
    }

    public boolean isSalida() {
        return TIPO_SALIDA.equals(tipo) || TIPO_SALIDA_EXTEMPORANEA.equals(tipo);
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }
}
