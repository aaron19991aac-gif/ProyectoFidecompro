package proyectofinal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PanelFacturacion extends JPanel {

    private ClienteDAO clienteDAO;
    private ProductoDAO productoDAO;
    private FacturaDAO facturaDAO;
    private DefaultTableModel modeloTablaDetalle;
    private JComboBox<Cliente> comboClientes;
    private JComboBox<Producto> comboProductos;
    private JTextField txtCantidad;
    private JLabel lblTotal;
    private List<DetalleFactura> detallesFactura;

    public PanelFacturacion() {
        clienteDAO = new ClienteDAO();
        productoDAO = new ProductoDAO();
        facturaDAO = new FacturaDAO();
        detallesFactura = new ArrayList<>();
        
        setLayout(new BorderLayout(10, 10));
        
     
        JPanel panelSuperior = new JPanel(new GridLayout(2, 2, 5, 5));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Datos de Facturación"));

        comboClientes = new JComboBox<>();
        cargarClientes();
        
        comboProductos = new JComboBox<>();
        cargarProductos();
        
        txtCantidad = new JTextField("1");
        JButton btnAgregar = new JButton("Agregar Producto");

        panelSuperior.add(new JLabel("Seleccionar Cliente:"));
        panelSuperior.add(comboClientes);
        panelSuperior.add(new JLabel("Seleccionar Producto:"));
        
        JPanel panelProducto = new JPanel(new BorderLayout());
        panelProducto.add(comboProductos, BorderLayout.CENTER);
        panelProducto.add(new JLabel("Cantidad:"), BorderLayout.EAST);
        panelProducto.add(txtCantidad, BorderLayout.WEST);
        
        panelSuperior.add(panelProducto);
        
        panelSuperior.add(new JLabel("")); 
        panelSuperior.add(btnAgregar);

        add(panelSuperior, BorderLayout.NORTH);


        modeloTablaDetalle = new DefaultTableModel(new Object[]{"ID Producto", "Nombre", "Cantidad", "Precio Unitario", "Subtotal"}, 0);
        JTable tablaDetalle = new JTable(modeloTablaDetalle);
        JScrollPane scrollPane = new JScrollPane(tablaDetalle);
        add(scrollPane, BorderLayout.CENTER);

      
        JPanel panelInferior = new JPanel(new BorderLayout());
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnGenerarFactura = new JButton("Generar Factura");
        JButton btnLimpiar = new JButton("Limpiar");
        panelBotones.add(btnGenerarFactura);
        panelBotones.add(btnLimpiar);

        lblTotal = new JLabel("Total: $0.00", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        
        panelInferior.add(panelBotones, BorderLayout.CENTER);
        panelInferior.add(lblTotal, BorderLayout.SOUTH);
        
        add(panelInferior, BorderLayout.SOUTH);

  
        btnAgregar.addActionListener(e -> agregarProductoAFactura());
        btnGenerarFactura.addActionListener(e -> generarFactura());
        btnLimpiar.addActionListener(e -> limpiarFactura());
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.obtenerTodosClientes();
            comboClientes.removeAllItems();
            for (Cliente c : clientes) {
                comboClientes.addItem(c);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarProductos() {
        try {
            List<Producto> productos = productoDAO.obtenerTodosProductos();
            comboProductos.removeAllItems();
            for (Producto p : productos) {
                comboProductos.addItem(p);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarProductoAFactura() {
        Producto productoSeleccionado = (Producto) comboProductos.getSelectedItem();
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (productoSeleccionado.getStock() < cantidad) {
                JOptionPane.showMessageDialog(this, "Stock insuficiente para " + productoSeleccionado.getNombre(), "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Optional<DetalleFactura> detalleExistente = detallesFactura.stream()
                .filter(d -> d.getProducto().getId() == productoSeleccionado.getId())
                .findFirst();

            if (detalleExistente.isPresent()) {
                DetalleFactura detalle = detalleExistente.get();
                int nuevaCantidad = detalle.getCantidad() + cantidad;
                detalle.setCantidad(nuevaCantidad); 
            } else {
                DetalleFactura detalle = new DetalleFactura(productoSeleccionado, cantidad);
                detallesFactura.add(detalle);
            }
            
            actualizarTablaDetalle();
            actualizarTotal();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTablaDetalle() {
        modeloTablaDetalle.setRowCount(0);
        for (DetalleFactura detalle : detallesFactura) {
            modeloTablaDetalle.addRow(new Object[]{
                detalle.getProducto().getId(), 
                detalle.getProducto().getNombre(), 
                detalle.getCantidad(), 
                detalle.getProducto().getPrecio(), 
                detalle.calcularSubtotal()
            });
        }
    }

    private void actualizarTotal() {
        double total = detallesFactura.stream().mapToDouble(DetalleFactura::calcularSubtotal).sum();
        lblTotal.setText(String.format("Total: ₡%.2f", total));
    }

    private void generarFactura() {
        if (comboClientes.getSelectedItem() == null || detallesFactura.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente y agregar al menos un producto.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente cliente = (Cliente) comboClientes.getSelectedItem();
        Factura factura = new Factura(cliente);
        for (DetalleFactura detalle : detallesFactura) {
            factura.agregarDetalle(detalle);
        }

        try {
            facturaDAO.crearFactura(factura, detallesFactura);
            JOptionPane.showMessageDialog(this, "Factura generada y guardada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            
            factura.imprimirFactura();
            
            limpiarFactura();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al generar la factura: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFactura() {
        detallesFactura.clear();
        modeloTablaDetalle.setRowCount(0);
        lblTotal.setText("Total: ₡0.00");
    }
}