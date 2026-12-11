package com.logistica.envios;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/envios")
public class EnvioController {

    private final EnvioService servicio;
    private final FlotaClient flota;
    private final CircuitBreakerFactory circuitBreakerFactory;

    public EnvioController(EnvioService servicio, FlotaClient flota,
                           CircuitBreakerFactory circuitBreakerFactory) {
        this.servicio = servicio;
        this.flota = flota;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    @GetMapping
    public List<Envio> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Envio> porId(@PathVariable String id) {
        return servicio.buscar(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Envio no encontrado: " + id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Envio crear(@RequestBody NuevoEnvio nuevo) {
        return servicio.crear(nuevo);
    }

    /**
     * EJEMPLO DE RESILIENCIA: el rastreo combina el envio con el estado
     * en vivo de la unidad (servicio-flota). La llamada va protegida por
     * un Circuit Breaker (Resilience4j, instancia "flota"): si flota no
     * responde, el breaker se abre y entra el fallback, que devuelve el
     * envio con la unidad marcada NO_DISPONIBLE y el mensaje de que se
     * muestra el ultimo estado conocido, en lugar de tumbar la peticion
     * con un error 500.
     */
    @GetMapping("/{id}/rastreo")
    public Map<String, Object> rastreo(@PathVariable String id) {
        Envio envio = servicio.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Envio no encontrado: " + id));
        Map<String, Object> estadoUnidad = circuitBreakerFactory.create("flota").run(
                () -> flota.estadoUnidad(envio.unidadId()),
                t -> Map.of(
                        "estado", "NO_DISPONIBLE",
                        "mensaje", "Flota no responde por el momento, se muestra el ultimo estado conocido"));
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("envioId", envio.id());
        respuesta.put("origen", envio.origen());
        respuesta.put("destino", envio.destino());
        respuesta.put("estadoEnvio", envio.estado());
        respuesta.put("unidad", estadoUnidad);
        return respuesta;
    }
}
