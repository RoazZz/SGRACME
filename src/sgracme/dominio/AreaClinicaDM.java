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
        if (areaClinica == null) {
            throw new IllegalArgumentException("Faltan los datos del área clínica.");
        }

        String nombre = validarTexto(areaClinica.getNombre(), LONGITUD_MAXIMA_NOMBRE, "nombre");
        String descripcion = validarTexto(areaClinica.getDescripcion(),
                LONGITUD_MAXIMA_DESCRIPCION, "descripción");
        int limite = areaClinica.getLimiteEstudiantes();
        if (limite < 1) {
            throw new IllegalArgumentException("El límite de estudiantes debe ser mayor o igual a 1.");
        }
        if (contrato.existeAreaClinicaDuplicadaParaRegistro(nombre)) {
            throw new IllegalArgumentException("Ya existe un área clínica activa con ese nombre.");
        }

        AreaClinica nuevaArea = new AreaClinica(0, nombre, descripcion, limite, Estado.ACTIVO);
        return contrato.registrarAreaClinica(nuevaArea);
    }

    private String validarTexto(String texto, int longitudMaxima, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Completa el campo " + campo + ".");
        }
        String textoLimpio = texto.trim();
        if (textoLimpio.codePointCount(0, textoLimpio.length()) > longitudMaxima) {
            throw new IllegalArgumentException("El campo " + campo
                    + " debe tener como máximo " + longitudMaxima + " caracteres.");
        }
        return textoLimpio;
    }
}
