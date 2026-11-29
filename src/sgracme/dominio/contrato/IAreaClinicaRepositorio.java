package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.util.List;
import sgracme.dominio.pojo.AreaClinica;

/**
 * Define las operaciones de acceso al catálogo de áreas clínicas.
 *
 * @author Ignacio Calixto León
 */
public interface IAreaClinicaRepositorio {

    List<AreaClinica> obtenerAreasClinicas() throws SQLException;

    List<AreaClinica> buscarAreasClinicasPorNombre(String nombre) throws SQLException;
}
