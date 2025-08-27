package proyectofinal;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PanelClientes extends JPanel {
    private JTextField txtNombre, txtCedula, txtDireccion, txtTelefono, txtCorreo, txtId;
    private JButton btnGuardar, btnEliminar, btnActualizar, btnLimpiar;
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private ClienteDAO clienteDAO;

    public PanelClientes() {
        clienteDAO = new ClienteDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formularioPanel = new JPanel(new GridBagLayout());
        formularioPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "Registro y Edición de Clientes", TitledBorder.LEFT, TitledBorder.TOP));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtId = new JTextField(15);
        txtId.setEditable(false);
        txtNombre = new JTextField(15);
        txtCedula = new JTextField(15);
        txtDireccion = new JTextField(15);
        txtTelefono = new JTextField(15);
        txtCorreo = new JTextField(15);

        gbc.gridx = 0; gbc.gridy = 0;
        formularioPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        formularioPanel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formularioPanel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        formularioPanel.add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formularioPanel.add(new JLabel("Cédula:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        formularioPanel.add(txtCedula, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formularioPanel.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        formularioPanel.add(txtDireccion, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formularioPanel.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        formularioPanel.add(txtTelefono, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formularioPanel.add(new JLabel("Correo:"), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        formularioPanel.add(txtCorreo, gbc);

        add(formularioPanel, BorderLayout.NORTH);
        
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Cédula", "Dirección", "Teléfono", "Correo"}, 0);
        tablaClientes = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaClientes);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "Listado de Clientes", TitledBorder.LEFT, TitledBorder.TOP));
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

        btnGuardar.addActionListener(e -> guardarCliente());
        btnActualizar.addActionListener(e -> actualizarCliente());
        btnEliminar.addActionListener(e -> eliminarCliente());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        
        tablaClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaClientes.getSelectedRow() != -1) {
                mostrarDetalleCliente();
            }
        });

        cargarClientes();
    }
    
    private void guardarCliente() {
        try {
            Cliente cliente = new Cliente(0, txtNombre.getText(), txtCedula.getText(), txtDireccion.getText(), txtTelefono.getText(), txtCorreo.getText());
            clienteDAO.crearCliente(cliente);
            JOptionPane.showMessageDialog(this, "Cliente guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
            cargarClientes();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void actualizarCliente() {
        try {
            long id = Long.parseLong(txtId.getText());
            Cliente cliente = new Cliente(id, txtNombre.getText(), txtCedula.getText(), txtDireccion.getText(), txtTelefono.getText(), txtCorreo.getText());
            clienteDAO.actualizarCliente(cliente);
            JOptionPane.showMessageDialog(this, "Cliente actualizado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
            cargarClientes();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void eliminarCliente() {
        int filaSeleccionada = tablaClientes.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        long id = (long) modeloTabla.getValueAt(filaSeleccionada, 0);
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar este cliente?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                clienteDAO.eliminarCliente(id);
                JOptionPane.showMessageDialog(this, "Cliente eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarClientes(); 
                limpiarCampos();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void cargarClientes() {
        modeloTabla.setRowCount(0);
        try {
            List<Cliente> clientes = clienteDAO.obtenerTodosClientes();
            for (Cliente c : clientes) {
                modeloTabla.addRow(new Object[]{c.getId(), c.getNombre(), c.getCedula(), c.getDireccion(), c.getTelefono(), c.getCorreo()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void mostrarDetalleCliente() {
        int fila = tablaClientes.getSelectedRow();
        if (fila != -1) {
            txtId.setText(modeloTabla.getValueAt(fila, 0).toString());
            txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
            txtCedula.setText(modeloTabla.getValueAt(fila, 2).toString());
            txtDireccion.setText(modeloTabla.getValueAt(fila, 3).toString());
            txtTelefono.setText(modeloTabla.getValueAt(fila, 4).toString());
            txtCorreo.setText(modeloTabla.getValueAt(fila, 5).toString());
        }
    }
    
    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtCedula.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
    }
}