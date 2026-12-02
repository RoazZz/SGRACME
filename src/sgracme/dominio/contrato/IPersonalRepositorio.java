package sgracme.dominio.contrato;

import java.sql.SQLException;
import sgracme.dominio.dto.PersonalDTO;

/**
 * Define operaciones de acceso a Personal para los casos de uso del equipo.
 * @author Angel de Jesús Rodríguez Espinosa
 */
public interface IPersonalRepositorio {
    
    boolean isPersonalDuplicado(PersonalDTO personalDTO) throws SQLException;
    
    int registrarPersonal(PersonalDTO personalDTO) throws SQLException;
    
    PersonalDTO consultarPersonal(int idPersonal) throws SQLException;
    
    int actualizarPersonal(PersonalDTO personalDTO) throws SQLException;

    boolean hasTutoradosAsignados(int idPersonal) throws SQLException;

    int inactivarPersonal(int idPersonal) throws SQLException;

}
