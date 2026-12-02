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

    List<AreaClinica> obtenerAreasClinicas() throws RuntimeException;

    List<AreaClinica> buscarAreasClinicasPorNombre(String nombre) throws RuntimeException;

    AreaClinica consultarAreaClinica(int idAreaClinica) throws SQLException;

    boolean isAreaClinicaDuplicada(String nombre, int idAreaClinica) throws SQLException;

    int actualizarAreaClinica(AreaClinica areaClinica) throws SQLException;

    int inactivarAreaClinica(int idAreaClinica) throws SQLException;
    
    int registrarAreaClinica(AreaClinica areaClinica) throws SQLException;
}
