package sgracme.dominio.dto;

import sgracme.dominio.pojo.Personal;
import sgracme.dominio.pojo.Rol;
import sgracme.dominio.pojo.Usuario;

/**
 * Se centralizan los datos completos del personal (usuario, rol y datos personales)
 * @author Angel
 */
public class PersonalDTO {
    private Personal personal;
    private Usuario usuario;
    private Rol rol;

    public PersonalDTO(Personal personal, Usuario usuario, Rol rol) {
        this.personal = personal;
        this.usuario = usuario;
        this.rol = rol;
    }

    public PersonalDTO() {
    }

    public Personal getPersonal() {
        return personal;
    }

    public void setPersonal(Personal personal) {
        this.personal = personal;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
