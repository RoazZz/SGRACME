package sgracme.dominio.pojo;

/**
 * Representa un rol de usuario registrado en el sistema.
 *
 * @author Ignacio Calixto León
 */
public class Rol {

    public static final String NOMBRE_ESTUDIANTE = "estudiante";
    public static final String NOMBRE_PERSONAL_ADMINISTRATIVO = "personal administrativo";
    public static final String NOMBRE_COORDINADOR = "coordinador";
    public static final String NOMBRE_TUTOR = "tutor";

    private int idRol;
    private String nombreRol;

    public Rol() {
    }

    public Rol(int idRol, String nombreRol) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }
}
