package com.logistica.flota;

/** Un tractocamion de la flota. */
public record Unidad(
        String id,
        String placas,
        String modelo,
        String chofer,
        String estado,
        String ubicacion) {
}
