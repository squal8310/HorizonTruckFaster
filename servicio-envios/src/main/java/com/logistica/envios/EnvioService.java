package com.logistica.envios;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Almacen en memoria de los envios.
 * En la siguiente evolucion se cambia por una base de datos con Spring Data JPA.
 */
@Service
public class EnvioService {

    private final Map<String, Envio> envios = new ConcurrentHashMap<>();

    public EnvioService() {
        envios.put("ENV-001", new Envio("ENV-001", "Chiconcuac, MEX", "Guadalajara, JAL",
                "TRAC-01", "Barbacoa y productos refrigerados", "EN_CAMINO"));
        envios.put("ENV-002", new Envio("ENV-002", "Toluca, MEX", "Monterrey, NL",
                "TRAC-02", "Refacciones automotrices", "EN_RUTA"));
    }

    public List<Envio> listar() {
        return new ArrayList<>(envios.values());
    }

    public Optional<Envio> buscar(String id) {
        return Optional.ofNullable(envios.get(id));
    }

    public Envio crear(NuevoEnvio nuevo) {
        String id = "ENV-" + String.format("%03d", envios.size() + 1);
        Envio envio = new Envio(id, nuevo.origen(), nuevo.destino(),
                nuevo.unidadId(), nuevo.descripcion(), "RECIBIDO");
        envios.put(id, envio);
        return envio;
    }
}
