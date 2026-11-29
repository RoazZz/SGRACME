package sgracme.dominio.contrato;

import java.sql.SQLException;
import sgracme.dominio.pojo.Personal;
import sgracme.dominio.pojo.Usuario;

/**
 * Define las operaciones para la gestion del Personal
 * @author Angel
 */
public interface IPersonalRepositorio {
    
    boolean validarPersonalDuplicado(Personal personal, Usuario usuario) throws SQLException;
    
    int registrarPersonal(Personal personal, Usuario usuario) throws SQLException;
  
    
}
