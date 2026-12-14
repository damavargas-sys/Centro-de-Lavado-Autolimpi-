package dao;

import exception.ValidacionNegocioException;
import model.Cliente;
import model.LavadoAutomovil;
import model.LavadoCamioneta;
import model.ServicioLavado;

import java.sql.*;
import java.util.ArrayList;

public class ServicioLavadoDAOImpl implements IServicioLavadoDAO {

    @Override
    public ArrayList<Cliente> listarClientes() throws SQLException {
        ArrayList<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                try {
                    Cliente c = new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                    lista.add(c);
                } catch (ValidacionNegocioException e) {
                    System.out.println("Dato inválido en BD: " + e.getMessage());
                }
            }
        }
        return lista;
    }

    @Override
    public Cliente buscarClientePorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try {
                        return new Cliente(
                                rs.getString("rut"),
                                rs.getString("nombre_completo"),
                                rs.getString("telefono")
                        );
                    } catch (ValidacionNegocioException e) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public boolean guardarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public ArrayList<ServicioLavado> listarServicios() throws SQLException {
        ArrayList<ServicioLavado> lista = new ArrayList<>();
        String sql = "SELECT * FROM servicio_lavado ORDER BY codigo_orden";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                try {
                    String rutCliente = rs.getString("rut_cliente");
                    Cliente cliente = buscarClientePorRut(rutCliente);
                    String tipoServicio = rs.getString("tipo_servicio");

                    ServicioLavado servicio;
                    if (tipoServicio.equals("AUTOMOVIL")) {
                        LavadoAutomovil auto = new LavadoAutomovil();
                        auto.setTamanoAuto(rs.getString("tamano_auto"));
                        auto.setIncluyeAspirado(rs.getBoolean("incluye_aspirado"));
                        servicio = auto;
                    } else {
                        LavadoCamioneta cam = new LavadoCamioneta();
                        cam.setTipoCarroceria(rs.getString("tipo_carroceria"));
                        cam.setLimpiezaPickup(rs.getBoolean("limpieza_pickup"));
                        servicio = cam;
                    }

                    // Llenar datos comunes desde la BD
                    servicio.setCodigoOrden(rs.getString("codigo_orden"));
                    servicio.setCliente(cliente);
                    servicio.setPatente(rs.getString("patente"));
                    servicio.setFechaIngreso(rs.getDate("fecha_ingreso").toLocalDate());
                    servicio.setTipoLavado(rs.getString("tipo_lavado"));
                    servicio.setEstado(rs.getString("estado"));
                    servicio.setCeraAplicada(rs.getBoolean("cera_aplicada"));

                    lista.add(servicio);
                } catch (ValidacionNegocioException e) {
                    System.out.println("Error al leer servicio: " + e.getMessage());
                }
            }
        }
        return lista;
    }

    @Override
    public boolean existeCodigoOrden(String codigoOrden) throws SQLException {
        String sql = "SELECT COUNT(*) FROM servicio_lavado WHERE codigo_orden = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    @Override
    public int contarActivosPorTipo(String tipoServicio) throws SQLException {
        String sql = "SELECT COUNT(*) FROM servicio_lavado WHERE tipo_servicio = ? AND estado <> 'Entregado'";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipoServicio);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean guardarServicio(ServicioLavado s) throws SQLException {
        String sql = "INSERT INTO servicio_lavado (codigo_orden, rut_cliente, tipo_servicio, patente, " +
                "fecha_ingreso, tipo_lavado, estado, cera_aplicada, costo_total, " +
                "tamano_auto, incluye_aspirado, tipo_carroceria, limpieza_pickup) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getCodigoOrden());
            ps.setString(2, s.getCliente().getRut());
            ps.setString(3, s.getTipoServicio());
            ps.setString(4, s.getPatente());
            ps.setDate(5, Date.valueOf(s.getFechaIngreso()));
            ps.setString(6, s.getTipoLavado());
            ps.setString(7, s.getEstado());
            ps.setBoolean(8, s.isCeraAplicada());
            ps.setInt(9, s.calcularCostoTotal());

            if (s instanceof LavadoAutomovil auto) {
                ps.setString(10, auto.getTamanoAuto());
                ps.setBoolean(11, auto.isIncluyeAspirado());
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.BOOLEAN);
            } else if (s instanceof LavadoCamioneta cam) {
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.BOOLEAN);
                ps.setString(12, cam.getTipoCarroceria());
                ps.setBoolean(13, cam.isLimpiezaPickup());
            }

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean actualizarServicio(ServicioLavado s) throws SQLException {
        String sql = "UPDATE servicio_lavado SET rut_cliente = ?, patente = ?, tipo_lavado = ?, " +
                "estado = ?, cera_aplicada = ?, costo_total = ?, tamano_auto = ?, " +
                "incluye_aspirado = ?, tipo_carroceria = ?, limpieza_pickup = ? " +
                "WHERE codigo_orden = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getCliente().getRut());
            ps.setString(2, s.getPatente());
            ps.setString(3, s.getTipoLavado());
            ps.setString(4, s.getEstado());
            ps.setBoolean(5, s.isCeraAplicada());
            ps.setInt(6, s.calcularCostoTotal());

            if (s instanceof LavadoAutomovil auto) {
                ps.setString(7, auto.getTamanoAuto());
                ps.setBoolean(8, auto.isIncluyeAspirado());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.BOOLEAN);
            } else if (s instanceof LavadoCamioneta cam) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setString(9, cam.getTipoCarroceria());
                ps.setBoolean(10, cam.isLimpiezaPickup());
            }

            ps.setString(11, s.getCodigoOrden());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean eliminarServicio(String codigoOrden) throws SQLException {
        String sql = "DELETE FROM servicio_lavado WHERE codigo_orden = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }
}
