package com.logistica.envios;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Cliente declarativo hacia servicio-flota.
 * Feign resuelve el nombre en Eureka y balancea entre instancias.
 */
@FeignClient(name = "servicio-flota")
public interface FlotaClient {

    @GetMapping("/unidades/{id}/estado")
    Map<String, Object> estadoUnidad(@PathVariable("id") String id);
}
