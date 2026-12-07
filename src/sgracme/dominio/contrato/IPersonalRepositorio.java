package sgracme.dominio.contrato;

import java.util.List;
import sgracme.dominio.dto.PersonalDTO;

/**
 * Define operaciones de acceso a Personal para los casos de uso del equipo.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Alejandro González Lara
 */
public interface IPersonalRepositorio {

    boolean isPersonalDuplicado(PersonalDTO personalDTO) throws RuntimeException;
    
    boolean isPersonalEditadoDuplicado(PersonalDTO personalDTO) throws RuntimeException;

    int registrarPersonal(PersonalDTO personalDTO) throws RuntimeException;

    PersonalDTO consultarPersonal(int idPersonal) throws RuntimeException;

    int actualizarPersonal(PersonalDTO personalDTO) throws RuntimeException;

    int inactivarPersonal(int idPersonal) throws RuntimeException;

    List<PersonalDTO> consultarPersonal() throws RuntimeException;

    List<PersonalDTO> buscarPersonal(String criterio) throws RuntimeException;

    List<PersonalDTO> filtrarPersonalPorRol(String nombreRol) throws RuntimeException;
}
