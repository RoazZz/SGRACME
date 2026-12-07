package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IAreaClinicaRepositorio;
import sgracme.dominio.contrato.IAreaClinicaRepositorio;
import sgracme.dominio.dto.AreaClinicaDTO;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.AreaClinica;
import sgracme.modelo.ConexionBD;

/**
 * Implementa las operaciones de acceso a la tabla area_clinica.
 *
 * @author Angel de Jesús Rodríguez Espinosa
 * @author Ignacio Calixto León
 * @author Alejandro González Lara
 */
public class AreaClinicaDAO implements IAreaClinicaRepositorio {
    private static final Logger REGISTRADOR = Logger.getLogger(AreaClinicaDAO.class.getName());

    private static final String CONSULTAR_AREAS_CLINICAS
            = "SELECT area_clinica.id_area_clinica, area_clinica.nombre, "
            + "area_clinica.descripcion, area_clinica.limite_estudiantes, "
            + "area_clinica.estado, "
            + "GREATEST(area_clinica.limite_estudiantes "
            + "- COUNT(DISTINCT residencia.id_estudiante), 0) AS cupo_disponible "
            + "FROM area_clinica "
            + "LEFT JOIN residencia "
            + "ON residencia.id_area_clinica = area_clinica.id_area_clinica "
            + "GROUP BY area_clinica.id_area_clinica "
            + "ORDER BY area_clinica.nombre, area_clinica.id_area_clinica";

    private static final String BUSCAR_AREAS_CLINICAS_POR_NOMBRE
            = "SELECT area_clinica.id_area_clinica, area_clinica.nombre, "
            + "area_clinica.descripcion, area_clinica.limite_estudiantes, "
            + "area_clinica.estado, "
            + "GREATEST(area_clinica.limite_estudiantes "
            + "- COUNT(DISTINCT residencia.id_estudiante), 0) AS cupo_disponible "
            + "FROM area_clinica "
            + "LEFT JOIN residencia "
            + "ON residencia.id_area_clinica = area_clinica.id_area_clinica "
            + "WHERE LOCATE(?, area_clinica.nombre) > 0 "
            + "GROUP BY area_clinica.id_area_clinica "
            + "ORDER BY area_clinica.nombre, area_clinica.id_area_clinica";
    
    private static final String CONSULTAR_AREA_CLINICA
            = "SELECT id_area_clinica, nombre, descripcion, limite_estudiantes, estado "
            + "FROM area_clinica "
            + "WHERE id_area_clinica = ? AND estado = 'activo'";
    
    private static final String CONSULTAR_AREA_CLINICA_DUPLICADA
            = "SELECT 1 FROM area_clinica "
            + "WHERE nombre = ? AND id_area_clinica <> ? "
            + "AND estado = 'activo' "
            + "LIMIT 1";
    
    private static final String CONSULTAR_DUPLICADA_PARA_REGISTRO =
            "SELECT 1 FROM area_clinica "
            + "WHERE LOWER(TRIM(nombre)) = LOWER(?) "
            + "AND estado = 'activo' LIMIT 1";

    private static final String ACTUALIZAR_AREA_CLINICA
            = "UPDATE area_clinica "
            + "SET nombre = ?, descripcion = ?, limite_estudiantes = ? "
            + "WHERE id_area_clinica = ? AND estado = 'activo'";

    private static final String INACTIVAR_AREA_CLINICA
            = "UPDATE area_clinica "
            + "SET estado = 'inactivo' "
            + "WHERE id_area_clinica = ? AND estado = 'activo' "
            + "AND NOT EXISTS ("
            + "    SELECT 1 FROM residencia "
            + "    WHERE residencia.id_area_clinica = area_clinica.id_area_clinica"
            + ")";
    
    

