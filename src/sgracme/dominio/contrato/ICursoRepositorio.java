package sgracme.dominio.contrato;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import sgracme.dominio.enumeracion.DiaSemana;
import sgracme.dominio.pojo.Curso;
import sgracme.dominio.pojo.HorarioCurso;

/**
 * Define las operaciones de acceso a los datos de los cursos.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Alejandro González Lara
 */
public interface ICursoRepositorio {

    List<Curso> obtenerCursos() throws RuntimeException;
    
    List<Curso> obtenerCursosActivos() throws RuntimeException;

    List<Curso> buscarCursosActivosPorNombre(String nombre) throws RuntimeException;

    Optional<Curso> obtenerCursoPorId(int idCurso) throws RuntimeException;

    int registrarCursoConHorarios(Curso curso, List<HorarioCurso> horarios) throws RuntimeException;

    boolean editarCursoConHorarios(Curso curso,
        Map<DiaSemana, HorarioCurso> horariosPorDia,
        ValidadorEdicion validador) throws RuntimeException;

    @FunctionalInterface
    interface ValidadorEdicion {
        void validar(Curso anterior, List<HorarioCurso> horariosGuardados, int inscritos);
    }
    boolean concluirCurso(int idCurso, LocalDate fechaActual) throws RuntimeException;
}

