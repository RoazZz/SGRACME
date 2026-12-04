package sgracme.dominio;

import java.util.List;
import java.util.Locale;
import sgracme.dominio.contrato.IPersonalRepositorio;
import sgracme.dominio.dto.PersonalDTO;
import sgracme.dominio.pojo.Rol;

/**
 * Aplica las reglas de negocio de la consulta de personal.
 *
 * @author Alejandro González Lara
 */
public class PersonalDM {

    private final IPersonalRepositorio personalRepositorio;

    public PersonalDM(IPersonalRepositorio personalRepositorio) {
        this.personalRepositorio = personalRepositorio;
    }

    public List<PersonalDTO> consultarPersonal() throws RuntimeException {
        return personalRepositorio.consultarPersonal();
    }

    public List<PersonalDTO> buscarPersonal(String criterio) throws RuntimeException {
        String criterioLimpio = criterio == null ? "" : criterio.trim();

        if (criterioLimpio.isEmpty()) {
            return consultarPersonal();
        }

        return personalRepositorio.buscarPersonal(criterioLimpio);
    }

    public List<PersonalDTO> filtrarPersonalPorRol(String nombreRol)
            throws RuntimeException {
        String rol = nombreRol == null ? "" : nombreRol.trim().toLowerCase(Locale.ROOT);

        if (!Rol.NOMBRE_PERSONAL_ADMINISTRATIVO.equals(rol)
                && !Rol.NOMBRE_TUTOR.equals(rol)
                && !Rol.NOMBRE_COORDINADOR.equals(rol)) {
            throw new IllegalArgumentException("Selecciona un rol válido.");
        }

        return personalRepositorio.filtrarPersonalPorRol(rol);
    }
}