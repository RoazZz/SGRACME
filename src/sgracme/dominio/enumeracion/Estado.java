package sgracme.dominio.enumeracion;

/**
 * Enumeración que representa el estado de alta de una entidad (Estudiante, Guardia, etc)
 * La inactivación es definitiva: un registro inactivo no se reactiva.
 * Por defecto al registrar una entidad tiene estado activo, el inactivar una entidad
 * tiene como objetivo la persistencia de sus datos pero ya no tiene acción sobre 
 * el sistema (eliminación lógica).
 * 
 * @author Angel de Jesús Rodríguez Espinosa
 */
public enum Estado {
    ACTIVO("activo"),
    INACTIVO("inactivo");

    private final String valorBaseDatos;

    Estado(String valorBaseDatos) {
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
    public static Estado obtenerPorValorBaseDatos(String valorBaseDatos) {
        for (Estado estado : values()) {
            if (estado.valorBaseDatos.equals(valorBaseDatos)) {
                return estado;
            }
        }
        throw new IllegalArgumentException(
                "Valor de estado no válido: " + valorBaseDatos);
    }
}
