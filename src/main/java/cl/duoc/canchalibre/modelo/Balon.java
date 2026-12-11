package cl.duoc.canchalibre.modelo;

public abstract class Balon implements Vendible {
    private int id;
    private String marca;
    private int anioFabricacion;
    private int stock;
    private double precioBase;

    public Balon() {
    }

    public Balon(int id, String marca, int anioFabricacion, int stock, double precioBase) {
        this.id = id;
        this.marca = marca;
        this.anioFabricacion = anioFabricacion;
        this.stock = stock;
        this.precioBase = precioBase;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        this.anioFabricacion = anioFabricacion;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    // Sobrecarga 1: suma (o resta si es negativo) al stock actual
    public void actualizarStock(int cantidad) {
        this.stock += cantidad;
    }

    // Sobrecarga 2: si esVenta es true, descuenta stock; si es false, suma
    public void actualizarStock(int cantidad, boolean esVenta) {
        if (esVenta) {
            this.stock -= cantidad;
        } else {
            this.stock += cantidad;
        }
    }

    public boolean hayStock() {
        return this.stock > 0;
    }

    public abstract String getTipoBalon();

    @Override
    public String toString() {
        return "[" + getTipoBalon() + "] " + marca + " (" + anioFabricacion + ") - Stock: " + stock + " | Base: $" + precioBase;
    }
}
