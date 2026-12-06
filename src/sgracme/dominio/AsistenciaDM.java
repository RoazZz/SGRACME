package sgracme.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import sgracme.dominio.contrato.IAsistenciaRepositorio;
import sgracme.dominio.pojo.Asistencia;
import sgracme.dominio.pojo.HorarioResidencia;
import sgracme.modelo.dao.AsistenciaDAO;
import sgracme.utilidad.FechaHoraSistema;

/**
 * Aplica las reglas de negocio del registro de asistencia normal y del
 * registro de asistencia extemporánea de un estudiante.
 *
 * @author Ignacio Calixto León
 */
public class AsistenciaDM {

    private final IAsistenciaRepositorio asistenciaRepositorio;
    private final ResidenciaDM residenciaDM;

    public AsistenciaDM() {
        this(new AsistenciaDAO(), new ResidenciaDM());
    }

    public AsistenciaDM(IAsistenciaRepositorio asistenciaRepositorio, ResidenciaDM residenciaDM) {
        this.asistenciaRepositorio = asistenciaRepositorio;
        this.residenciaDM = residenciaDM;
    }

    public List<Asistencia> obtenerAsistenciasDelDia(int idEstudiante, LocalDate fecha)
            throws RuntimeException {
        if (idEstudiante <= 0) {
            throw new IllegalArgumentException("El identificador del estudiante no es válido.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de consulta es obligatoria.");
        }
        return asistenciaRepositorio.obtenerAsistenciasPorEstudianteYFecha(idEstudiante, fecha);
    }

    public String determinarRegistroPendiente(List<Asistencia> asistenciasDelDia) {
        if (asistenciasDelDia == null) {
            throw new IllegalArgumentException("Se requieren las asistencias del día.");
        }

        if (!tieneEntrada(asistenciasDelDia)) {
            return Asistencia.ESTADO_ENTRADA;
        }
        if (!tieneSalida(asistenciasDelDia)) {
            return Asistencia.ESTADO_SALIDA;
        }
        return null;
    }

    public void validarRegistroNormal(int idEstudiante, LocalTime hora, String estado)
            throws RuntimeException {
                LocalDate hoy = FechaHoraSistema.hoy();
                List<HorarioResidencia> horarios =
                        residenciaDM.obtenerHorariosDeResidenciaVigente(idEstudiante, hoy);
                HorarioResidencia horarioDelDia = 
                        residenciaDM.buscarHorarioDelDia(horarios, hoy);

        if (horarioDelDia == null) {
            throw new IllegalStateException("No tiene un horario de residencia asignado para el "
                    + "día de hoy. Acuda con el personal administrativo");
        }
        
        List<Asistencia> asistenciasDelDia = obtenerAsistenciasDelDia(idEstudiante, hoy);
        validarQueNoEsteDuplicada(asistenciasDelDia, estado, "Su asistencia ya fue registrada");

        if (Asistencia.ESTADO_SALIDA.equals(estado) && !tieneEntrada(asistenciasDelDia)) {
            throw new IllegalStateException("Su asistencia ya fue registrada");
        }

        validarHoraContraElHorario(hora, estado, horarioDelDia);
    }

    public int registrarAsistenciaNormal(int idEstudiante, LocalTime hora, String estado)
            throws RuntimeException {
        Asistencia asistencia = new Asistencia();
        asistencia.setIdEstudiante(idEstudiante);
        asistencia.setFecha(FechaHoraSistema.hoy());
        asistencia.setHora(hora);
        asistencia.setEstado(estado);
        asistencia.setTipo(Asistencia.TIPO_NORMAL);
        return asistenciaRepositorio.registrarAsistencia(asistencia);
    }

    public void validarRegistroExtemporaneo(int idEstudiante, LocalDate fecha, LocalTime hora,
            String estado) throws RuntimeException {
        List<HorarioResidencia> horarios =
                residenciaDM.obtenerHorariosDeResidenciaVigente(idEstudiante, fecha);

        if (horarios.isEmpty()) {
            throw new IllegalStateException("La fecha ingresada no corresponde al periodo de la "
                    + "residencia del estudiante");
        }

        HorarioResidencia horarioDelDia = residenciaDM.buscarHorarioDelDia(horarios, fecha);
        if (horarioDelDia == null) {
            throw new IllegalStateException("La fecha ingresada no corresponde a un día de "
                    + "residencia del estudiante");
        }

        validarQueElEstudianteNoPuedaRegistrarla(fecha, horarioDelDia);

        List<Asistencia> asistenciasDelDia = obtenerAsistenciasDelDia(idEstudiante, fecha);
        validarQueNoEsteDuplicada(asistenciasDelDia, estado,
                String.format("El estudiante ya cuenta con un registro de %s en la fecha "
                        + "ingresada", estado));

        if (Asistencia.ESTADO_SALIDA.equals(estado)) {
            validarSalidaExtemporanea(asistenciasDelDia, hora);
        }
    }

