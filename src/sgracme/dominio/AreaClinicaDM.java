package sgracme.dominio;

import sgracme.dominio.contrato.IAreaClinicaRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.AreaClinica;

/**
 * Aplica las reglas de negocio del registro de áreas clínicas.
 *
 * @author Alejandro González Lara
 */
public class AreaClinicaDM {

    private static final int LONGITUD_MAXIMA_NOMBRE = 255;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;

    private final IAreaClinicaRepositorio contrato;

    public AreaClinicaDM(IAreaClinicaRepositorio contrato) {
        this.contrato = contrato;
    }

    public int registrarAreaClinica(AreaClinica areaClinica) throws RuntimeException {
        validarDatosAreaClinica(areaClinica);

        String nombre = areaClinica.getNombre().trim();
        String descripcion = areaClinica.getDescripcion().trim();
        int limite = areaClinica.getLimiteEstudiantes();
        if (contrato.existeAreaClinicaDuplicadaParaRegistro(nombre)) {
            throw new IllegalArgumentException("Ya existe un área clínica activa con ese nombre.");
        }

        AreaClinica nuevaArea = new AreaClinica(0, nombre, descripcion, limite, Estado.ACTIVO);
        return contrato.registrarAreaClinica(nuevaArea);
    }

    public void validarDatosAreaClinica(AreaClinica areaClinica) {
        if (areaClinica == null) {
            throw new IllegalArgumentException("Faltan los datos del área clínica.");
        }
        validarTexto(areaClinica.getNombre(), LONGITUD_MAXIMA_NOMBRE, "nombre");
        validarTexto(areaClinica.getDescripcion(), LONGITUD_MAXIMA_DESCRIPCION, "descripción");
        if (areaClinica.getLimiteEstudiantes() < 1) {
            throw new IllegalArgumentException("El límite de estudiantes debe ser mayor o igual a 1.");
        }
    }

    private void validarTexto(String texto, int longitudMaxima, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Completa el campo " + campo + ".");
        }
        String textoLimpio = texto.trim();
        if (textoLimpio.codePointCount(0, textoLimpio.length()) > longitudMaxima) {
            throw new IllegalArgumentException("El campo " + campo
                    + " debe tener como máximo " + longitudMaxima + " caracteres.");
        }
    }
    
    public AreaClinica consultarAreaClinicaPorId(int idAreaClinica) throws RuntimeException {
        AreaClinica areaClinica = contrato.consultarAreaClinica(idAreaClinica);
        if (areaClinica == null) {
            throw new IllegalStateException("No se encontró el área clínica seleccionada.");
        }
        return areaClinica;
    }

    public int editarAreaClinica(AreaClinica areaClinica, int limiteRegistrado)
            throws RuntimeException {
        validarDatosAreaClinica(areaClinica);

        if (areaClinica.getLimiteEstudiantes() < limiteRegistrado) {
            throw new IllegalArgumentException(
                    "El límite de estudiantes debe ser mayor al registrado.");
        }

        String nombre = areaClinica.getNombre().trim();
        if (contrato.isAreaClinicaDuplicada(nombre, areaClinica.getIdAreaClinica())) {
            return 0;
        }

        AreaClinica areaActualizada = new AreaClinica(
                areaClinica.getIdAreaClinica(), nombre,
                areaClinica.getDescripcion().trim(),
                areaClinica.getLimiteEstudiantes(), Estado.ACTIVO);
        return contrato.actualizarAreaClinica(areaActualizada);
    }

    public int inactivarAreaClinica(int idAreaClinica) throws RuntimeException {
        return contrato.inactivarAreaClinica(idAreaClinica);
    }
}
