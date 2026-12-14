package dao;

import model.Cliente;
import model.ServicioLavado;
import java.sql.SQLException;
import java.util.ArrayList;

public interface IServicioLavadoDAO {
    ArrayList<Cliente> listarClientes() throws SQLException;
    Cliente buscarClientePorRut(String rut) throws SQLException;
    boolean guardarCliente(Cliente cliente) throws SQLException;

    ArrayList<ServicioLavado> listarServicios() throws SQLException;
    boolean existeCodigoOrden(String codigoOrden) throws SQLException;
    int contarActivosPorTipo(String tipoServicio) throws SQLException;
    boolean guardarServicio(ServicioLavado servicio) throws SQLException;
    boolean actualizarServicio(ServicioLavado servicio) throws SQLException;
    boolean eliminarServicio(String codigoOrden) throws SQLException;
}
