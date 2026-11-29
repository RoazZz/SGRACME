package sgracme.dominio.enumeracion;

/**
 * Enumeración que representa los dias de la semana para un horario
 * (horarios de Curso, Guardia y Residencia)
 * 
 * @author Angel de Jesús Rodríguez Espinosa
 */
public enum DiaSemana {
    LUNES("lunes"),
    MARTES("martes"),
    MIERCOLES("miercoles"),
    JUEVES("jueves"),
    VIERNES("viernes"),
    SABADO("sabado"),
    DOMINGO("domingo");

    private final String valorBaseDatos;

    DiaSemana(String valorBaseDatos) {
        this.valorBaseDatos = valorBaseDatos;
    }

    public String getValorBaseDatos() {
        return valorBaseDatos;
    }

    /*
    * Convierte el valor almacenado en la base de datos a su constante
    * correspondiente, garantiza que el estado pertenezca a los
    * valores definidos para el dominio.
    */
    public static DiaSemana obtenerPorValorBaseDatos(String valorBaseDatos) {
        for (DiaSemana dia : values()) {
            if (dia.valorBaseDatos.equals(valorBaseDatos)) {
                return dia;
            }
        }
        throw new IllegalArgumentException(
                "Valor de estado no válido: " + valorBaseDatos);
    }
}
