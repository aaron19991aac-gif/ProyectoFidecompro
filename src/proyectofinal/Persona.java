package proyectofinal;

public abstract class Persona {
    protected String nombre;
    protected String cedula;

    public Persona(String nombre, String cedula) {
        this.nombre = nombre;
        this.cedula = cedula;
    }

    public abstract String getDetalles();

    public String getNombre() {
        return nombre;
    }

    public String getCedula() {
        return cedula;
    }
}