package sgracme.dominio;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import sgracme.dominio.contrato.IEstudianteRepositorio;
import sgracme.dominio.contrato.IRolRepositorio;
import sgracme.dominio.contrato.ITutorRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Tutor;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.modelo.dao.RolDAO;
import sgracme.modelo.dao.TutorDAO;
import sgracme.utilidad.Utilidades;

/**
 * Aplica las reglas de negocio del registro de estudiantes y de la asignación a tutores.
 *
 * @author Alejandro González Lara
 * @author Ignacio Calixto León
 */
public class EstudianteDM {

    private static final int LONGITUD_MINIMA_CONTRASENIA = 12;
    private static final int LONGITUD_MAXIMA_MATRICULA = 10;
    private static final int LONGITUD_MAXIMA_CORREO = 254;
    private static final int LONGITUD_TELEFONO = 10;
    private static final int LONGITUD_DE_SERIE_PROHIBIDA = 3;

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[\\w.%+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PATRON_MATRICULA = Pattern.compile("^[A-Za-z0-9]+$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]+$");
    private static final Pattern PATRON_DIGITO = Pattern.compile("[0-9]");
    private static final Pattern PATRON_MINUSCULA = Pattern.compile("[a-záéíóúüñ]");
    private static final Pattern PATRON_CARACTER_ESPECIAL =
            Pattern.compile("[^A-Za-z0-9áéíóúüñÁÉÍÓÚÜÑ]");

    private static final List<String> GENEROS =
            Arrays.asList("Masculino", "Femenino", "Otro");

    
    private final IRolRepositorio rolDAO = new RolDAO();
    private final IEstudianteRepositorio estudianteRepositorio;
    private final ITutorRepositorio tutorRepositorio;

    public EstudianteDM() {
        this(new EstudianteDAO(), new TutorDAO());
    }

    public EstudianteDM(IEstudianteRepositorio estudianteRepositorio,
            ITutorRepositorio tutorRepositorio) {
        this.estudianteRepositorio = estudianteRepositorio;
        this.tutorRepositorio = tutorRepositorio;
    }

    public List<String> obtenerGeneros() {
        return GENEROS;
    }

    public Usuario crearCuentaDeEstudiante(String nombreUsuario, String contrasenia)
            throws RuntimeException {
        Optional<Rol> rol = rolDAO.obtenerRolPorNombre(Rol.NOMBRE_ESTUDIANTE);
        if (!rol.isPresent()) {
            throw new IllegalStateException("No existe el rol de estudiante en la base de "
                    + "datos. Acuda con el coordinador.");
        }

        Usuario cuenta = new Usuario();
        cuenta.setNombreUsuario(nombreUsuario);
        cuenta.setContrasenia(Utilidades.generarCifradoSHA256(contrasenia));
        cuenta.setIdRol(rol.get().getIdRol());
        return cuenta;
    }
    
    public Usuario armarCuentaEditada(String nombreUsuario, String contrasenia) {
        Usuario cuenta = new Usuario();
        cuenta.setNombreUsuario(nombreUsuario);
        if (contrasenia != null && !contrasenia.isEmpty()) {
            cuenta.setContrasenia(Utilidades.generarCifradoSHA256(contrasenia));
        }
        return cuenta;
    }

    public boolean isMatriculaValida(String matricula) {
        return matricula != null
                && matricula.length() <= LONGITUD_MAXIMA_MATRICULA
                && PATRON_MATRICULA.matcher(matricula).matches();
    }

    public boolean isCorreoValido(String correo) {
        return correo != null
                && correo.length() <= LONGITUD_MAXIMA_CORREO
                && PATRON_CORREO.matcher(correo).matches();
    }

    public boolean isTelefonoValido(String telefono) {
        return telefono != null
                && telefono.length() == LONGITUD_TELEFONO
                && PATRON_TELEFONO.matcher(telefono).matches();
    }

    public boolean isContraseniaValida(String contrasenia) {
        if (contrasenia == null || contrasenia.length() < LONGITUD_MINIMA_CONTRASENIA) {
            return false;
        }
        if (!PATRON_DIGITO.matcher(contrasenia).find()
                || !PATRON_MINUSCULA.matcher(contrasenia).find()
                || !PATRON_CARACTER_ESPECIAL.matcher(contrasenia).find()) {
            return false;
        }
        return !tieneCaracteresSeriados(contrasenia);
    }

    public List<Tutor> listarTutoresActivos() throws RuntimeException {
        return tutorRepositorio.listarTutoresActivos();
    }

    public Tutor obtenerTutorParaAsignacion(int idTutor) throws RuntimeException {
        if (idTutor <= 0) {
            throw new IllegalArgumentException("El ID del tutor debe ser válido.");
        }

        Tutor tutor = consultarTutorRegistrado(idTutor);
        Rol rolTutor = rolDAO.obtenerRolPorNombre(Rol.NOMBRE_TUTOR)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el rol de tutor en la base de datos."));

        if (tutor.getEstado() != Estado.ACTIVO || tutor.getIdRol() != rolTutor.getIdRol()) {
            throw new IllegalStateException("Selecciona un tutor activo.");
        }
        return tutor;
    }

    public List<Estudiante> obtenerEstudiantesDisponiblesParaTutor(int idTutor)
            throws RuntimeException {
        obtenerTutorParaAsignacion(idTutor);
        return estudianteRepositorio.obtenerEstudiantesDisponiblesParaTutor(idTutor);
    }

    public Map<Integer, Tutor> validarAsignacionTutor(int idTutor,
            List<Estudiante> estudiantesSeleccionados) throws RuntimeException {
        Map<Integer, Integer> seleccion = validarSeleccionTutor(idTutor,
                estudiantesSeleccionados);
        Map<Integer, Tutor> reasignaciones = new LinkedHashMap<>();
        Map<Integer, Tutor> tutoresConsultados = new HashMap<>();

        for (Map.Entry<Integer, Integer> estudiante : seleccion.entrySet()) {
            Integer idTutorAnterior = estudiante.getValue();
            if (idTutorAnterior != null) {
                Tutor tutorAnterior = tutoresConsultados.computeIfAbsent(idTutorAnterior,
                        id -> consultarTutorRegistrado(id));
                reasignaciones.put(estudiante.getKey(), tutorAnterior);
            }
        }
        return reasignaciones;
    }

    public void asignarEstudiantesATutor(int idTutor, List<Estudiante> estudiantesSeleccionados)
            throws RuntimeException {
        Map<Integer, Integer> seleccion = validarSeleccionTutor(idTutor,
                estudiantesSeleccionados);
        estudianteRepositorio.asignarTutor(idTutor, seleccion);
    }

    private Tutor consultarTutorRegistrado(int idTutor) {
        return tutorRepositorio.obtenerTutorPorId(idTutor)
                .orElseThrow(() -> new IllegalStateException(
                        "El tutor con ID " + idTutor + " no existe."));
    }

    private Map<Integer, Integer> validarSeleccionTutor(int idTutor,
            List<Estudiante> estudiantesSeleccionados) {
        if (estudiantesSeleccionados == null || estudiantesSeleccionados.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un estudiante.");
        }

        Map<Integer, Integer> seleccion = new LinkedHashMap<>();
        for (Estudiante estudiante : estudiantesSeleccionados) {
            if (estudiante == null || estudiante.getIdEstudiante() <= 0
                    || seleccion.containsKey(estudiante.getIdEstudiante())) {
                throw new IllegalArgumentException("Hay estudiantes inválidos o repetidos.");
            }
            seleccion.put(estudiante.getIdEstudiante(), estudiante.getIdTutor());
        }

        List<Estudiante> disponibles = obtenerEstudiantesDisponiblesParaTutor(idTutor);
        Map<Integer, Integer> tutoresActuales = new HashMap<>();
        for (Estudiante estudiante : disponibles) {
            tutoresActuales.put(estudiante.getIdEstudiante(), estudiante.getIdTutor());
        }

        for (Map.Entry<Integer, Integer> estudiante : seleccion.entrySet()) {
            int idEstudiante = estudiante.getKey();
            if (!tutoresActuales.containsKey(idEstudiante)
                    || !Objects.equals(estudiante.getValue(), tutoresActuales.get(idEstudiante))) {
                throw new IllegalStateException("El estudiante con ID " + idEstudiante
                        + " ya no está disponible con los datos seleccionados.");
            }
        }
        return seleccion;
    }

    private boolean tieneCaracteresSeriados(String contrasenia) {
        int caracteresSeguidos = 1;
        for (int posicion = 1; posicion < contrasenia.length(); posicion++) {
            int diferencia = contrasenia.charAt(posicion) - contrasenia.charAt(posicion - 1);
            if (diferencia == 1 || diferencia == -1) {
                caracteresSeguidos++;
                if (caracteresSeguidos >= LONGITUD_DE_SERIE_PROHIBIDA) {
                    return true;
                }
            } else {
                caracteresSeguidos = 1;
            }
        }
        return false;
    }
}