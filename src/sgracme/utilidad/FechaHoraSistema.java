package sgracme.utilidad;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * Proporciona la fecha y la hora del sistema en la zona horaria de la unidad
 * médica, para que no dependan de la configuración del equipo donde se ejecuta.
 *
 * @author Ignacio Calixto León
 */
public final class FechaHoraSistema {

    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Mexico_City");

    private FechaHoraSistema() {
    }

    public static LocalDate hoy() {
        return LocalDate.now(ZONA_HORARIA);
    }

    public static LocalTime horaActual() {
        return LocalTime.now(ZONA_HORARIA);
    }

    public static LocalDateTime momentoActual() {
        return LocalDateTime.now(ZONA_HORARIA);
    }
}