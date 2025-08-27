package proyectofinal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PanelProductos extends JPanel {
    
    private JTextField txtNombre, txtTipo, txtPrecio, txtStock, txtId;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private ProductoDAO productoDAO;

    public PanelProductos() {
        productoDAO = new ProductoDAO();
        setLayout(new BorderLayout(10, 10));

     
        JPanel formularioPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formularioPanel.setBorder(BorderFactory.createTitledBorder("Registro de Productos"));

        txtId = new JTextField();
        txtId.setEditable(false);
        txtNombre = new JTextField(20);
        txtTipo = new JTextField(20);
        txtPrecio = new JTextField(20);
        txtStock = new JTextField(20);

        formularioPanel.add(new JLabel("ID:"));
        formularioPanel.add(txtId);
        formularioPanel.add(new JLabel("Nombre:"));
        formularioPanel.add(txtNombre);
        formularioPanel.add(new JLabel("Tipo:"));
        formularioPanel.add(txtTipo);
        formularioPanel.add(new JLabel("Precio:"));
        formularioPanel.add(txtPrecio);
        formularioPanel.add(new JLabel("Stock:"));
        formularioPanel.add(txtStock);

        add(formularioPanel, BorderLayout.NORTH);

     
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Tipo", "Precio", "Stock"}, 0);
        tablaProductos = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaProductos);
        add(scrollPane, BorderLayout.CENTER);

      
        JPanel botonesPanel = new JPanel();
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        botonesPanel.add(btnGuardar);
        botonesPanel.add(btnActualizar);
        botonesPanel.add(btnEliminar);
        botonesPanel.add(btnLimpiar);
        add(botonesPanel, BorderLayout.SOUTH);

      
        btnGuardar.addActionListener(e -> guardarProducto());
        btnActualizar.addActionListener(e -> actualizarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        
      
        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaProductos.getSelectedRow() != -1) {
                mostrarDetalleProducto();
            }
        });

 
        cargarProductos();
    }

    private void guardarProducto() {
        try {
            String nombre = txtNombre.getText();
            String tipo = txtTipo.getText();
            double precio = Double.parseDouble(txtPrecio.getText());
            int stock = Integer.parseInt(txtStock.getText());
            
            Producto producto = new Producto(0, nombre, tipo, precio, stock);
            productoDAO.crearProducto(producto);
            JOptionPane.showMessageDialog(this, "Producto guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
            cargarProductos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio y Stock deben ser números válidos.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar producto: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarProducto() {
        try {
            long id = Long.parseLong(txtId.getText());
            String nombre = txtNombre.getText();
            String tipo = txtTipo.getText();
            double precio = Double.parseDouble(txtPrecio.getText());
            int stock = Integer.parseInt(txtStock.getText());
            
            Producto producto = new Producto(id, nombre, tipo, precio, stock);
            productoDAO.actualizarProducto(producto);
            JOptionPane.showMessageDialog(this, "Producto actualizado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
            cargarProductos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID, Precio y Stock deben ser números válidos.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar producto: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void eliminarProducto() {
        int filaSeleccionada = tablaProductos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        long id = (long) modeloTabla.getValueAt(filaSeleccionada, 0);
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar este producto?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                productoDAO.eliminarProducto(id);
                JOptionPane.showMessageDialog(this, "Producto eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarProductos();
                limpiarCampos();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar producto: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarProductos() {
        modeloTabla.setRowCount(0); 
        try {
            List<Producto> productos = productoDAO.obtenerTodosProductos();
            for (Producto p : productos) {
                modeloTabla.addRow(new Object[]{p.getId(), p.getNombre(), p.getTipo(), p.getPrecio(), p.getStock()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarDetalleProducto() {
        int filaSeleccionada = tablaProductos.getSelectedRow();
        if (filaSeleccionada != -1) {
            txtId.setText(modeloTabla.getValueAt(filaSeleccionada, 0).toString());
            txtNombre.setText(modeloTabla.getValueAt(filaSeleccionada, 1).toString());
            txtTipo.setText(modeloTabla.getValueAt(filaSeleccionada, 2).toString());
            txtPrecio.setText(modeloTabla.getValueAt(filaSeleccionada, 3).toString());
            txtStock.setText(modeloTabla.getValueAt(filaSeleccionada, 4).toString());
        }
    }

    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtTipo.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
    }
}