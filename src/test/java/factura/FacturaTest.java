package factura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class FacturaTest {

    private ServicioPrecios precios;
    private Factura factura;

    @BeforeEach
    void preparar() {
        precios = mock(ServicioPrecios.class);
        when(precios.precioDe("CUADERNO")).thenReturn(2.50);
        when(precios.precioDe("MOCHILA")).thenReturn(30.00);
        when(precios.precioDe("MARCADOR")).thenReturn(3.00);
        factura = new Factura(precios);
    }

    @Test
    void subtotalMultiplicaCantidadPorPrecio() {
        factura.agregar("CUADERNO", 4);

        assertEquals(10.00, factura.subtotal(), 0.001);
    }

    @Test
    void ivaEsQuincePorCientoSinDescuento() {
        // Preparar: 2 mochilas de 30 dólares = 60 de subtotal
        when(precios.precioDe("MOCHILA")).thenReturn(30.00);
        factura.agregar("MOCHILA", 2);
 
        // Actuar y comprobar: 15 % de 60 = 9
        assertEquals(9.00, factura.iva(), 0.001);
    }

    // R1: agregar(codigo, cantidad): la cantidad debe ser 1 o más. Si no, lanza IllegalArgumentException.
    @Test
    void agregarCantidadCeroLanzaExcepcion() { // no pass
        assertThrows(IllegalArgumentException.class, () -> factura.agregar("CUADERNO", 0));
    }

    @Test
    void agregarCantidadMenorACeroLanzaExcepcion() { // no pass
        assertThrows(IllegalArgumentException.class, () -> factura.agregar("CUADERNO", -1));
    }

    // R2: El subtotal es la suma de cantidad × precio unitario de cada producto.
    @Test
    void subtotalEsSumaCAntidadPorPrecio() {  //pass
        // Preparar: 5 cuadernos, 2 mochilas -> 12.5 + 60 = 72.5
        factura.agregar("CUADERNO", 5);
        factura.agregar("MOCHILA", 2);

        // Actuar y comprobar: assertEquals(esperado, obtenido, 0.001)
        assertEquals(72.50, factura.subtotal(), 0.001);
    }

    // R3: aplicarDescuento(porcentaje): el porcentaje va de 0 a 100. Si no, lanza IllegalArgumentException
    @Test
    void descuentoMayorACienLanzaExcepcion() { // pass
        assertThrows(IllegalArgumentException.class, () -> factura.aplicarDescuento(101));
    }

    // @Test
    void descuentoMenorACeroLanzaExcepcion() { // pass
        assertThrows(IllegalArgumentException.class, () -> factura.aplicarDescuento(-1));
    }

    // R4: El descuento se aplica al subtotal antes del IVA.    
    @Test
    void descuentoAplicaASubtotal() { // pass
        // Preparar: 5 cuadernos, 4 marcadores -> 12.5 + 12 = 24.5
        factura.agregar("CUADERNO", 5);
        factura.agregar("MARCADOR", 4);
        factura.aplicarDescuento(30.00);

        // Actuar y comprobar: R4 -> 30% de 24.5 = 7.35
        assertEquals(7.35, factura.descuento(), 0.001);
    }

    // R5: El IVA es el 15 % de (subtotal − descuento).
    @Test
    void ivaEsQuincePorCientoDeSubtotalMenosDescuento() { // pass
        // Preparar: 5 cuadernos, 4 marcadores -> 12.5 + 12 = 24.5
        factura.agregar("CUADERNO", 5);
        factura.agregar("MARCADOR", 4);
        factura.aplicarDescuento(30.00);

        // Actuar y comprobar: R4 y R5 -> 24.5 - 7.35 = 17.15 --> 15% de 17.15 = 2.5725
        assertEquals(2.57, factura.iva(), 0.001);
    }

    // R6: El total es subtotal − descuento + IVA, redondeado a 2 decimales.
    @Test
    void descuentoSeAplicaAntesDelIva() { // no pass
        // Preparar: 5 cuadernos, 4 marcadores -> 12.5 + 12 = 24.5
        factura.agregar("CUADERNO", 5);
        factura.agregar("MARCADOR", 4);
        factura.aplicarDescuento(30.00);

        // Actuar y comprobar: R4 y R6 -> 24.5 - 7.35 + 2.5725 = 19.7225 --> 19.72
        assertEquals(19.72, factura.total(), 0.001);
    }

    @Test
    void DescuentoCienPorCientoDaTotalCero() { // no pass
        // Preparar: 5 cuadernos, 4 marcadores
        factura.agregar("CUADERNO", 5);
        factura.agregar("MARCADOR", 4);
        factura.aplicarDescuento(100.00);

        // Actuar y comprobar: R4 y R6 -> 24.5 - 7.35 + 2.5725 = 19.7225 --> 19.72 // 20.82
        assertEquals(0.00, factura.total(), 0.001);
    }

    @Test
    void facturaVaciaTieneTotalCero() { // pass
        assertEquals(0.00, factura.total(), 0.001);
    }

    // R7 Cada producto agregado consulta su precio al servicio una sola vez.
    @Test
    void consultaElPrecioUnaSolaVezPorProducto() { // pass
        factura.agregar("MARCADOR", 4);
        verify(precios, times(1)).precioDe("MARCADOR");
    }
}
