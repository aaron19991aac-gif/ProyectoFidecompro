package proyectofinal;

import javax.swing.*;
import java.awt.*;

public class PanelBienvenida extends JPanel {
    public PanelBienvenida() {
        setLayout(new GridBagLayout());
        JLabel titulo = new JLabel("Bienvenido a Fidecompro");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        add(titulo);
    }
}