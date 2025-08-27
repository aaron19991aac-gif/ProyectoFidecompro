package proyectofinal;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Factura {
    private long id;
    private Cliente cliente;
    private List<DetalleFactura> detalles = new ArrayList<>();
    private LocalDateTime fecha;

    public Factura(Cliente cliente) {
        this.cliente = cliente;
        this.fecha = LocalDateTime.now();
    }
    
    public Factura(long id, Cliente cliente, LocalDateTime fecha) {
        this.id = id;
        this.cliente = cliente;
        this.fecha = fecha;
    }

    public void agregarDetalle(DetalleFactura detalle) {
        detalles.add(detalle);
    }
    
    public double calcularTotal() {
        return detalles.stream().mapToDouble(DetalleFactura::calcularSubtotal).sum();
    }
    
    public void imprimirFactura() {
        System.out.println("--- FACTURA FIDECOMPRO ---");
        System.out.println("No. Factura: " + id);
        System.out.println("Fecha: " + fecha);
        System.out.println("Cliente: " + cliente.getNombre());
        System.out.println("Cédula: " + cliente.getCedula());
        System.out.println("--------------------------");
        System.out.println("Detalle de productos:");
        detalles.forEach(System.out::println);
        System.out.println("--------------------------");
        System.out.printf("TOTAL A PAGAR: ₡%.2f%n", calcularTotal());
        System.out.println("--------------------------");
    }

    public long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
    
    public List<DetalleFactura> getDetalles() {
        return detalles;
    }
}