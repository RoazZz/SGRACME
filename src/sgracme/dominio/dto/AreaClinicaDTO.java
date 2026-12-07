package sgracme.dominio.dto;

import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.AreaClinica;

/**
 * Reune un area clinica con el cupo que todavia tiene disponible, para que la
 * consulta del catalogo lo muestre sin volver a preguntarle a la base de datos.
 *
 * @author Ignacio Calixto Leon
 */
public class AreaClinicaDTO {

    private final AreaClinica areaClinica;
    private final int cupoDisponible;

    public AreaClinicaDTO(AreaClinica areaClinica, int cupoDisponible) {
        this.areaClinica = areaClinica;
        this.cupoDisponible = cupoDisponible;
    }

    public AreaClinica getAreaClinica() {
        return areaClinica;
    }

    public int getCupoDisponible() {
        return cupoDisponible;
    }

    public String getNombre() {
        return areaClinica.getNombre();
    }

    public String getDescripcion() {
        return areaClinica.getDescripcion();
    }

    public int getLimiteEstudiantes() {
        return areaClinica.getLimiteEstudiantes();
    }

    public Estado getEstado() {
        return areaClinica.getEstado();
    }
}