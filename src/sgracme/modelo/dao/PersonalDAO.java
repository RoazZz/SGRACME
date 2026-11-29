package sgracme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import sgracme.dominio.contrato.IPersonalRepositorio;
import sgracme.dominio.pojo.Personal;
import sgracme.dominio.pojo.Usuario;
import sgracme.modelo.ConexionBD;

/**
 *
 * @author Angel
 */
public class PersonalDAO implements IPersonalRepositorio{
    
    private static final Logger REGISTRADOR =
            Logger.getLogger(PersonalDAO.class.getName());
    
    private static final String CONSULTA_DUPLICADO =
        "SELECT EXISTS (SELECT 1 FROM personal "
        + "WHERE (matricula = ? OR telefono = ? OR correo = ?) AND id_personal <> ?) "
        + "OR EXISTS (SELECT 1 FROM usuario "
        + "WHERE nombre_usuario = ? AND id_usuario <> ?)";
    
    private static final String REGISTRO_USUARIO =
        "INSERT INTO usuario (nombre_usuario, contrasenia, id_rol) VALUES (?, ?, ?)";
    
    private static final String REGISTRO_PERSONAL =
        "INSERT INTO personal (nombre, apellido_paterno, apellido_materno, "
        + "correo, telefono, matricula, estado, id_usuario) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    @Override
    public boolean validarPersonalDuplicado(Personal personal, Usuario usuario)
            throws SQLException{
        
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement sentenciaConsultaPersonal =
                    conexion.prepareStatement(CONSULTA_DUPLICADO)) {
            
            sentenciaConsultaPersonal.setString(1, personal.getMatricula());
            sentenciaConsultaPersonal.setString(2, personal.getTelefono());
            sentenciaConsultaPersonal.setString(3, personal.getCorreo());
            sentenciaConsultaPersonal.setInt(4, personal.getIdPersonal());
            sentenciaConsultaPersonal.setString(5, usuario.getNombreUsuario());
            sentenciaConsultaPersonal.setInt(6, usuario.getIdUsuario());
        
            try (ResultSet resultado = sentenciaConsultaPersonal.executeQuery()) {
                return resultado.next() && resultado.getBoolean(1);
            }
            
        } 
    }

    @Override
    public int registrarPersonal(Personal personal, Usuario usuario) throws SQLException {
        try(Connection conexion = ConexionBD.obtenerConexion()){
            conexion.setAutoCommit(false);
            
            try{
                try(PreparedStatement sentenciaRegistrarUsuario = conexion.prepareStatement(
                    REGISTRO_USUARIO, Statement.RETURN_GENERATED_KEYS)){
                
                sentenciaRegistrarUsuario.setString(1, usuario.getNombreUsuario());
                sentenciaRegistrarUsuario.setString(2, usuario.getContrasenia());
                sentenciaRegistrarUsuario.setInt(3, usuario.getIdRol());
                
                int filasAfectadas = sentenciaRegistrarUsuario.executeUpdate();
                if(filasAfectadas != 1){
                    throw new SQLException("No se pudo registrar el usuario.");
                }
                
                
                //Para insertar un Personal, necesitamos su idUsuario correspondiente               
                try(ResultSet idUsuarioGenerado = sentenciaRegistrarUsuario.getGeneratedKeys()){
                    if (!idUsuarioGenerado.next()) {
                        throw new SQLException("No se pudo recuperar el ID del usuario.");
                    }
                    usuario.setIdUsuario(idUsuarioGenerado.getInt(1));
                }
                
                //Relación entre las tablas Personal y Usuario
                personal.setIdUsuario(usuario.getIdUsuario());
                
                }
                
                try(PreparedStatement sentenciaRegistrarPersonal = 
                        conexion.prepareStatement(REGISTRO_PERSONAL)){

                    sentenciaRegistrarPersonal.setString(1, personal.getNombre());
                    sentenciaRegistrarPersonal.setString(2, personal.getApellidoPaterno());
                    sentenciaRegistrarPersonal.setString(3, personal.getApellidoMaterno());
                    sentenciaRegistrarPersonal.setString(4, personal.getCorreo());
                    sentenciaRegistrarPersonal.setString(5, personal.getTelefono());
                    sentenciaRegistrarPersonal.setString(6, personal.getMatricula());
                    sentenciaRegistrarPersonal.setString(7, personal.getEstado().getValorBaseDatos());
                    sentenciaRegistrarPersonal.setInt(8, personal.getIdUsuario());

                    int filasAfectadas = sentenciaRegistrarPersonal.executeUpdate();
                    if(filasAfectadas != 1){
                        throw new SQLException("No se pudo registrar el Personal.");
                    }
                }

                conexion.commit();
                return 1;
                
            }catch(SQLException excepcionSQL){
                try{
                    conexion.rollback();
                    
                } catch (SQLException excepcionRollBack) {
                    excepcionSQL.addSuppressed(excepcionRollBack);
                }
                
                REGISTRADOR.log(
                        Level.SEVERE,
                        "Error el registrar al personal y su usuario",
                        excepcionSQL
                );
                
                throw excepcionSQL;
            }                     
        }     
    }  
}
