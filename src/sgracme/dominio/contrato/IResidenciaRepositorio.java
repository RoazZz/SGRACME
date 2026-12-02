package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.dominio.pojo.Residencia;

/**
 * Define las operaciones de acceso a las residencias que los estudiantes
 * cursan en las áreas clínicas y a sus horarios de cumplimiento.
 *
 * @author Ignacio Calixto León
 */
public interface IResidenciaRepositorio {

    int contarEstudiantesPorAreaClinica(int idAreaClinica) throws RuntimeException;

    void registrarResidencias(List<Integer> idsEstudiantes, Residencia residencia,
            List<HorarioResidencia> horarios) throws RuntimeException;

    List<HorarioResidencia> obtenerHorariosDeResidenciaVigente(int idEstudiante,
            LocalDate fecha) throws RuntimeException;

    boolean hasEstudiantesAsignados(int idAreaClinica) throws SQLException;
}