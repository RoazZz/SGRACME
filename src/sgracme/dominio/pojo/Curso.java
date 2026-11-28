package sgracme.dominio.pojo;
import java.time.LocalDate;

/**
 * Representa los datos de un curso registrado en el sistema.
 *
 * @author Alejandro González Lara
 */
public class Curso {

    public enum Estado {
        ACTIVO,
        INACTIVO
    }

    private int idCurso;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int creditos;
    private int limiteEstudiantes;
    private LocalDate fechaInicio;
    private String capacitador;
    private LocalDate fechaFin;
    private Estado estado = Estado.ACTIVO;

    public Curso() {
    }

    public Curso(int idCurso, String codigo, String nombre, String descripcion, int creditos,
            int limiteEstudiantes, LocalDate fechaInicio, String capacitador, LocalDate fechaFin,
            Estado estado) {
        this.idCurso = idCurso;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.creditos = creditos;
        this.limiteEstudiantes = limiteEstudiantes;
        this.fechaInicio = fechaInicio;
        this.capacitador = capacitador;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public int getLimiteEstudiantes() {
        return limiteEstudiantes;
    }

    public void setLimiteEstudiantes(int limiteEstudiantes) {
        this.limiteEstudiantes = limiteEstudiantes;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getCapacitador() {
        return capacitador;
    }

    public void setCapacitador(String capacitador) {
        this.capacitador = capacitador;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
}