    public int registrarAsistenciaExtemporanea(int idEstudiante, LocalDate fecha, LocalTime hora,
            String estado) throws RuntimeException {
        Asistencia asistencia = new Asistencia();
        asistencia.setIdEstudiante(idEstudiante);
        asistencia.setFecha(fecha);
        asistencia.setHora(hora);
        asistencia.setEstado(estado);
        asistencia.setTipo(Asistencia.TIPO_EXTEMPORANEA);
        return asistenciaRepositorio.registrarAsistencia(asistencia);
    }

    private void validarQueElEstudianteNoPuedaRegistrarla(LocalDate fecha,
            HorarioResidencia horarioDelDia) {
                boolean esHoy = FechaHoraSistema.hoy().equals(fecha);
        if (esHoy && residenciaDM.estaDentroDelHorario(horarioDelDia,
                FechaHoraSistema.horaActual())) {
            throw new IllegalStateException("La fecha capturada es el día de hoy y el estudiante "
                    + "todavía está dentro de su horario de residencia. El estudiante debe "
                    + "registrar su asistencia por sí mismo.");
        }
    }

    private void validarSalidaExtemporanea(List<Asistencia> asistenciasDelDia, LocalTime hora) {
        LocalTime horaDeEntrada = obtenerHoraDeEntrada(asistenciasDelDia);
        if (horaDeEntrada == null) {
            throw new IllegalStateException("No es posible registrar la salida porque el "
                    + "estudiante no tiene una entrada registrada en la fecha ingresada. "
                    + "Registre primero la entrada");
        }
        if (!hora.isAfter(horaDeEntrada)) {
            throw new IllegalStateException(String.format("La hora de salida debe ser posterior "
                    + "a la hora de entrada registrada (%s)", horaDeEntrada));
        }
    }

    private void validarQueNoEsteDuplicada(List<Asistencia> asistenciasDelDia, String estado,
            String mensaje) {
        boolean yaRegistrada = Asistencia.ESTADO_ENTRADA.equals(estado)
                ? tieneEntrada(asistenciasDelDia)
                : tieneSalida(asistenciasDelDia);
        if (yaRegistrada) {
            throw new IllegalStateException(mensaje);
        }
    }

    private void validarHoraContraElHorario(LocalTime hora, String estado,
            HorarioResidencia horarioDelDia) {
        LocalTime horaPermitida = Asistencia.ESTADO_ENTRADA.equals(estado)
                ? horarioDelDia.getHoraEntrada()
                : horarioDelDia.getHoraSalida();

        if (hora.isBefore(horaPermitida)) {
            throw new IllegalStateException("Aún no puede realizar su registro, por favor espere "
                    + "a la hora permitida");
        }
        if (hora.isAfter(horarioDelDia.getHoraSalida())) {
            throw new IllegalStateException("Registro fuera del horario permitido. Debe solicitar "
                    + "al personal administrativo registrar su asistencia de forma extemporánea");
        }
    }

    private boolean tieneEntrada(List<Asistencia> asistenciasDelDia) {
        for (Asistencia asistencia : asistenciasDelDia) {
            if (asistencia.isEntrada()) {
                return true;
            }
        }
        return false;
    }

    private boolean tieneSalida(List<Asistencia> asistenciasDelDia) {
        for (Asistencia asistencia : asistenciasDelDia) {
            if (asistencia.isSalida()) {
                return true;
            }
        }
        return false;
    }

    private LocalTime obtenerHoraDeEntrada(List<Asistencia> asistenciasDelDia) {
        for (Asistencia asistencia : asistenciasDelDia) {
            if (asistencia.isEntrada()) {
                return asistencia.getHora();
            }
        }
        return null;
    }
}