package sgracme.dominio.contrato;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import sgracme.dominio.pojo.Constancia;

/**
 * Define las operaciones de persistencia para generar y validar constancias de curso.
 *
 * @author Alejandro González Lara
 */
public interface IConstanciaRepositorio {

    Optional<Constancia> obtenerConstanciaPorInscripcion(int idInscripcion)
            throws RuntimeException;

    boolean registrarConstancia(Constancia constancia) throws RuntimeException;

    List<DatosConstancia> obtenerConstanciasPendientes() throws RuntimeException;

    List<DatosConstancia> buscarConstanciasPendientes(String criterio) throws RuntimeException;

    Optional<DatosConstancia> obtenerDetalleConstanciaPendiente(int idConstancia)
            throws RuntimeException;

    boolean registrarValidacion(int idConstancia, String estadoValidacion)
            throws RuntimeException;

    final class DatosConstancia {

        private final Constancia constancia;
        private final int idEstudiante;
        private final String matricula;
        private final String nombreEstudiante;
        private final int idCurso;
        private final String nombreCurso;
        private final LocalDate fechaInicioCurso;
        private final LocalDate fechaFinCurso;

        public DatosConstancia(Constancia constancia, int idEstudiante, String matricula,
                String nombreEstudiante, int idCurso, String nombreCurso,
                LocalDate fechaInicioCurso, LocalDate fechaFinCurso) {
            this.constancia = constancia;
            this.idEstudiante = idEstudiante;
            this.matricula = matricula;
            this.nombreEstudiante = nombreEstudiante;
            this.idCurso = idCurso;
            this.nombreCurso = nombreCurso;
            this.fechaInicioCurso = fechaInicioCurso;
            this.fechaFinCurso = fechaFinCurso;
        }

        public Constancia getConstancia() {
            return constancia;
        }

        public int getIdEstudiante() {
            return idEstudiante;
        }

        public String getMatricula() {
            return matricula;
        }

        public String getNombreEstudiante() {
            return nombreEstudiante;
        }

        public int getIdCurso() {
            return idCurso;
        }

        public String getNombreCurso() {
            return nombreCurso;
        }

        public LocalDate getFechaInicioCurso() {
            return fechaInicioCurso;
        }

        public LocalDate getFechaFinCurso() {
            return fechaFinCurso;
        }
    }
}
