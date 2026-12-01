package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.util.List;
import sgracme.dominio.pojo.Residencia;

/**
 * Define las operaciones de acceso a las residencias que los estudiantes
 * cursan en las áreas clínicas.
 *
 * @author Ignacio Calixto León
 */
public interface IResidenciaRepositorio {

    int contarEstudiantesPorAreaClinica(int idAreaClinica) throws SQLException;

    void registrarResidencias(List<Integer> idsEstudiantes, Residencia residencia)
            throws SQLException;
    
    boolean hasEstudiantesAsignados(int idAreaClinica) throws SQLException;
}
