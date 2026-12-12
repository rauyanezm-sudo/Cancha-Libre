package cl.duoc.canchalibre.modelo;

public class BalonFutbol extends Balon {
    private int pesoGramos;
    private boolean certificacionOficial;
    private boolean incluyeInflador;

    public BalonFutbol() {
        super();
    }

    public BalonFutbol(int id, String marca, int anioFabricacion, int stock, double precioBase,
                       int pesoGramos, boolean certificacionOficial, boolean incluyeInflador) {
        super(id, marca, anioFabricacion, stock, precioBase);
        this.pesoGramos = pesoGramos;
        this.certificacionOficial = certificacionOficial;
        this.incluyeInflador = incluyeInflador;
    }

    public int getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(int pesoGramos) {
        this.pesoGramos = pesoGramos;
    }

    public boolean isCertificacionOficial() {
        return certificacionOficial;
    }

    public void setCertificacionOficial(boolean certificacionOficial) {
        this.certificacionOficial = certificacionOficial;
    }

    public boolean isIncluyeInflador() {
        return incluyeInflador;
    }

    public void setIncluyeInflador(boolean incluyeInflador) {
        this.incluyeInflador = incluyeInflador;
    }

    @Override
    public String getTipoBalon() {
        return "FUTBOL";
    }

    @Override
    public double calcularPrecioVenta() {
        double precio = getPrecioBase();
        if (certificacionOficial) {
            precio *= 1.15;
        }
        if (incluyeInflador) {
            precio += 3500;
        }
        return precio;
    }

    @Override
    public String toString() {
        return super.toString() + " | Peso: " + pesoGramos + "g"
                + (certificacionOficial ? " | Certificado Oficial" : "")
                + (incluyeInflador ? " | Con Inflador" : "")
                + " | Venta: $" + calcularPrecioVenta();
    }
}