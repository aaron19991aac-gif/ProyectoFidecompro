package proyectofinal;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {
    private JPanel panelPrincipal;

    public VentanaPrincipal() {
        setTitle("Fidecompro - Sistema de Facturación");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(5, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        menuPanel.setPreferredSize(new Dimension(200, 0));
        menuPanel.setBackground(new Color(240, 240, 240));

        JButton btnClientes = new JButton("Gestionar Clientes");
        JButton btnProductos = new JButton("Gestionar Productos");
        JButton btnFacturar = new JButton("Crear Factura");
        JButton btnReportes = new JButton("Reportes");
        JButton btnSalir = new JButton("Cerrar Sesión");

        btnClientes.addActionListener(e -> mostrarPanel(new PanelClientes()));
        btnProductos.addActionListener(e -> mostrarPanel(new PanelProductos()));
        btnFacturar.addActionListener(e -> mostrarPanel(new PanelFacturacion()));
        btnReportes.addActionListener(e -> mostrarPanel(new PanelReportes()));
        btnSalir.addActionListener(e -> {
            dispose();
            new VentanaLogin();
        });

        menuPanel.add(btnClientes);
        menuPanel.add(btnProductos);
        menuPanel.add(btnFacturar);
        menuPanel.add(btnReportes);
        menuPanel.add(btnSalir);
        
        add(menuPanel, BorderLayout.WEST);

        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(panelPrincipal, BorderLayout.CENTER);

        mostrarPanel(new PanelBienvenida());
        
        setVisible(true);
    }

    private void mostrarPanel(JPanel panel) {
        panelPrincipal.removeAll();
        panelPrincipal.add(panel, BorderLayout.CENTER);
        panelPrincipal.revalidate();
        panelPrincipal.repaint();
    }
}