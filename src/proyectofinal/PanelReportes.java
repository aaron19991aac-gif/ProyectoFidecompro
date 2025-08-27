package proyectofinal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PanelReportes extends JPanel {
    private DefaultTableModel modeloTabla;
    private JTable tablaFacturas;
    private FacturaDAO facturaDAO;

    public PanelReportes() {
        facturaDAO = new FacturaDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Reporte de Facturas"));

        modeloTabla = new DefaultTableModel(new Object[]{"ID Factura", "Cliente", "Fecha", "Total"}, 0);
        tablaFacturas = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaFacturas);
        add(scrollPane, BorderLayout.CENTER);

        cargarFacturas();
    }

    private void cargarFacturas() {
        modeloTabla.setRowCount(0);
        try {
            List<Factura> facturas = facturaDAO.obtenerTodasFacturas();
            for (Factura f : facturas) {
               
                List<DetalleFactura> detalles = facturaDAO.obtenerDetallesFactura(f.getId());
                double total = detalles.stream().mapToDouble(DetalleFactura::calcularSubtotal).sum();
                
                modeloTabla.addRow(new Object[]{
                    f.getId(), 
                    f.getCliente().getNombre(), 
                    f.getFecha(), 
                    total
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar facturas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}