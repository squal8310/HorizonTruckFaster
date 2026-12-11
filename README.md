# Logistica Terrestre — Microservicios con Spring Cloud

Ejemplo sencillo de una empresa de logistica de transporte terrestre
(mercancia en tractocamiones), construido con Spring Boot 3.3.5,
Spring Cloud 2023.0.3 y Maven. Se va a ir evolucionando poco a poco.

## Arquitectura

```
                    +------------------+
                    |   Config Server  |  puerto 8888
                    | (config central) |
                    +--------+---------+
                             |
  Cliente --> +--------------+--------------+      +------------------+
              |  API Gateway (8080)   |----->| servicio-envios    |
              |  rutas + Circuit     |      | (8081)             |
              |  Breaker + fallback  |      |  - GET /envios     |
              +----------+-----------+      |  - POST /envios    |
                         |                  |  - GET /envios/{id}|
              +----------+-----------+      |    /rastreo        |
              |  Eureka (8761)       |      +---------+----------+
              |  registro de         |                | Feign + Circuit
              |  servicios           |                | Breaker (fallback)
              +----------------------+                v
                                           +------------------+
                                           | servicio-flota   |
                                           | (8082)           |
                                           |  - GET /unidades |
                                           |  - GET /unidades |
                                           |    /{id}/estado  |
                                           +------------------+
```

## Orden de arranque

En terminales separadas, en este orden (cada una tarda unos segundos):

```bash
export JAVA_HOME=$HOME/workspace/android-tools/jdk-17.0.21+9
MVN=$HOME/workspace/android-tools/apache-maven-3.9.9/bin/mvn

cd config-server     && $MVN spring-boot:run
cd discovery-server  && $MVN spring-boot:run
cd servicio-flota    && $MVN spring-boot:run
cd servicio-envios   && $MVN spring-boot:run
cd api-gateway       && $MVN spring-boot:run
```

O compilar todo primero:

```bash
$MVN clean package -DskipTests
java -jar config-server/target/config-server-1.0.0.jar
# ... igual con cada modulo
```

## Endpoints publicados (por el Gateway, puerto 8080)

| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | http://localhost:8080/envios | Lista todos los envios |
| GET | http://localhost:8080/envios/ENV-001 | Un envio por id |
| POST | http://localhost:8080/envios | Crea un envio (JSON) |
| GET | http://localhost:8080/envios/ENV-001/rastreo | Rastreo: envio + estado en vivo de la unidad |
| GET | http://localhost:8080/flota/unidades | Lista las unidades (tractocamiones) |
| GET | http://localhost:8080/flota/unidades/TRAC-01 | Una unidad por id |
| GET | http://localhost:8080/flota/unidades/TRAC-01/estado | Estado en vivo de la unidad |

Ejemplo de alta:

```bash
curl -X POST http://localhost:8080/envios \
  -H "Content-Type: application/json" \
  -d '{"origen":"Chiconcuac, MEX","destino":"Puebla, PUE","unidadId":"TRAC-01","descripcion":"Carga general"}'
```

Consola de Eureka: http://localhost:8761

## Ejemplo de resiliencia

`GET /envios/ENV-001/rastreo` llama a servicio-flota con OpenFeign
protegido por un Circuit Breaker (Resilience4j, instancia `flota`):

1. Con todo arriba, el rastreo trae el estado en vivo de la unidad.
2. Apaga servicio-flota y repite la llamada varias veces: el breaker se
   abre y entra el fallback, que devuelve el envio con la unidad marcada
   `NO_DISPONIBLE` y el mensaje de que se muestra el ultimo estado
   conocido, en lugar de un error 500.
3. El Gateway tambien tiene Circuit Breaker por ruta: si un servicio
   esta caido, responde 503 con un JSON de `SERVICIO_NO_DISPONIBLE`.

## Evolucion pendiente (proximos pasos)

1. Base de datos con Spring Data JPA (envios y unidades persistentes).
2. Seguridad con Spring Security + JWT en el Gateway.
3. Mensajeria asincrona con Kafka (eventos de envio: creado, en camino, entregado).
4. Trazado distribuido con Micrometer Tracing + Zipkin.
5. Docker y docker-compose para levantar todo con un comando.
