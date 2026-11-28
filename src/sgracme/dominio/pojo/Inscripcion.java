package sgracme.dominio.pojo;

import java.time.LocalDate;

/**
 * Representa los datos de una inscripción realizada en el sistema.
 *
 * @author Alejandro González Lara
 */
public class Inscripcion {
    
    private int idInscripcion;
    private LocalDate fechaInscripcion;
    private String estado;
    private int idEstudiante;
    private int idCurso;
    
    public Inscripcion(){
        
    }

    public Inscripcion(int idInscripcion, LocalDate fechaInscripcion, String estado, int idEstudiante, int idCurso) {
        this.idInscripcion = idInscripcion;
        this.fechaInscripcion = fechaInscripcion;
        this.estado = estado;
        this.idEstudiante = idEstudiante;
        this.idCurso = idCurso;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }
    
    public String getEstado(){
        return estado;
    }
    
    public void setEstado(String estado){
        this.estado = estado;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }
}
