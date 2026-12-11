package cl.duoc.canchalibre.modelo;

public class BalonBasquet extends Balon {
    private int tamanoAro;
    private boolean usoExterior;

    public BalonBasquet() {
        super();
    }

    public BalonBasquet(int id, String marca, int anioFabricacion, int stock, double precioBase,
                        int tamanoAro, boolean usoExterior) {
        super(id, marca, anioFabricacion, stock, precioBase);
        this.tamanoAro = tamanoAro;
        this.usoExterior = usoExterior;
    }

    public int getTamanoAro() {
        return tamanoAro;
    }

    public void setTamanoAro(int tamanoAro) {
        this.tamanoAro = tamanoAro;
    }

    public boolean isUsoExterior() {
        return usoExterior;
    }

    public void setUsoExterior(boolean usoExterior) {
        this.usoExterior = usoExterior;
    }

    @Override
    public String getTipoBalon() {
        return "BASQUET";
    }

    @Override
    public double calcularPrecioVenta() {
        double precio = getPrecioBase();
        if (usoExterior) {
            precio *= 1.10;
        }
        return precio;
    }
}