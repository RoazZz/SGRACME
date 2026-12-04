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
import sgracme.dominio.contrato.IPersonalRepositorio;
import sgracme.dominio.contrato.IRolRepositorio;
import sgracme.dominio.dto.PersonalDTO;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Estudiante;
import sgracme.dominio.pojo.Personal;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.dao.EstudianteDAO;
import sgracme.modelo.dao.PersonalDAO;
import sgracme.modelo.dao.RolDAO;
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

    private static final String MENSAJE_ROL_INEXISTENTE =
            "No existe el rol de estudiante en la base de datos. Acuda con el coordinador.";

    private final IRolRepositorio rolDAO = new RolDAO();
    private final IEstudianteRepositorio estudianteRepositorio;
    private final IPersonalRepositorio personalRepositorio;

    public EstudianteDM() {
        this(new EstudianteDAO(), new PersonalDAO());
    }

    public EstudianteDM(IEstudianteRepositorio estudianteRepositorio,
            IPersonalRepositorio personalRepositorio) {
        this.estudianteRepositorio = estudianteRepositorio;
        this.personalRepositorio = personalRepositorio;
    }

    public List<String> obtenerGeneros() {
        return GENEROS;
    }

    public Usuario crearCuentaDeEstudiante(String matricula, String contrasenia)
            throws RuntimeException {
        Optional<Rol> rol = rolDAO.obtenerRolPorNombre(Rol.NOMBRE_ESTUDIANTE);
        if (!rol.isPresent()) {
            throw new IllegalStateException(MENSAJE_ROL_INEXISTENTE);
        }

        Usuario cuenta = new Usuario();
        cuenta.setNombreUsuario(matricula);
        cuenta.setContrasenia(Utilidades.generarCifradoSHA256(contrasenia));
        cuenta.setIdRol(rol.get().getIdRol());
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

    public Personal obtenerTutorParaAsignacion(int idPersonal) throws RuntimeException {
        if (idPersonal <= 0) {
            throw new IllegalArgumentException("El ID del tutor debe ser válido.");
        }

        PersonalDTO datos = consultarPersonalRegistrado(idPersonal);
        if (datos.getPersonal().getEstado() != Estado.ACTIVO
                || datos.getRol() == null
                || !Rol.NOMBRE_TUTOR.equals(datos.getRol().getNombreRol())) {
            throw new IllegalStateException("Selecciona un tutor activo.");
        }
        return datos.getPersonal();
    }

    public List<Estudiante> obtenerEstudiantesDisponiblesParaTutor(int idPersonal)
            throws RuntimeException {
        obtenerTutorParaAsignacion(idPersonal);
        return estudianteRepositorio.obtenerEstudiantesDisponiblesParaTutor(idPersonal);
    }

    public Map<Integer, Personal> validarAsignacionTutor(int idPersonal,
            List<Estudiante> estudiantesSeleccionados) throws RuntimeException {
        Map<Integer, Integer> seleccion = validarSeleccionTutor(idPersonal,
                estudiantesSeleccionados);
        Map<Integer, Personal> reasignaciones = new LinkedHashMap<>();
        Map<Integer, Personal> tutoresConsultados = new HashMap<>();

        for (Map.Entry<Integer, Integer> estudiante : seleccion.entrySet()) {
            Integer idTutorAnterior = estudiante.getValue();
            if (idTutorAnterior != null) {
                Personal tutorAnterior = tutoresConsultados.computeIfAbsent(idTutorAnterior,
                        id -> consultarPersonalRegistrado(id).getPersonal());
                reasignaciones.put(estudiante.getKey(), tutorAnterior);
            }
        }
        return reasignaciones;
    }

    public void asignarEstudiantesATutor(int idPersonal, List<Estudiante> estudiantesSeleccionados)
            throws RuntimeException {
        Map<Integer, Integer> seleccion = validarSeleccionTutor(idPersonal,
                estudiantesSeleccionados);
        estudianteRepositorio.asignarTutor(idPersonal, seleccion);
    }

    private PersonalDTO consultarPersonalRegistrado(int idPersonal) {
        PersonalDTO datos = personalRepositorio.consultarPersonal(idPersonal);
        if (datos == null || datos.getPersonal() == null) {
            throw new IllegalStateException("El personal con ID " + idPersonal + " no existe.");
        }
        return datos;
    }

    private Map<Integer, Integer> validarSeleccionTutor(int idPersonal,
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
            seleccion.put(estudiante.getIdEstudiante(), estudiante.getIdPersonal());
        }

        List<Estudiante> disponibles = obtenerEstudiantesDisponiblesParaTutor(idPersonal);
        Map<Integer, Integer> tutoresActuales = new HashMap<>();
        for (Estudiante estudiante : disponibles) {
            tutoresActuales.put(estudiante.getIdEstudiante(), estudiante.getIdPersonal());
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
