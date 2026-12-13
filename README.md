# Evaluación Comparativa de Rendimiento entre Arquitectura Síncrona y Motor Reactivo Asíncrono

**Proyecto de Opción de Grado — Semillero de Investigación DATAMINDS**  
**Programa:** Ingeniería de Sistemas — Corporación Universitaria Minuto de Dios (UNIMINUTO)  
**Autor:** Alejandro Quintero Alzate  
**Director:** Darwin Cardozo  

---

## 1. Descripción del Proyecto
Este repositorio contiene la implementación experimental de dos arquitecturas backend en **Java 21 y Spring Boot 3** bajo **Arquitectura Hexagonal**, diseñadas para procesar ingesta transaccional bajo condiciones idénticas de hardware en contenedores (`1.0 vCPU` y `1024 MiB` de RAM):

* **`grupo-a-sincrono/` (Línea Base Bloqueante — Puerto `8081`):** Implementada con Spring Web MVC, Tomcat (*Thread-per-Request*), Spring Data JPA/JDBC y pool HikariCP.
* **`grupo-b-reactivo/` (Motor Reactivo Asíncrono — Puerto `8082`):** Implementada con Spring WebFlux, Netty (*Event Loop*), Java 21 `Records`, R2DBC, Apache Kafka y tolerancia a fallos con Resilience4j (*Circuit Breaker*, *TimeLimiter* y *Dead Letter Topic*).

---

## 2. Estructura del Monorepo
```text
dataminds-benchmark-transaccional/
├── docs/                  # Especificaciones técnicas, contratos, guía de ejecución y progreso
├── infraestructura/       # Docker Compose (PostgreSQL 16, Kafka, Zookeeper, LocalStack)
├── grupo-a-sincrono/      # Prototipo A: Arquitectura Síncrona Bloqueante
├── grupo-b-reactivo/      # Prototipo B: Motor Reactivo Asíncrono
├── pruebas-carga/         # Scripts de estrés y resiliencia en k6
└── .github/workflows/     # Pipelines de Integración Continua (GitHub Actions)
```

---

## 3. Flujo de Trabajo (GitFlow)
* `main`: Versiones estables y entregables finales validados.
* `develop`: Rama de integración continua.
* `feature/*`: Desarrollo aislado por módulo (`feature/docs-y-specs`, `feature/infraestructura-docker`, `feature/grupo-a-sincrono`, `feature/grupo-b-reactivo`, `feature/pruebas-k6`).
* `refactor/*`: Estandarización de código base y homologación de contratos REST (`refactor/grupo-a-english`).

---

## 4. Guía de Ejecución y Documentación Técnica
* **Arquitectura y decisiones de diseño:** [`docs/ARQUITECTURA_Y_DISENO.md`](docs/ARQUITECTURA_Y_DISENO.md)
* **Contratos REST y modelo de datos:** [`docs/SPECS_TECNICAS.md`](docs/SPECS_TECNICAS.md)
* **Comandos de despliegue y pruebas k6:** [`docs/GUIA_EJECUCION.md`](docs/GUIA_EJECUCION.md)
* **Control de hitos del proyecto:** [`docs/PROGRESO.md`](docs/PROGRESO.md)
