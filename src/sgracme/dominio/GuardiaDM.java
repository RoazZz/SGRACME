package sgracme.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import sgracme.dominio.contrato.IGuardiaRepositorio;
import sgracme.dominio.dto.GuardiaDTO;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;

/**
 * Aplica las reglas de negocio del registro y edición de guardias.
 *
 * Angel de Jesús Rodríguez Espinosa
 * @author Alejandro González Lara
 */
public class GuardiaDM {

    private final IGuardiaRepositorio contrato;

    public GuardiaDM(IGuardiaRepositorio contrato) {
        this.contrato = contrato;
    }

    public int registrarGuardia(GuardiaDTO guardiaDTO) throws RuntimeException {
        validarDatosGuardia(guardiaDTO);
        if (contrato.existeGuardiaDuplicadaParaRegistro(guardiaDTO)) {
            throw new IllegalArgumentException("Ya existe una guardia activa con esos datos y horarios.");
        }
        return contrato.registrarGuardia(guardiaDTO);
    }
    
    public GuardiaDTO consultarGuardiaPorId(int idGuardia) throws RuntimeException {
        GuardiaDTO guardiaDTO = contrato.consultarGuardia(idGuardia);
        if (guardiaDTO == null) {
            throw new IllegalStateException("No se encontró la guardia seleccionada.");
        }
        return guardiaDTO;
    }

    public int editarGuardia(GuardiaDTO guardiaDTO) throws RuntimeException {
        validarDatosGuardia(guardiaDTO);
        if (contrato.isGuardiaDuplicada(guardiaDTO)) {
            return 0;
        }
        return contrato.actualizarGuardia(guardiaDTO);
    }

    public boolean tieneEstudiantesAsignados(int idGuardia) throws RuntimeException {
        return contrato.hasEstudiantesAsignados(idGuardia);
    }

    public int inactivarGuardia(int idGuardia) throws RuntimeException {
        return contrato.inactivarGuardia(idGuardia);
    }

    public void validarDatosGuardia(GuardiaDTO datos) {
        if (datos == null || datos.getGuardia() == null) {
            throw new IllegalArgumentException("Faltan los datos de la guardia.");
        }
        Guardia guardia = datos.getGuardia();
        String tipo = guardia.getTipo() == null ? "" : guardia.getTipo().trim();
        if (tipo.isEmpty() || tipo.codePointCount(0, tipo.length()) > 255) {
            throw new IllegalArgumentException("El tipo debe tener entre 1 y 255 caracteres.");
        }
        validarHorariosGuardia(guardia.getFechaInicio(), guardia.getFechaFin(), datos.getHorarios());
    }

    public void validarHorariosGuardia(LocalDate inicio, LocalDate fin,
            List<HorarioGuardia> horarios) {
        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new IllegalArgumentException("El periodo de la guardia es inválido.");
        }
        if (horarios == null || horarios.isEmpty()) {
            throw new IllegalArgumentException("La guardia requiere al menos un horario.");
        }

        Map<LocalDateTime, LocalDateTime> turnos = new TreeMap<>();
        long diasPeriodo = ChronoUnit.DAYS.between(inicio, fin);
        for (HorarioGuardia horario : horarios) {
            if (horario == null || horario.getDiaSemana() == null
                    || horario.getHoraInicio() == null || horario.getHoraFin() == null) {
                throw new IllegalArgumentException("Completa el día y las horas de cada horario.");
            }
            LocalTime entrada = horario.getHoraInicio();
            LocalTime salida = horario.getHoraFin();
            if (entrada.equals(salida) || entrada.getNano() != 0 || salida.getNano() != 0) {
                throw new IllegalArgumentException("Indica horas distintas con precisión de segundos.");
            }
            // DiaSemana está ordenado de lunes a domingo, igual que DayOfWeek.
            int dia = horario.getDiaSemana().ordinal() + 1;
            int primerDia = Math.floorMod(dia - inicio.getDayOfWeek().getValue(), 7);
            boolean nocturno = salida.isBefore(entrada);
            if (primerDia > diasPeriodo || (nocturno && dia == fin.getDayOfWeek().getValue())) {
                throw new IllegalArgumentException("El turno completo debe quedar dentro del periodo.");
            }

            // Ocho días cubren el patrón semanal y el cruce de su última noche.
            for (int offset = primerDia; offset <= Math.min(7L, diasPeriodo); offset += 7) {
                LocalDate fecha = inicio.plusDays(offset);
                LocalDate fechaSalida = nocturno ? fecha.plusDays(1) : fecha;
                if (turnos.put(fecha.atTime(entrada), fechaSalida.atTime(salida)) != null) {
                    throw new IllegalArgumentException("Dos horarios comienzan al mismo tiempo.");
                }
            }
        }
        LocalDateTime salidaAnterior = null;
        for (Map.Entry<LocalDateTime, LocalDateTime> turno : turnos.entrySet()) {
            if (salidaAnterior != null && turno.getKey().isBefore(salidaAnterior)) {
                throw new IllegalArgumentException("Dos horarios de la guardia se traslapan.");
            }
            salidaAnterior = turno.getValue();
        }
    }
}
