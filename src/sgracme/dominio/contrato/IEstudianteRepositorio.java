package sgracme.dominio.contrato;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import sgracme.dominio.dto.EstudianteDTO;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Usuario;

/**
 * Define operaciones de acceso a estudiantes para los casos de uso del equipo.
 *
 * @author Alejandro González Lara
 * @author Ignacio Calixto León
 */
public interface IEstudianteRepositorio {

    Optional<Estudiante> obtenerEstudiantePorId(int idEstudiante) throws RuntimeException;

    List<Estudiante> buscarEstudiantesPorMatricula(String matricula) throws RuntimeException;

    List<Estudiante> obtenerEstudiantesDuplicados(Estudiante estudiante) throws RuntimeException;

    boolean existeNombreUsuario(String nombreUsuario, int idUsuario) throws RuntimeException;

    Optional<Usuario> obtenerCuentaDelEstudiante(int idUsuario) throws RuntimeException;
    
    List<Estudiante> obtenerEstudiantesDisponiblesParaAreaClinica() throws RuntimeException;

    int registrarEstudiante(Estudiante estudiante, Usuario usuario) throws RuntimeException;

    boolean editarEstudiante(Estudiante estudiante, Usuario usuario)
            throws RuntimeException;
    
    boolean inactivarEstudiante(int idEstudiante) throws RuntimeException;

    List<EstudianteDTO> consultarEstudiantes() throws RuntimeException;

    List<AreaClinica> obtenerAreasClinicasDisponiblesParaFiltro()
        throws RuntimeException;

    List<EstudianteDTO> consultarEstudiantesPorAreaClinica(int idAreaClinica)
        throws RuntimeException;

    void asignarTutor(int idTutor, Map<Integer, Integer> tutoresAnteriores)
        throws RuntimeException;

    List<Estudiante> obtenerEstudiantesDisponiblesParaTutor(int idTutor)
        throws RuntimeException;

    List<Estudiante> obtenerEstudiantesDisponiblesParaCurso(int idCurso)
        throws RuntimeException;

    List<Estudiante> buscarEstudiantesDisponiblesParaCurso(int idCurso, String criterio)
        throws RuntimeException;
}