package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Define las operaciones de acceso a las residencias que los estudiantes
 * cursan en las áreas clínicas.
 *
 * @author Ignacio Calixto León
 */
public interface IResidenciaRepositorio {

    int contarEstudiantesPorAreaClinica(int idAreaClinica) throws SQLException;

    void registrarResidencias(int idAreaClinica, List<Integer> idsEstudiantes,
            LocalDate fechaInicio, LocalDate fechaFin) throws SQLException;
}
