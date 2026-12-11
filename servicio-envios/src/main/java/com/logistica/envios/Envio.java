package com.logistica.envios;

/** Un envio de mercancia que viaja en un tractocamion. */
public record Envio(
        String id,
        String origen,
        String destino,
        String unidadId,
        String descripcion,
        String estado) {
}
