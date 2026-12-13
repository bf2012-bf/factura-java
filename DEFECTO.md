 agregarCantidadCeroLanzaExcepcion: no lanza error IllegalArgumentException, permite pasar cantidad cero, según R1 no debería.
 agregarCantidadMenorACeroLanzaExcepcion: no lanza error IllegalArgumentException, permite pasar cantidad menor a cero, según R1 no debería.
 descuentoSeAplicaAntesDelIva: con subtotal 24.5 y descuento 30% da 20.82 pero debe dar 19.72 según R4 y R6.
 DescuentoCienPorCientoDaTotalCero: con 100% de descuento da 3.67, debe dar 0.00, falla por causa de error de descuentoSeAplicaAntesDelIva.