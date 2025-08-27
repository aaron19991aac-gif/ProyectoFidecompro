package proyectofinal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {
    
    public boolean autenticar(String username, String password) throws SQLException {
        if ("admin".equals(username) && "1234".equals(password)) {
            return true;
        }
        return false;
    }
}