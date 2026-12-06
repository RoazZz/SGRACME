package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.ITutorRepositorio;
import sgracme.dominio.enumeracion.Estado;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Tutor;
import sgracme.modelo.ConexionBD;

/** Consulta los tutores registrados y los disponibles para asignación. */
public class TutorDAO implements ITutorRepositorio {

    private static final Logger REGISTRADOR = Logger.getLogger(TutorDAO.class.getName());

    private static final String CONSULTA_BASE =
            "SELECT t.id_tutor, t.nombre, t.apellido_paterno, t.apellido_materno, "
            + "t.numero_personal, t.telefono, t.correo, t.estado, t.id_rol "
            + "FROM tutor t ";

    private static final String CONSULTAR_TUTORES_ACTIVOS = CONSULTA_BASE
            + "JOIN rol r ON r.id_rol = t.id_rol "
            + "WHERE t.estado = ? AND r.nombre_rol = ?";

    private static final String FILTRAR_TUTORES_POR_CRITERIO =
            " AND (LOCATE(LOWER(?), LOWER(CONCAT_WS(' ', t.nombre, "
            + "t.apellido_paterno, t.apellido_materno))) > 0 "
            + "OR LOCATE(LOWER(?), LOWER(t.numero_personal)) > 0 "
            + "OR LOCATE(LOWER(?), LOWER(t.correo)) > 0)";

    private static final String ORDENAR_TUTORES =
            " ORDER BY t.nombre, t.apellido_paterno, t.apellido_materno, t.id_tutor";

    private static final String OBTENER_POR_ID = CONSULTA_BASE + "WHERE t.id_tutor = ?";

    @Override
    public List<Tutor> listarTutoresActivos() throws RuntimeException {
        return consultarTutoresActivos("");
    }

    @Override
    public List<Tutor> buscarTutoresActivos(String criterio) throws RuntimeException {
        return consultarTutoresActivos(
                FILTRAR_TUTORES_POR_CRITERIO,
                criterio,
                criterio,
                criterio
        );
    }

    private List<Tutor> consultarTutoresActivos(String filtro, String... parametros) {
        String consulta = CONSULTAR_TUTORES_ACTIVOS + filtro + ORDENAR_TUTORES;
        List<Tutor> tutores = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, Estado.ACTIVO.getValorBaseDatos());
            sentencia.setString(2, Rol.NOMBRE_TUTOR);

            for (int indice = 0; indice < parametros.length; indice++) {
                sentencia.setString(indice + 3, parametros[indice]);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    tutores.add(convertirTutor(resultado));
                }
            }

            return tutores;
        } catch (SQLException causa) {
            REGISTRADOR.log(Level.SEVERE, "Error al listar tutores activos", causa);
            throw new RuntimeException("No fue posible consultar los tutores activos.", causa);
        }
    }

    @Override
    public Optional<Tutor> obtenerTutorPorId(int idTutor) throws RuntimeException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(OBTENER_POR_ID)) {
            sentencia.setInt(1, idTutor);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(convertirTutor(resultado)) : Optional.empty();
            }
        } catch (SQLException causa) {
            REGISTRADOR.log(Level.SEVERE, "Error al consultar el tutor por ID", causa);
            throw new RuntimeException("No fue posible consultar el tutor.", causa);
        }
    }

    private Tutor convertirTutor(ResultSet resultado) throws SQLException {
        Tutor tutor = new Tutor();
        tutor.setIdTutor(resultado.getInt("id_tutor"));
        tutor.setNombre(resultado.getString("nombre"));
        tutor.setApellidoPaterno(resultado.getString("apellido_paterno"));
        tutor.setApellidoMaterno(resultado.getString("apellido_materno"));
        tutor.setNumeroPersonal(resultado.getString("numero_personal"));
        tutor.setTelefono(resultado.getString("telefono"));
        tutor.setCorreo(resultado.getString("correo"));
        tutor.setEstado(Estado.obtenerPorValorBaseDatos(resultado.getString("estado")));
        tutor.setIdRol(resultado.getInt("id_rol"));
        return tutor;
    }
}