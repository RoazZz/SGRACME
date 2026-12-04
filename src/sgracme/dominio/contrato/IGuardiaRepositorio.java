package sgracme.dominio.contrato;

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

    GuardiaDTO consultarGuardia(int idGuardia) throws RuntimeException;

    boolean isGuardiaDuplicada(GuardiaDTO guardiaDTO) throws RuntimeException;

    boolean existeGuardiaDuplicadaParaRegistro(GuardiaDTO guardiaDTO) throws RuntimeException;

    int actualizarGuardia(GuardiaDTO guardiaDTO) throws RuntimeException;

    boolean hasEstudiantesAsignados(int idGuardia) throws RuntimeException;

    int inactivarGuardia(int idGuardia) throws RuntimeException;
    
    int registrarGuardia(GuardiaDTO guardiaDTO) throws RuntimeException;
}
