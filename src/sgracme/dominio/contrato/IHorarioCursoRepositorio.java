package sgracme.dominio.contrato;
import java.sql.SQLException;
import java.util.List;
import sgracme.dominio.pojo.HorarioCurso;

/**
 * Define las operaciones de acceso a los datos de los horarios de los cursos.
 *
 * @author Alejandro González Lara
 */
public interface IHorarioCursoRepositorio {

    List<HorarioCurso> obtenerHorariosPorCurso(int idCurso) throws SQLException;
}
