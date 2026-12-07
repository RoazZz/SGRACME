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
    private static final int LONGITUD_TELEFONO = 10;
    private static final int LONGITUD_MAXIMA_USUARIO = 50;
    private static final int LONGITUD_MAXIMA_NUMERO_PERSONAL = 10;
    private static final int LONGITUD_MAXIMA_NOMBRE = 150;
    private static final int LONGITUD_MAXIMA_APELLIDO = 50;
    private static final int LONGITUD_MAXIMA_CORREO = 254;
    private static final Pattern PATRON_NOMBRE = Pattern.compile("^\\p{L}+( \\p{L}+)*$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.%+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]{" + LONGITUD_TELEFONO + "}$");
    private static final Pattern PATRON_CONTRASENIA = Pattern.compile("^[A-Za-z0-9]{" + LONGITUD_CONTRASENIA + "}$");
    private static final String MENSAJE_CONTRASENIA = "La contraseña debe tener 12 caracteres alfanuméricos y no estar seriada.";
    private static final String MENSAJE_NOMBRE_INVALIDO = "Solo se permiten letras y espacios.";
    private static final String MENSAJE_CORREO_INVALIDO = "Correo electrónico inválido.";
    private static final String MENSAJE_TELEFONO_INVALIDO = "El teléfono debe tener 10 dígitos.";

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

    public boolean isNombreValido(String nombre) {
        return nombre != null && PATRON_NOMBRE.matcher(nombre.trim()).matches();
    }

    public boolean isCorreoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    public boolean isTelefonoValido(String telefono) {
        return telefono != null && PATRON_TELEFONO.matcher(telefono.trim()).matches();
    }

    public boolean isContraseniaValida(String contrasenia) {
        if (contrasenia == null
                || !PATRON_CONTRASENIA.matcher(contrasenia).matches()) {
            return false;
        }

        return !tieneCaracteresSeriados(contrasenia);
    }

    private boolean tieneCaracteresSeriados(String contrasenia) {
        for (int posicion = 2; posicion < contrasenia.length(); posicion++) {
            int primera = contrasenia.charAt(posicion - 2);
            int segunda = contrasenia.charAt(posicion - 1);
            int tercera = contrasenia.charAt(posicion);
            int paso = segunda - primera;

            if ((paso == 1 || paso == -1) && tercera - segunda == paso) {
                return true;
            }
        }

        return false;
    }

    public PersonalDTO consultarPersonalPorId(int idPersonal) throws RuntimeException {
        PersonalDTO personalDTO = personalRepositorio.consultarPersonal(idPersonal);

        if (personalDTO == null) {
            throw new IllegalStateException("No se encontró el personal seleccionado.");
        }
        return personalDTO;
    }

    public int editarPersonal(PersonalDTO datosEdicion) {
        Personal personal = datosEdicion.getPersonal();
        Usuario usuario = datosEdicion.getUsuario();

        personal.setNombre(personal.getNombre().trim());
        personal.setApellidoPaterno(personal.getApellidoPaterno().trim());

        String apellidoMaterno = personal.getApellidoMaterno();
        personal.setApellidoMaterno(
                apellidoMaterno == null || apellidoMaterno.trim().isEmpty()
                ? null
                : apellidoMaterno.trim()
        );

        personal.setCorreo(personal.getCorreo().trim());
        personal.setTelefono(personal.getTelefono().trim());

        Map<String, String> errores = new LinkedHashMap<>();
        validarFormatos(errores, personal);

        if (usuario.getContrasenia() != null
                && !isContraseniaValida(usuario.getContrasenia())) {
            errores.put("contrasenia", MENSAJE_CONTRASENIA);
        }

        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(errores.values().iterator().next());
        }

        if (usuario.getContrasenia() != null) {
            usuario.setContrasenia(Utilidades.generarCifradoSHA256(usuario.getContrasenia()));
        }

        if (personalRepositorio.isPersonalEditadoDuplicado(datosEdicion)) {
            return 0;
        }

        return personalRepositorio.actualizarPersonal(datosEdicion);
    }

    public int inactivarPersonal(int idPersonal) {
        return personalRepositorio.inactivarPersonal(idPersonal);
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

        validarLongitud(errores, "correo",
                personal.getCorreo(), LONGITUD_MAXIMA_CORREO);

        validarFormatos(errores, personal);

        if (usuario.getContrasenia() != null
                && !usuario.getContrasenia().trim().isEmpty()
                && !isContraseniaValida(usuario.getContrasenia())) {
            errores.put("contrasenia", MENSAJE_CONTRASENIA);
        }

        return errores;
    }

    private void validarFormatos(Map<String, String> errores, Personal personal) {
        if (!isNombreValido(personal.getNombre())) {
            errores.putIfAbsent("nombre", MENSAJE_NOMBRE_INVALIDO);
        }

        if (!isNombreValido(personal.getApellidoPaterno())) {
            errores.putIfAbsent("apellidoPaterno", MENSAJE_NOMBRE_INVALIDO);
        }

        String apellidoMaterno = personal.getApellidoMaterno();

        if (apellidoMaterno != null && !apellidoMaterno.trim().isEmpty()
                && !isNombreValido(apellidoMaterno)) {
            errores.putIfAbsent("apellidoMaterno", MENSAJE_NOMBRE_INVALIDO);
        }

        if (!isCorreoValido(personal.getCorreo())) {
            errores.putIfAbsent("correo", MENSAJE_CORREO_INVALIDO);
        }

        if (!isTelefonoValido(personal.getTelefono())) {
            errores.putIfAbsent("telefono", MENSAJE_TELEFONO_INVALIDO);
        }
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