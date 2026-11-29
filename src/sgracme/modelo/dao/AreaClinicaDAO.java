package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sgracme.dominio.contrato.IAreaClinicaRepositorio;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla area_clinica.
 *
 * @author Ignacio Calixto León
 */
public class AreaClinicaDAO implements IAreaClinicaRepositorio {

    private static final String CONSULTAR_AREAS_CLINICAS =
            "SELECT id_area_clinica, nombre, descripcion, limite_estudiantes, estado "
            + "FROM area_clinica";

    private static final String ORDENAR_AREAS_CLINICAS = " ORDER BY nombre, id_area_clinica";

    @Override
    public List<AreaClinica> obtenerAreasClinicas() throws SQLException {
        String consulta = CONSULTAR_AREAS_CLINICAS + ORDENAR_AREAS_CLINICAS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            return leerAreasClinicas(sentencia);
        }
    }

    @Override
    public List<AreaClinica> buscarAreasClinicasPorNombre(String nombre) throws SQLException {
        String consulta = CONSULTAR_AREAS_CLINICAS + " WHERE LOCATE(?, nombre) > 0"
                + ORDENAR_AREAS_CLINICAS;
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, nombre);
            return leerAreasClinicas(sentencia);
        }
    }

    private List<AreaClinica> leerAreasClinicas(PreparedStatement sentencia) throws SQLException {
        List<AreaClinica> areasClinicas = new ArrayList<>();
        try (ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                areasClinicas.add(convertirAreaClinica(resultado));
            }
        }
        return areasClinicas;
    }

    private AreaClinica convertirAreaClinica(ResultSet resultado) throws SQLException {
        AreaClinica.Estado estado;
        switch (resultado.getString("estado")) {
            case "activo":
                estado = AreaClinica.Estado.ACTIVO;
                break;
            case "inactivo":
                estado = AreaClinica.Estado.INACTIVO;
                break;
            default:
                throw new SQLException("El área clínica tiene un estado no reconocido.");
        }

        return new AreaClinica(
                resultado.getInt("id_area_clinica"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"),
                resultado.getInt("limite_estudiantes"),
                estado
        );
    }
}