    @Override
    public List<AreaClinicaDTO> obtenerAreasClinicas() throws RuntimeException {
        List<AreaClinicaDTO> areasClinicas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentencia
                = conexion.prepareStatement(CONSULTAR_AREAS_CLINICAS); ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                areasClinicas.add(armarAreaClinicaConCupo(resultado));
            }
            return areasClinicas;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar las áreas clínicas", excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    @Override
    public List<AreaClinicaDTO> buscarAreasClinicasPorNombre(String nombre)
            throws RuntimeException {
        List<AreaClinicaDTO> areasClinicas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentencia
                = conexion.prepareStatement(BUSCAR_AREAS_CLINICAS_POR_NOMBRE)) {
            sentencia.setString(1, nombre);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    areasClinicas.add(armarAreaClinicaConCupo(resultado));
                }
            }
            return areasClinicas;
        } catch (SQLException excepcionSQL) {
            REGISTRADOR.log(Level.SEVERE, "Error al buscar las áreas clínicas por nombre",
                    excepcionSQL);
            throw new RuntimeException("Error de conexión con el almacenamiento", excepcionSQL);
        }
    }

    private AreaClinicaDTO armarAreaClinicaConCupo(ResultSet resultado) throws SQLException {
        AreaClinica areaClinica = new AreaClinica(
                resultado.getInt("id_area_clinica"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"),
                resultado.getInt("limite_estudiantes"),
                Estado.obtenerPorValorBaseDatos(resultado.getString("estado"))
        );

        return new AreaClinicaDTO(areaClinica, resultado.getInt("cupo_disponible"));
    }

    @Override
    public AreaClinica consultarAreaClinica(int idAreaClinica) throws RuntimeException {
        
        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentenciaConsultarAreaClinica
                = conexion.prepareStatement(CONSULTAR_AREA_CLINICA)) {

            sentenciaConsultarAreaClinica.setInt(1, idAreaClinica);

            try (ResultSet resultado = sentenciaConsultarAreaClinica.executeQuery()) {

                if (resultado.next()) {
                    return new AreaClinica(
                            resultado.getInt("id_area_clinica"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion") != null
                            ? resultado.getString("descripcion") : "",
                            resultado.getInt("limite_estudiantes"),
                            Estado.obtenerPorValorBaseDatos(resultado.getString("estado"))
                    );
                }

                return null;
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar el área clínica.", excepcionSQL);
        }
    }

    @Override
    public boolean isAreaClinicaDuplicada(String nombre, int idAreaClinica) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentenciaConsultarDuplicado
                = conexion.prepareStatement(CONSULTAR_AREA_CLINICA_DUPLICADA)) {

            sentenciaConsultarDuplicado.setString(1, nombre);
            sentenciaConsultarDuplicado.setInt(2, idAreaClinica);

            try (ResultSet resultado = sentenciaConsultarDuplicado.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar áreas clínicas duplicadas.", excepcionSQL);
        }
    }

    @Override
    public boolean existeAreaClinicaDuplicadaParaRegistro(String nombre)
            throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(CONSULTAR_DUPLICADA_PARA_REGISTRO)) {
            sentencia.setString(1, nombre);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al consultar áreas clínicas duplicadas.", excepcionSQL);
        }
    }

    @Override
    public int actualizarAreaClinica(AreaClinica areaClinica) throws RuntimeException {
        
        String descripcion = areaClinica.getDescripcion();

        if (descripcion != null && descripcion.trim().isEmpty()) {
            descripcion = null;
        }

        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentenciaActualizarAreaClinica
                = conexion.prepareStatement(ACTUALIZAR_AREA_CLINICA)) {

            sentenciaActualizarAreaClinica.setString(1, areaClinica.getNombre());
            sentenciaActualizarAreaClinica.setString(2, descripcion);
            sentenciaActualizarAreaClinica.setInt(3, areaClinica.getLimiteEstudiantes());
            sentenciaActualizarAreaClinica.setInt(4, areaClinica.getIdAreaClinica());

            int filasAfectadas = sentenciaActualizarAreaClinica.executeUpdate();

            if (filasAfectadas > 1) {
                throw new SQLException("No se pudo actualizar el área clínica.");
            }

            return filasAfectadas;
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al actualizar el área clínica.", excepcionSQL);
        }
    }

    @Override
    public int inactivarAreaClinica(int idAreaClinica) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion(); PreparedStatement sentenciaInactivarAreaClinica
                = conexion.prepareStatement(INACTIVAR_AREA_CLINICA)) {

            sentenciaInactivarAreaClinica.setInt(1, idAreaClinica);

            return sentenciaInactivarAreaClinica.executeUpdate();
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al inactivar el área clínica.", excepcionSQL);
        }
    }

    @Override
    public int registrarAreaClinica(AreaClinica areaClinica) throws RuntimeException {
        String insertarArea = "INSERT INTO area_clinica "
                + "(nombre, descripcion, limite_estudiantes, estado) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(insertarArea)) {
            sentencia.setString(1, areaClinica.getNombre());
            sentencia.setString(2, areaClinica.getDescripcion());
            sentencia.setInt(3, areaClinica.getLimiteEstudiantes());
            sentencia.setString(4, Estado.ACTIVO.getValorBaseDatos());
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas != 1) {
                throw new SQLException("No se pudo registrar el área clínica.");
            }
            return filasAfectadas;
        } catch (SQLException excepcionSQL) {
            throw new RuntimeException("Error al registrar el área clínica.", excepcionSQL);
        }
    }
}
