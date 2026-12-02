package sgracme.dominio.dto;

/**
 * Se centralizan los datos completos del Estudiante (incluye su área clínica
 * y tutor)
 * 
 * @author Angel
*/
public class EstudianteDTO {

    private String matricula;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correo;
    private String areaClinica;
    private String nombreTutor;
    private String apellidoPaternoTutor;
    private String apellidoMaternoTutor;

    public EstudianteDTO() {
    }

    public EstudianteDTO(String matricula, String nombre,
            String apellidoPaterno, String apellidoMaterno,
            String correo, String areaClinica, String nombreTutor,
            String apellidoPaternoTutor, String apellidoMaternoTutor) {
        this.matricula = matricula;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.correo = correo;
        this.areaClinica = areaClinica;
        this.nombreTutor = nombreTutor;
        this.apellidoPaternoTutor = apellidoPaternoTutor;
        this.apellidoMaternoTutor = apellidoMaternoTutor;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getAreaClinica() {
        return areaClinica;
    }

    public void setAreaClinica(String areaClinica) {
        this.areaClinica = areaClinica;
    }

    public String getNombreTutor() {
        return nombreTutor;
    }

    public void setNombreTutor(String nombreTutor) {
        this.nombreTutor = nombreTutor;
    }

    public String getApellidoPaternoTutor() {
        return apellidoPaternoTutor;
    }

    public void setApellidoPaternoTutor(String apellidoPaternoTutor) {
        this.apellidoPaternoTutor = apellidoPaternoTutor;
    }

    public String getApellidoMaternoTutor() {
        return apellidoMaternoTutor;
    }

    public void setApellidoMaternoTutor(String apellidoMaternoTutor) {
        this.apellidoMaternoTutor = apellidoMaternoTutor;
    }
}
