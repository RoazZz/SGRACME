package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Inscripcion;

/**
 * Define las consultas y el registro de inscripciones a cursos.
 *
 * @author Alejandro González Lara
 */
public interface IInscripcionRepositorio {

    Optional<Inscripcion> obtenerInscripcionPorId(int idInscripcion)
        throws RuntimeException;

    List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso) throws RuntimeException;

    List<Inscripcion> obtenerInscripcionesPorEstudiante(int idEstudiante) throws RuntimeException;
    
    int contarInscripcionesCursandoPorCurso(int idCurso) throws RuntimeException;

    void registrarInscripciones(int idCurso, List<Integer> idsEstudiantes,
        LocalDate fechaInscripcion, ValidadorAsignacion validador) throws RuntimeException;
    
    @FunctionalInterface
    interface ValidadorAsignacion {
        void validar(Estado estadoCurso, LocalDate fechaFin, int limiteEstudiantes,
                List<Inscripcion> inscripciones);
}
}

