package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.HorarioCurso;

/**
 * Define las operaciones de acceso a los datos de los cursos.
 *
 * @author Alejandro González Lara
 */
public interface ICursoRepositorio {

    List<Curso> obtenerCursos() throws SQLException;

    List<Curso> buscarCursosPorNombre(String nombre) throws SQLException;

    Optional<Curso> obtenerCursoPorId(int idCurso) throws SQLException;

    /** Guarda el curso y sus horarios, y devuelve el identificador del curso. */
    int registrarCursoConHorarios(Curso curso, List<HorarioCurso> horarios) throws SQLException;

    /** Guarda los datos y el horario completo. Devuelve false si el curso no está activo o no existe. */
    boolean editarCursoConHorarios(Curso curso, List<HorarioCurso> horarios) throws SQLException;

    boolean concluirCurso(int idCurso, LocalDate fechaActual) throws SQLException;
}

