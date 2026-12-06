package sgracme.dominio.dto;

/**
 * Representa una fila de la consulta de personal y tutores.
 *
 * @author Alejandro González Lara
 */
public class PersonalConsultaDTO {

    private final Integer idPersonal;
    private final Integer idTutor;
    private final String nombreUsuario;
    private final String nombreCompleto;
    private final String numeroPersonal;
    private final String nombreRol;
    private final String correo;

    public PersonalConsultaDTO(Integer idPersonal, Integer idTutor, String nombreUsuario,
            String nombreCompleto, String numeroPersonal, String nombreRol, String correo) {
        this.idPersonal = idPersonal;
        this.idTutor = idTutor;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.numeroPersonal = numeroPersonal;
        this.nombreRol = nombreRol;
        this.correo = correo;
    }

    public Integer getIdPersonal() {
        return idPersonal;
    }

    public Integer getIdTutor() {
        return idTutor;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getNumeroPersonal() {
        return numeroPersonal;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public String getCorreo() {
        return correo;
    }
}