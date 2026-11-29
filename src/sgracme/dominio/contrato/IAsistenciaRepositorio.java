package sgracme.dominio.contrato;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import sgracme.dominio.pojo.Asistencia;

/**
 * Define las operaciones de acceso a los registros de asistencia.
 *
 * @author Ignacio Calixto León
 */
public interface IAsistenciaRepositorio {

    List<Asistencia> obtenerAsistenciasPorEstudianteYFecha(int idEstudiante, LocalDate fecha)
            throws SQLException;

    int registrarAsistencia(Asistencia asistencia) throws SQLException;
}
