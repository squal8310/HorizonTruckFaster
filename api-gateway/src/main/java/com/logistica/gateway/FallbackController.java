package com.logistica.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Respuestas de respaldo del Gateway cuando un servicio no responde
 * y su Circuit Breaker esta abierto.
 */
@RestController
public class FallbackController {

    @RequestMapping("/fallback/envios")
    public ResponseEntity<Map<String, Object>> enviosFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "error", "SERVICIO_NO_DISPONIBLE",
                "mensaje", "El servicio de envios no responde por el momento, intenta de nuevo mas tarde"));
    }

    @RequestMapping("/fallback/flota")
    public ResponseEntity<Map<String, Object>> flotaFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "error", "SERVICIO_NO_DISPONIBLE",
                "mensaje", "El servicio de flota no responde por el momento, intenta de nuevo mas tarde"));
    }
}
