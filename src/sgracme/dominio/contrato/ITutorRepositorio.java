package sgracme.dominio.contrato;

import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Tutor;

/**
 * Define las consultas de tutores registrados y disponibles para asignación.
 *
 * @author Alejandro González Lara
 */
public interface ITutorRepositorio {

    List<Tutor> listarTutoresActivos() throws RuntimeException;

    List<Tutor> buscarTutoresActivos(String criterio) throws RuntimeException;

    Optional<Tutor> obtenerTutorPorId(int idTutor) throws RuntimeException;
}