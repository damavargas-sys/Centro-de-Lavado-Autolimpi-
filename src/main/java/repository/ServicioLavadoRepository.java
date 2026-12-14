package repository;

import dao.IServicioLavadoDAO;
import exception.ValidacionNegocioException;
import model.Cliente;
import model.ServicioLavado;

import java.sql.SQLException;
import java.util.ArrayList;

public class ServicioLavadoRepository {
    private final IServicioLavadoDAO dao;


    public ServicioLavadoRepository(IServicioLavadoDAO dao) {
        this.dao = dao;
    }

    public ArrayList<Cliente> obtenerClientes() throws SQLException {
        return dao.listarClientes();
    }

    public void registrarCliente(Cliente cliente) throws SQLException, ValidacionNegocioException {
        if (dao.buscarClientePorRut(cliente.getRut()) != null) {
            throw new ValidacionNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut());
        }
        dao.guardarCliente(cliente);
    }

    public ArrayList<ServicioLavado> obtenerServicios() throws SQLException {
        return dao.listarServicios();
    }

    public void registrarServicio(ServicioLavado servicio) throws SQLException, ValidacionNegocioException {
        if (dao.existeCodigoOrden(servicio.getCodigoOrden())) {
            throw new ValidacionNegocioException("El código de orden " + servicio.getCodigoOrden() + " ya existe.");
        }
        String tipo = servicio.getTipoServicio();
        int activos = dao.contarActivosPorTipo(tipo);

        if (tipo.equals("AUTOMOVIL") && activos >= 8) {
            throw new ValidacionNegocioException("Capacidad máxima alcanzada: Ya hay 8 lavados de automóvil activos.");
        }
        if (tipo.equals("CAMIONETA") && activos >= 5) {
            throw new ValidacionNegocioException("Capacidad máxima alcanzada: Ya hay 5 lavados de camioneta activos.");
        }

        dao.guardarServicio(servicio);
    }

    public void editarServicio(ServicioLavado servicio) throws SQLException, ValidacionNegocioException {
        dao.actualizarServicio(servicio);
    }

    public void eliminarServicio(String codigoOrden) throws SQLException {
        dao.eliminarServicio(codigoOrden);
    }
}
