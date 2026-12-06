package sgracme.dominio.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sgracme.dominio.pojo.Curso;

/**
 * Reúne los datos necesarios para consultar el detalle de una constancia de curso.
 *
 * @author Alejandro González Lara
 */
public class DetalleConstanciaDTO {

    private final InscripcionEstudianteDTO datosInscripcion;
    private final Curso curso;
    private final List<AsistenciaSesionDTO> sesiones;

    public DetalleConstanciaDTO(InscripcionEstudianteDTO datosInscripcion, Curso curso,
            List<AsistenciaSesionDTO> sesiones) {
        this.datosInscripcion = datosInscripcion;
        this.curso = curso;
        this.sesiones = Collections.unmodifiableList(new ArrayList<>(sesiones));
    }

    public InscripcionEstudianteDTO getDatosInscripcion() {
        return datosInscripcion;
    }

    public Curso getCurso() {
        return curso;
    }

    public List<AsistenciaSesionDTO> getSesiones() {
        return sesiones;
    }
}