package sgracme.dominio.dto;

import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Inscripcion;

/**
 * Reúne los datos de una inscripción y del estudiante asociado.
 *
 * @author Alejandro González Lara
 */
public class InscripcionEstudianteDTO {

    private final Inscripcion inscripcion;
    private final Estudiante estudiante;

    public InscripcionEstudianteDTO(Inscripcion inscripcion, Estudiante estudiante) {
        this.inscripcion = inscripcion;
        this.estudiante = estudiante;
    }

    public Inscripcion getInscripcion() {
        return inscripcion;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public int getIdInscripcion() {
        return inscripcion.getIdInscripcion();
    }

    public String getMatricula() {
        return estudiante.getMatricula();
    }

    public String getNombreCompleto() {
        String nombreCompleto = estudiante.getNombre() + " " + estudiante.getApellidoPaterno();
        String apellidoMaterno = estudiante.getApellidoMaterno();
        if (apellidoMaterno != null && !apellidoMaterno.trim().isEmpty()) {
            nombreCompleto += " " + apellidoMaterno;
        }
        return nombreCompleto;
    }
}
