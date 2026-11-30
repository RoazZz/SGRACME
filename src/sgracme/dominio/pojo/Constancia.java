package sgracme.dominio.pojo;

/**
 * Representa los datos de una constancia registrada en el sistema.
 *
 * @author Alejandro González Lara
 */
public class Constancia {
    
    private String estadoValidacion;
    private int idConstancia;
    private int idInscripcion;

    public Constancia() {
    }

    public Constancia(String estadoValidacion, int idConstancia, int idInscripcion) {
        this.estadoValidacion = estadoValidacion;
        this.idConstancia = idConstancia;
        this.idInscripcion = idInscripcion;
    }

    public String getEstadoValidacion() {
        return estadoValidacion;
    }

    public void setEstadoValidacion(String estadoValidacion) {
        this.estadoValidacion = estadoValidacion;
    }

    public int getIdConstancia() {
        return idConstancia;
    }

    public void setIdConstancia(int idConstancia) {
        this.idConstancia = idConstancia;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }
    
    
    
}
