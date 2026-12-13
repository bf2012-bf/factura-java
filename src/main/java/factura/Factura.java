package factura;

import java.util.ArrayList;
import java.util.List;

public class Factura {

    public static final double IVA = 0.15;

    private final ServicioPrecios precios;
    private final List<double[]> lineas = new ArrayList<>(); // {cantidad, precioUnitario}
    private double porcentajeDescuento = 0;

    public Factura(ServicioPrecios precios) {
        this.precios = precios;
    }

    public void agregar(String codigo, int cantidad) {
        double precio = precios.precioDe(codigo);
        lineas.add(new double[] {cantidad, precio});
    }

    public void aplicarDescuento(double porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("Descuento inválido");
        }
        this.porcentajeDescuento = porcentaje;
    }

    public double subtotal() {
        double suma = 0;
        for (double[] linea : lineas) {
            suma += linea[0] * linea[1];
        }
        return redondear(suma);
    }

    public double descuento() {
        return redondear(subtotal() * porcentajeDescuento / 100);
    }

    public double iva() {
        return redondear((subtotal() - descuento()) * IVA);
    }

    public double total() {
        double conIva = subtotal() * (1 + IVA);
        return redondear(conIva - descuento());
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
