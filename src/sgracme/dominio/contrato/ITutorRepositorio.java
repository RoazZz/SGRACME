package sgracme.dominio.contrato;

import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Tutor;

/** Consultas de tutores para la asignación de estudiantes.
 * 
 * 
 * @author Alejandro González Lara
 */
public interface ITutorRepositorio {

    List<Tutor> listarTutoresActivos() throws RuntimeException;

    Optional<Tutor> obtenerTutorPorId(int idTutor) throws RuntimeException;
}