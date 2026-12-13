# Arquitectura Técnica y Diseño del Sistema

Este documento describe las decisiones de diseño, patrones arquitectónicos, mecanismos de persistencia, mensajería asíncrona y estrategia de pruebas implementados en el monorepo para comparar el desempeño entre una arquitectura síncrona bloqueante (**Grupo A**) y un motor reactivo asíncrono (**Grupo B**).

---

## 1. Arquitectura Hexagonal (Puertos y Adaptadores)
Ambos prototipos fueron estructurados bajo **Arquitectura Hexagonal** para aislar la lógica de negocio de los frameworks y garantizar que las reglas del dominio sean idénticas en ambos grupos:

* **`domain/` (Núcleo puro en Java 21):**
  * Contiene la entidad `Transaction`, el enumerado `TransactionStatus`, la excepción `TransactionNotFoundException` y las interfaces de puertos (`TransactionUseCase`, `TransactionRepositoryPort`, `TransactionEventPublisherPort`).
  * **Regla estricta:** Cero anotaciones de Spring, JPA, R2DBC o Jackson. Valida reglas de negocio invariantes (monto mayor a cero y cuentas origen/destino distintas).
* **`application/service/` (Orquestación de casos de uso):**
  * Implementa `TransactionService`, encargado de garantizar **idempotencia** consultando `externalReference` antes de registrar una nueva transacción, evitando duplicados ante reintentos de red.
* **`infrastructure/adapter/` (Detalles tecnológicos):**
  * **Adaptadores de entrada (`in/`):** Controladores REST (`TransactionController`), DTOs inmutables con `Records` de Java 21 (`TransactionRequest`, `TransactionResponse`), manejo global de excepciones (`@RestControllerAdvice`) y consumidores de Kafka.
  * **Adaptadores de salida (`out/`):** Traductores entre el modelo de dominio y las entidades de persistencia (`TransactionPersistenceAdapter` / `TransactionR2dbcAdapter`), además del publicador de eventos hacia Kafka.

---

## 2. Comparativa Técnica: Grupo A vs. Grupo B

### 2.1. Grupo A — Línea Base Síncrona Bloqueante (`grupo-a-sincrono`)
* **Motor web:** Spring Web MVC sobre **Apache Tomcat** bajo el modelo *Thread-per-Request* (un hilo del sistema operativo queda bloqueado esperando desde que llega la petición HTTP hasta que responde PostgreSQL).
* **Persistencia:** Spring Data JPA / Hibernate sobre **JDBC** con pool de conexiones **HikariCP** (`maximum-pool-size=20`).
* **Transaccionalidad:** `@Transactional` clásico sobre hilo bloqueante.

### 2.2. Grupo B — Motor Reactivo Asíncrono (`grupo-b-reactivo`)
* **Motor web:** Spring WebFlux sobre **Netty** bajo el modelo *Event Loop* no bloqueante (pocos hilos atienden miles de conexiones concurrentes mediante eventos y contrapresión / *backpressure* con Project Reactor `Mono`).
* **Persistencia:** Spring Data **R2DBC** (`r2dbc-postgresql`), ejecutando consultas SQL de forma completamente asíncrona sin bloquear hilos durante la espera de entrada/salida (I/O) de red.
* **Desacoplamiento con Apache Kafka:**
  * Una vez persistida la transacción en PostgreSQL, `KafkaTransactionEventPublisher` publica el evento `TransactionEventPayload` en el tópico **`transacciones.ingesta.v1`** (3 particiones, `acks=all`).
  * `KafkaTransactionConsumer` escucha dicho tópico de forma asíncrona para simular el procesamiento downstream sin penalizar la latencia de respuesta al cliente.

---

## 3. Tolerancia a Fallos: Resilience4j y Dead Letter Topic (DLT)
Para evitar fallos en cascada cuando la base de datos o un servicio externo se degrada, `TransactionService` en el Grupo B está protegido con **`@CircuitBreaker(name = "transactionIngestion")`** y **`TimeLimiter`**:

1. **Estado Cerrado (*Closed*):** Opera normalmente guardando en PostgreSQL y publicando en `transacciones.ingesta.v1` (responde **`201 Created`**).
2. **Apertura del Circuito (*Open*):** Si falla al menos el **50 %** de una ventana deslizante de **20 peticiones** (con mínimo 10 llamadas) o se supera el timeout de **3 segundos**, el disyuntor se abre durante **10 segundos** para proteger la base de datos.
3. **Contingencia sin pérdida de datos (*Fallback + DLT*):** Mientras el circuito está abierto (o ante un timeout puntual), el método `fallbackRegisterTransaction` intercepta la excepción, marca la transacción en estado **`QUEUED`**, la publica en el *Dead Letter Topic* **`transacciones.ingesta.dlt.v1`** junto con el motivo del fallo y responde **`202 Accepted`** al cliente (logrando `0,00 %` de errores HTTP 5xx).

---

## 4. Documentación Interactiva (OpenAPI / Swagger UI)
Ambos microservicios integran `springdoc-openapi` (v2.8.3) para exponer sus contratos REST equivalentes y permitir pruebas manuales en vivo:
* **Grupo A (Síncrono):** `http://localhost:8081/swagger-ui.html`
* **Grupo B (Reactivo):** `http://localhost:8082/swagger-ui.html`

---

## 5. Estrategia de Pruebas Automatizadas y Rendimiento
1. **Pruebas Unitarias Deterministas:**
   * **Grupo A (`TransactionServiceTest`):** JUnit 5 + Mockito validando registro síncrono, idempotencia y excepciones de negocio.
   * **Grupo B (`TransactionServiceTest`):** JUnit 5 + Mockito + **`StepVerifier`** (`reactor-test`), verificando paso a paso las emisiones de flujos reactivos `Mono` y el desvío al DLT en el *fallback*.
2. **Pruebas de Integración Reales (`Testcontainers`):**
   * `ReactiveIngestionIntegrationTest` levanta contenedores efímeros reales de **`postgres:16-alpine`** y **`confluentinc/cp-kafka:7.6.1`** para probar el flujo completo de extremo a extremo (`WebTestClient` -> WebFlux -> R2DBC -> Kafka).
3. **Pruebas de Carga y Resiliencia (`k6`):**
   * Ejecutadas en contenedores aislados con cuotas idénticas de hardware (`1.0 vCPU`, `1024 MiB RAM`, Heap `-Xms512m -Xmx768m`), reiniciando PostgreSQL y el servicio entre réplicas para evitar contaminación de caché.
