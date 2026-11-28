package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Estudiante;

/**
 * Define operaciones de acceso a estudiantes para los casos de uso del equipo.
 *
 * @author Alejandro González Lara
 */
public interface IEstudianteRepositorio {

    Optional<Estudiante> obtenerEstudiantePorId(int idEstudiante) throws SQLException;

    List<Estudiante> obtenerEstudiantes() throws SQLException;

    List<Estudiante> buscarEstudiantesPorMatricula(String matricula) throws SQLException;

    List<Estudiante> obtenerEstudiantesDisponiblesParaCurso(int idCurso) throws SQLException;

    List<Estudiante> obtenerEstudiantesDisponiblesParaTutor(int idPersonal) throws SQLException;

    int registrarEstudiante(Estudiante estudiante) throws SQLException;

    boolean editarEstudiante(Estudiante estudiante) throws SQLException;

    boolean inactivarEstudiante(int idEstudiante) throws SQLException;

    void asignarTutor(int idPersonal, List<Integer> idsEstudiantes) throws SQLException;
}
