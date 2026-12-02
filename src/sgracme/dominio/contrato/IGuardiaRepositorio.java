package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.util.List;
import sgracme.dominio.dto.GuardiaDTO;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;

/**
 * Define las operaciones de acceso a las guardias de un estudiante y a sus horarios.
 *
 * @author Ignacio Calixto León
 */
public interface IGuardiaRepositorio {

    List<Guardia> obtenerGuardiasPorEstudiante(int idEstudiante) throws RuntimeException;

    List<HorarioGuardia> obtenerHorariosPorEstudiante(int idEstudiante) throws RuntimeException;

    GuardiaDTO consultarGuardia(int idGuardia) throws SQLException;

    boolean isGuardiaDuplicada(GuardiaDTO guardiaDTO) throws SQLException;

    int actualizarGuardia(GuardiaDTO guardiaDTO) throws SQLException;

    boolean hasEstudiantesAsignados(int idGuardia) throws SQLException;

    int inactivarGuardia(int idGuardia) throws SQLException;
    
    int registrarGuardia(GuardiaDTO guardiaDTO) throws SQLException;
}
