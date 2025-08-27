package proyectofinal;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FacturaDAO {

    public void crearFactura(Factura factura, List<DetalleFactura> detalles) throws SQLException {
        Connection conn = null;
        try {
            conn = DBManager.conectar();
            conn.setAutoCommit(false);

            String sqlFactura = "INSERT INTO facturas (id_cliente, fecha, total) VALUES (?, ?, ?)";
            PreparedStatement pstmtFactura = conn.prepareStatement(sqlFactura, Statement.RETURN_GENERATED_KEYS);
            pstmtFactura.setLong(1, factura.getCliente().getId());
            pstmtFactura.setTimestamp(2, Timestamp.valueOf(factura.getFecha()));
            pstmtFactura.setDouble(3, factura.calcularTotal());
            pstmtFactura.executeUpdate();

            ResultSet rs = pstmtFactura.getGeneratedKeys();
            if (!rs.next()) {
                throw new SQLException("Error al obtener ID de factura.");
            }
            long idFactura = rs.getLong(1);
            
            ProductoDAO productoDAO = new ProductoDAO();
            String sqlDetalle = "INSERT INTO detalle_factura (id_factura, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmtDetalle = conn.prepareStatement(sqlDetalle);

            for (DetalleFactura detalle : detalles) {
                pstmtDetalle.setLong(1, idFactura);
                pstmtDetalle.setLong(2, detalle.getProducto().getId());
                pstmtDetalle.setInt(3, detalle.getCantidad());
                pstmtDetalle.setDouble(4, detalle.calcularSubtotal());
                pstmtDetalle.addBatch();
                
                productoDAO.actualizarStock(detalle.getProducto().getId(), -detalle.getCantidad());
            }
            pstmtDetalle.executeBatch();
            
            conn.commit(); 
            
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Factura> obtenerTodasFacturas() throws SQLException {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM facturas";
        try (Connection conn = DBManager.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            ClienteDAO clienteDAO = new ClienteDAO();
            while (rs.next()) {
                long idFactura = rs.getLong("id");
                long idCliente = rs.getLong("id_cliente");
                LocalDateTime fecha = rs.getTimestamp("fecha").toLocalDateTime();
                
                Cliente cliente = clienteDAO.obtenerClientePorId(idCliente);
                
                Factura factura = new Factura(idFactura, cliente, fecha);
                facturas.add(factura);
            }
        }
        return facturas;
    }
    
    public List<DetalleFactura> obtenerDetallesFactura(long idFactura) throws SQLException {
        List<DetalleFactura> detalles = new ArrayList<>();
        String sql = "SELECT * FROM detalle_factura WHERE id_factura = ?";
        try (Connection conn = DBManager.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idFactura);
            ResultSet rs = pstmt.executeQuery();
            
            ProductoDAO productoDAO = new ProductoDAO();
            while (rs.next()) {
                long idProducto = rs.getLong("id_producto");
                int cantidad = rs.getInt("cantidad");
                
                Producto producto = productoDAO.obtenerProductoPorId(idProducto);
                
                DetalleFactura detalle = new DetalleFactura(producto, cantidad);
                detalles.add(detalle);
            }
        }
        return detalles;
    }
}