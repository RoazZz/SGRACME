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
import java.util.Optional;
import java.util.regex.Pattern;
import sgracme.dominio.contrato.IRolRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.dao.RolDAO;
import sgracme.utilidad.Utilidades;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aplica las reglas de negocio de la consulta y registro de personal.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Alejandro González Lara
 */
public class PersonalDM {

    private static final int LONGITUD_CONTRASENIA = 12;
    private static final int LONGITUD_MAXIMA_USUARIO = 50;
    private static final int LONGITUD_MAXIMA_NUMERO_PERSONAL = 10;
    private static final int LONGITUD_MAXIMA_NOMBRE = 150;
    private static final int LONGITUD_MAXIMA_APELLIDO = 50;
    private static final int LONGITUD_MAXIMA_CORREO = 254;
    private static final int LONGITUD_MAXIMA_TELEFONO = 20;
    private static final Pattern PATRON_CONTRASENIA = Pattern.compile("^[A-Za-z0-9]{"+ LONGITUD_CONTRASENIA +"}$");
    
    private final IRolRepositorio rolRepositorio = new RolDAO();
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
    
    public boolean isContraseniaValida(String contrasenia) {
        if (contrasenia == null
                || !PATRON_CONTRASENIA.matcher(contrasenia).matches()) {
            return false;
        }

        return !tieneCaracteresSeriados(contrasenia);
    }

    private boolean tieneCaracteresSeriados(String contrasenia) {
        int caracteresSeguidos = 1;

        for (int posicion = 1; posicion < contrasenia.length(); posicion++) {
            int diferencia = contrasenia.charAt(posicion)
                    - contrasenia.charAt(posicion - 1);

            if (diferencia == 1 || diferencia == -1) {
                caracteresSeguidos++;

                if (caracteresSeguidos >= 3) {
                    return true;
                }
            } else {
                caracteresSeguidos = 1;
            }
        }

        return false;
    }
    
    private Usuario crearCuentaDePersonal(String nombreUsuario,
            String contrasenia, String nombreRol) {

        Optional<Rol> rol = rolRepositorio.obtenerRolPorNombre(nombreRol);

        Rol rolEncontrado = rol.orElseThrow(
                () -> new IllegalStateException(
                        "El rol seleccionado no existe en el sistema.")
        );

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setContrasenia(Utilidades.generarCifradoSHA256(contrasenia));
        usuario.setIdRol(rolEncontrado.getIdRol());

        return usuario;
    }
    
    public int registrarPersonal(PersonalDTO datosRegistro) {

        if (datosRegistro == null
                || datosRegistro.getPersonal() == null
                || datosRegistro.getUsuario() == null
                || datosRegistro.getRol() == null) {
            throw new IllegalArgumentException(
                    "Los datos del personal están incompletos.");
        }

        Map<String, String> errores = validarRegistroPersonal(datosRegistro);

        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(
                    errores.values().iterator().next());
        }

        Personal personal = datosRegistro.getPersonal();
        Usuario datosUsuario = datosRegistro.getUsuario();

        personal.setNombre(personal.getNombre().trim());
        personal.setApellidoPaterno(personal.getApellidoPaterno().trim());

        personal.setNumeroPersonal(personal.getNumeroPersonal().trim());
        personal.setTelefono(personal.getTelefono().trim());
        personal.setCorreo(personal.getCorreo().trim());

        String apellidoMaterno = personal.getApellidoMaterno();

        personal.setApellidoMaterno(
                apellidoMaterno == null || apellidoMaterno.trim().isEmpty()
                ? null
                : apellidoMaterno.trim()
        );

        String nombreUsuario = datosUsuario.getNombreUsuario().trim();
        String nombreRol = datosRegistro.getRol().getNombreRol()
                .trim().toLowerCase(Locale.ROOT);

        Usuario usuario = crearCuentaDePersonal(
                nombreUsuario,
                datosUsuario.getContrasenia(),
                nombreRol
        );

        personal.setEstado(Estado.ACTIVO);
        datosRegistro.setUsuario(usuario);

        if (personalRepositorio.isPersonalDuplicado(datosRegistro)) {
            return 0;
        }

        return personalRepositorio.registrarPersonal(datosRegistro);
    }
    
    public Map<String, String> validarRegistroPersonal(PersonalDTO datosRegistro) {

        Map<String, String> errores = new LinkedHashMap<>();

        if (datosRegistro == null
                || datosRegistro.getPersonal() == null
                || datosRegistro.getUsuario() == null
                || datosRegistro.getRol() == null) {
            throw new IllegalArgumentException(
                    "Los datos del personal están incompletos.");
        }

        Personal personal = datosRegistro.getPersonal();
        Usuario usuario = datosRegistro.getUsuario();

        validarCampoObligatorio(errores, "nombre",
                personal.getNombre(), "Nombre");

        validarCampoObligatorio(errores, "apellidoPaterno",
                personal.getApellidoPaterno(), "Apellido paterno");

        validarCampoObligatorio(errores, "numeroPersonal",
                personal.getNumeroPersonal(), "Número de personal");

        validarCampoObligatorio(errores, "usuario",
                usuario.getNombreUsuario(), "Usuario");

        validarCampoObligatorio(errores, "contrasenia",
                usuario.getContrasenia(), "Contraseña");

        validarCampoObligatorio(errores, "telefono",
                personal.getTelefono(), "Teléfono");

        validarCampoObligatorio(errores, "correo",
                personal.getCorreo(), "Correo");

        validarCampoObligatorio(errores, "rol",
                datosRegistro.getRol().getNombreRol(), "Rol");

        // Validar longitudes.
        validarLongitud(errores, "nombre",
                personal.getNombre(), LONGITUD_MAXIMA_NOMBRE);

        validarLongitud(errores, "apellidoPaterno",
                personal.getApellidoPaterno(), LONGITUD_MAXIMA_APELLIDO);

        validarLongitud(errores, "apellidoMaterno",
                personal.getApellidoMaterno(), LONGITUD_MAXIMA_APELLIDO);

        validarLongitud(errores, "numeroPersonal",
                personal.getNumeroPersonal(), LONGITUD_MAXIMA_NUMERO_PERSONAL);

        validarLongitud(errores, "usuario",
                usuario.getNombreUsuario(), LONGITUD_MAXIMA_USUARIO);

        validarLongitud(errores, "telefono",
                personal.getTelefono(), LONGITUD_MAXIMA_TELEFONO);

        validarLongitud(errores, "correo",
                personal.getCorreo(), LONGITUD_MAXIMA_CORREO);

        // Validar contraseña únicamente si fue proporcionada.
        if (usuario.getContrasenia() != null
                && !usuario.getContrasenia().trim().isEmpty()
                && !isContraseniaValida(usuario.getContrasenia())) {

            errores.put("contrasenia",
                    "La contraseña debe tener 12 caracteres alfanuméricos y no estar seriada.");
        }

        return errores;
    }

    private void validarLongitud(Map<String, String> errores,
            String nombreCampo, String valor, int longitudMaxima) {

        if (valor != null && valor.trim().length() > longitudMaxima) {
            errores.put(nombreCampo,
                    "El campo no debe superar los " + longitudMaxima + " caracteres.");
        }
    }

    private void validarCampoObligatorio(Map<String, String> errores,
            String nombreCampo, String valor, String descripcionCampo) {

        if (valor == null || valor.trim().isEmpty()) {
            errores.put(nombreCampo,
                    "El campo " + descripcionCampo + " es obligatorio.");
        }
    }
    
}