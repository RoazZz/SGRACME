package sgracme.dominio.contrato;

import java.util.List;
import sgracme.dominio.dto.AreaClinicaDTO;
import sgracme.dominio.pojo.AreaClinica;

/**
 * Define las operaciones de acceso al catálogo de áreas clínicas.
 *
 * @author Ignacio Calixto León
 */
public interface IAreaClinicaRepositorio {

    List<AreaClinicaDTO> obtenerAreasClinicas() throws RuntimeException;

    List<AreaClinicaDTO> buscarAreasClinicasPorNombre(String nombre)
            throws RuntimeException;

    AreaClinica consultarAreaClinica(int idAreaClinica) throws RuntimeException;

    boolean isAreaClinicaDuplicada(String nombre, int idAreaClinica) throws RuntimeException;

    boolean existeAreaClinicaDuplicadaParaRegistro(String nombre) throws RuntimeException;

    int actualizarAreaClinica(AreaClinica areaClinica) throws RuntimeException;

    int inactivarAreaClinica(int idAreaClinica) throws RuntimeException;
    
    int registrarAreaClinica(AreaClinica areaClinica) throws RuntimeException;
}