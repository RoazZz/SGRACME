package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Curso;

/**
 * Define las operaciones de acceso a los datos de los cursos.
 *
 * @author Alejandro González Lara
 */
public interface ICursoRepositorio {

    List<Curso> consultarCursos() throws SQLException;

    List<Curso> buscarCursosPorNombre(String nombre) throws SQLException;

    Optional<Curso> obtenerCursoPorId(int idCurso) throws SQLException;

    int registrarCurso(Curso curso) throws SQLException;

    boolean editarCurso(Curso curso) throws SQLException;

    boolean concluirCurso(int idCurso, LocalDate fechaActual) throws SQLException;
}

