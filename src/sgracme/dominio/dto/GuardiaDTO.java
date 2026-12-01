package sgracme.dominio.dto;

import java.util.ArrayList;
import java.util.List;
import sgracme.dominio.pojo.Guardia;
import sgracme.dominio.pojo.HorarioGuardia;

/**
 * Centraliza la información de las guardias(Guardia y horarioGuardia)
 * 
 * @author Angel de Jesús Rodríguez Espinosa
 */
public class GuardiaDTO {
    private Guardia guardia;
    private List<HorarioGuardia> horarios;

    public GuardiaDTO() {
        this.horarios = new ArrayList<>();
    }

    public GuardiaDTO(Guardia guardia, List<HorarioGuardia> horarios) {
        this.guardia = guardia;
        this.horarios = horarios;
    }

    public Guardia getGuardia() {
        return guardia;
    }

    public void setGuardia(Guardia guardia) {
        this.guardia = guardia;
    }

    public List<HorarioGuardia> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<HorarioGuardia> horarios) {
        this.horarios = horarios;
    }
}
