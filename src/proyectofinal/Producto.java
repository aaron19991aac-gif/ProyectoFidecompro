package proyectofinal;

import java.io.Serializable;

public class Producto implements Serializable {
    private long id;
    private String nombre;
    private String tipo;
    private double precio;
    private int stock;

    public Producto(long id, String nombre, String tipo, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.precio = precio;
        this.stock = stock;
    }

    public void actualizarStock(int cantidad) throws Exception {
        if (this.stock + cantidad < 0) {
            throw new Exception("Stock insuficiente.");
        }
        this.stock += cantidad;
    }


    public long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }

    @Override
    public String toString() {
        return nombre;
    }
}