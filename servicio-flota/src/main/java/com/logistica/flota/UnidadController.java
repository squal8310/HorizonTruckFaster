package com.logistica.flota;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/unidades")
public class UnidadController {

    private final List<Unidad> unidades = List.of(
            new Unidad("TRAC-01", "12-AB-3C", "Kenworth T680", "Mario Martinez",
                    "EN_RUTA", "Km 120, Autopista MEX-QRO"),
            new Unidad("TRAC-02", "45-DE-6F", "Freightliner Cascadia", "Ana Lopez",
                    "EN_PATIO", "Patio Toluca, MEX"),
            new Unidad("TRAC-03", "78-GH-9J", "Volvo VNL 860", "Carlos Ruiz",
                    "EN_MANTENIMIENTO", "Taller Chiconcuac, MEX"));

    @GetMapping
    public List<Unidad> listar() {
        return new ArrayList<>(unidades);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Unidad> porId(@PathVariable String id) {
        return unidades.stream()
                .filter(u -> u.id().equalsIgnoreCase(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada: " + id));
    }

    /**
     * Estado en vivo de una unidad. Lo consume servicio-envios
     * para el endpoint de rastreo (GET /envios/{id}/rastreo).
     */
    @GetMapping("/{id}/estado")
    public Map<String, Object> estado(@PathVariable String id) {
        Unidad unidad = unidades.stream()
                .filter(u -> u.id().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada: " + id));
        return Map.of(
                "unidadId", unidad.id(),
                "placas", unidad.placas(),
                "chofer", unidad.chofer(),
                "estado", unidad.estado(),
                "ubicacion", unidad.ubicacion(),
                "velocidadKmh", unidad.estado().equals("EN_RUTA") ? 85 : 0);
    }
}
