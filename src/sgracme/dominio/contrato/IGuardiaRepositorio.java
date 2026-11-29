package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;

/**
 * Define las operaciones de acceso a las guardias y a sus horarios.
 *
 * @author Ignacio Calixto León
 */
public interface IGuardiaRepositorio {

    Optional<Guardia> obtenerGuardiaPorEstudiante(int idEstudiante) throws SQLException;

    List<HorarioGuardia> obtenerHorariosPorGuardia(int idGuardia) throws SQLException;
}
