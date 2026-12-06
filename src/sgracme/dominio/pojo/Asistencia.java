package sgracme.dominio.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Representa un registro de entrada o salida de un estudiante.
 *
 * @author Ignacio Calixto León
 */
public class Asistencia {

    public static final String TIPO_NORMAL = "normal";
    public static final String TIPO_EXTEMPORANEA = "extemporanea";
    public static final String ESTADO_ENTRADA = "entrada";
    public static final String ESTADO_SALIDA = "salida";

    // Compatibilidad con los controladores actuales.
    public static final String TIPO_ENTRADA = ESTADO_ENTRADA;
    public static final String TIPO_SALIDA = ESTADO_SALIDA;
    public static final String TIPO_ENTRADA_EXTEMPORANEA = "entrada extemporanea";
    public static final String TIPO_SALIDA_EXTEMPORANEA = "salida extemporanea";

    private int idAsistencia;
    private LocalDate fecha;
    private LocalTime hora;
    private String tipo;
    private String estado;
    private int idEstudiante;

    public Asistencia() {
    }

    public Asistencia(int idAsistencia, LocalDate fecha, LocalTime hora, String tipo,
            int idEstudiante) {
        this(idAsistencia, fecha, hora, null, null, idEstudiante);
        setTipo(tipo);
    }

    public Asistencia(int idAsistencia, LocalDate fecha, LocalTime hora, String tipo,
            String estado, int idEstudiante) {
        this.idAsistencia = idAsistencia;
        this.fecha = fecha;
        this.hora = hora;
        this.tipo = tipo;
        this.estado = estado;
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
        // Los controladores anteriores todavía envían el tipo y el estado juntos.
        if (TIPO_ENTRADA.equals(tipo) || TIPO_SALIDA.equals(tipo)) {
            this.tipo = TIPO_NORMAL;
            this.estado = tipo;
        } else if (TIPO_ENTRADA_EXTEMPORANEA.equals(tipo)) {
            this.tipo = TIPO_EXTEMPORANEA;
            this.estado = ESTADO_ENTRADA;
        } else if (TIPO_SALIDA_EXTEMPORANEA.equals(tipo)) {
            this.tipo = TIPO_EXTEMPORANEA;
            this.estado = ESTADO_SALIDA;
        } else {
            this.tipo = tipo;
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isEntrada() {
        return ESTADO_ENTRADA.equals(estado);
    }

    public boolean isSalida() {
        return ESTADO_SALIDA.equals(estado);
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }
}
