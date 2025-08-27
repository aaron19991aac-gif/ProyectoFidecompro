package proyectofinal;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class VentanaLogin extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;
    private UsuarioDAO usuarioDAO;

    public VentanaLogin() {
        usuarioDAO = new UsuarioDAO();
        setTitle("Fidecompro - Inicio de Sesión");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
  
        getContentPane().setBackground(new Color(25, 25, 25));

       
        JPanel panelLogin = new JPanel(new GridBagLayout());
        panelLogin.setBackground(new Color(45, 45, 45));
        panelLogin.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelLogin.setPreferredSize(new Dimension(350, 250));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        
        JLabel lblTitulo = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panelLogin.add(lblTitulo, gbc);
        
        
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setForeground(Color.LIGHT_GRAY);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panelLogin.add(lblUsuario, gbc);

        txtUsuario = new JTextField(15);
        txtUsuario.setBackground(new Color(60, 60, 60));
        txtUsuario.setForeground(Color.WHITE);
        txtUsuario.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        gbc.gridx = 1;
        gbc.gridy = 1;
        panelLogin.add(txtUsuario, gbc);
        
       
        JLabel lblContrasena = new JLabel("Contraseña:");
        lblContrasena.setForeground(Color.LIGHT_GRAY);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelLogin.add(lblContrasena, gbc);

        txtContrasena = new JPasswordField(15);
        txtContrasena.setBackground(new Color(60, 60, 60));
        txtContrasena.setForeground(Color.WHITE);
        txtContrasena.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        gbc.gridx = 1;
        gbc.gridy = 2;
        panelLogin.add(txtContrasena, gbc);
        
      
        btnIngresar = new JButton("Ingresar");
        btnIngresar.setBackground(new Color(0, 150, 136)); 
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE; 
        gbc.anchor = GridBagConstraints.CENTER; 
        panelLogin.add(btnIngresar, gbc);

    
        add(panelLogin, BorderLayout.CENTER);
        
      
        btnIngresar.addActionListener(e -> {
            String usuario = txtUsuario.getText();
            String contrasena = new String(txtContrasena.getPassword());
            try {
                if (usuarioDAO.autenticar(usuario, contrasena)) {
                    JOptionPane.showMessageDialog(this, "Acceso concedido.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    new VentanaPrincipal();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error de base de datos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        setVisible(true);
    }
}