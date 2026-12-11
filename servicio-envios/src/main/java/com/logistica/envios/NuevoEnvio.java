package com.logistica.envios;

/** Datos que manda el cliente para crear un envio. */
public record NuevoEnvio(
        String origen,
        String destino,
        String unidadId,
        String descripcion) {
}
