package sgracme.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import sgracme.dominio.contrato.IPersonalRepositorio;
import sgracme.dominio.contrato.ITutorRepositorio;
import sgracme.dominio.dto.PersonalConsultaDTO;
import sgracme.dominio.dto.PersonalDTO;
import sgracme.dominio.pojo.Personal;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Tutor;

/**
 * Aplica las reglas de negocio de la consulta de personal.
 *
 * @author Alejandro González Lara
 */
public class PersonalDM {

    private final IPersonalRepositorio personalRepositorio;
    private final ITutorRepositorio tutorRepositorio;

    public PersonalDM(IPersonalRepositorio personalRepositorio,
            ITutorRepositorio tutorRepositorio) {
        this.personalRepositorio = personalRepositorio;
        this.tutorRepositorio = tutorRepositorio;
    }

    public List<PersonalConsultaDTO> consultarPersonal() throws RuntimeException {
        return combinarResultados(
                personalRepositorio.consultarPersonal(),
                tutorRepositorio.listarTutoresActivos()
        );
    }

    public List<PersonalConsultaDTO> buscarPersonal(String criterio) throws RuntimeException {
        String criterioLimpio = criterio == null ? "" : criterio.trim();

        if (criterioLimpio.isEmpty()) {
            return consultarPersonal();
        }

        return combinarResultados(
                personalRepositorio.buscarPersonal(criterioLimpio),
                tutorRepositorio.buscarTutoresActivos(criterioLimpio)
        );
    }

    public List<PersonalConsultaDTO> filtrarPersonalPorRol(String nombreRol)
            throws RuntimeException {
        String rol = nombreRol == null ? "" : nombreRol.trim().toLowerCase(Locale.ROOT);

        if (Rol.NOMBRE_TUTOR.equals(rol)) {
            return combinarResultados(
                    Collections.emptyList(),
                    tutorRepositorio.listarTutoresActivos()
            );
        }

        if (!Rol.NOMBRE_PERSONAL_ADMINISTRATIVO.equals(rol)
                && !Rol.NOMBRE_COORDINADOR.equals(rol)) {
            throw new IllegalArgumentException("Selecciona un rol válido.");
        }

        return combinarResultados(
                personalRepositorio.filtrarPersonalPorRol(rol),
                Collections.emptyList()
        );
    }

    private List<PersonalConsultaDTO> combinarResultados(List<PersonalDTO> listaPersonal,
            List<Tutor> tutores) {
        List<PersonalConsultaDTO> resultados = new ArrayList<>();

        for (PersonalDTO datos : listaPersonal) {
            Personal personal = datos.getPersonal();

            resultados.add(new PersonalConsultaDTO(
                    personal.getIdPersonal(),
                    null,
                    datos.getUsuario().getNombreUsuario(),
                    formarNombreCompleto(
                            personal.getNombre(),
                            personal.getApellidoPaterno(),
                            personal.getApellidoMaterno()
                    ),
                    personal.getNumeroPersonal(),
                    datos.getRol().getNombreRol(),
                    personal.getCorreo()
            ));
        }

        for (Tutor tutor : tutores) {
            resultados.add(new PersonalConsultaDTO(
                    null,
                    tutor.getIdTutor(),
                    null,
                    formarNombreCompleto(
                            tutor.getNombre(),
                            tutor.getApellidoPaterno(),
                            tutor.getApellidoMaterno()
                    ),
                    tutor.getNumeroPersonal(),
                    Rol.NOMBRE_TUTOR,
                    tutor.getCorreo()
            ));
        }

        resultados.sort(
                Comparator.comparing(
                        PersonalConsultaDTO::getNombreCompleto,
                        String.CASE_INSENSITIVE_ORDER
                )
                .thenComparing(PersonalConsultaDTO::getNombreRol)
                .thenComparing(PersonalConsultaDTO::getNumeroPersonal)
        );

        return resultados;
    }

    private String formarNombreCompleto(String nombre, String apellidoPaterno,
            String apellidoMaterno) {
        String nombreCompleto = nombre + " " + apellidoPaterno;

        if (apellidoMaterno != null && !apellidoMaterno.trim().isEmpty()) {
            nombreCompleto += " " + apellidoMaterno;
        }

        return nombreCompleto;
    }
}