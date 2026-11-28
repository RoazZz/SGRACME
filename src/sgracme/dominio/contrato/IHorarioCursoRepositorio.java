/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sgracme.dominio.contrato;
import java.sql.SQLException;
import java.util.List;
import sgracme.dominio.pojo.HorarioCurso;

/**
 * Define las operaciones de acceso a los datos de los horarios de los cursos.
 *
 * @author Alejandro González Lara
 */
public interface IHorarioCursoRepositorio {

    List<HorarioCurso> obtenerHorariosPorCurso(int idCurso) throws SQLException;

    int registrarHorario(HorarioCurso horario) throws SQLException;

    boolean editarHorario(HorarioCurso horario) throws SQLException;

}
