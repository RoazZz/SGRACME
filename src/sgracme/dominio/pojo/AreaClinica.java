package sgracme.dominio.pojo;

/**
 * Representa los datos de un área clínica registrada en el sistema.
 *
 * @author Ignacio Calixto León
 */
public class AreaClinica {

    public enum Estado {
        ACTIVO,
        INACTIVO
    }

    private int idAreaClinica;
    private String nombre;
    private String descripcion;
    private int limiteEstudiantes;
    private Estado estado = Estado.ACTIVO;

    public AreaClinica() {
    }

    public AreaClinica(int idAreaClinica, String nombre, String descripcion,
            int limiteEstudiantes, Estado estado) {
        this.idAreaClinica = idAreaClinica;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.limiteEstudiantes = limiteEstudiantes;
        this.estado = estado;
    }

    public int getIdAreaClinica() {
        return idAreaClinica;
    }

    public void setIdAreaClinica(int idAreaClinica) {
        this.idAreaClinica = idAreaClinica;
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

    public int getLimiteEstudiantes() {
        return limiteEstudiantes;
    }

    public void setLimiteEstudiantes(int limiteEstudiantes) {
        this.limiteEstudiantes = limiteEstudiantes;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
}
