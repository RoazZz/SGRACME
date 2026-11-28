package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Inscripcion;

/**
 * Define las consultas y el registro de inscripciones a cursos.
 *
 * @author Alejandro González Lara
 */
public interface IInscripcionRepositorio {

    Optional<Inscripcion> obtenerInscripcionPorId(int idInscripcion) throws SQLException;

    List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso) throws SQLException;

    List<Inscripcion> obtenerInscripcionesPorEstudiante(int idEstudiante) throws SQLException;

    int contarInscripcionesCursandoPorCurso(int idCurso) throws SQLException;

    void registrarInscripciones(int idCurso, List<Integer> idsEstudiantes,
            LocalDate fechaInscripcion) throws SQLException;
}

