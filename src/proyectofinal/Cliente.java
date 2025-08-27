package proyectofinal;

public class Cliente extends Persona {
    private long id;
    private String direccion;
    private String telefono;
    private String correo;

    public Cliente(long id, String nombre, String cedula, String direccion, String telefono, String correo) {
        super(nombre, cedula);
        this.id = id;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo = correo;
    }

    @Override
    public String getDetalles() {
        return "ID: " + id + ", Nombre: " + nombre + ", Cedula: " + cedula + ", Dirección: " + direccion + ", Teléfono: " + telefono + ", Correo: " + correo;
    }

    public long getId() { 
        return id; 
    }
    
    public String getDireccion() { 
        return direccion; 
    }
    
    public String getTelefono() { 
        return telefono; 
    }
    
    public String getCorreo() { 
        return correo; 
    }
    
    @Override
    public String toString() {
        return nombre + " - " + cedula;
    }
}