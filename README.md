# Evaluación Comparativa de Rendimiento entre Arquitectura Síncrona y Motor Reactivo Asíncrono

**Proyecto de Opción de Grado — Semillero de Investigación DATAMINDS**  
**Programa:** Ingeniería de Sistemas — Corporación Universitaria Minuto de Dios (UNIMINUTO)  
**Autor:** Alejandro Quintero Alzate  
**Director:** Darwin Cardozo  

---

## 1. Descripción del Proyecto
Este repositorio contiene la implementación experimental de dos arquitecturas backend en **Java 21 y Spring Boot 3** bajo **Arquitectura Hexagonal**, diseñadas para procesar ingesta transaccional bajo condiciones idénticas de hardware en contenedores:

* **`grupo-a-sincrono/` (Línea Base Bloqueante):** Implementada con Spring Web MVC, Tomcat (*Thread-per-Request*), Spring Data JDBC/JPA y pool HikariCP.
* **`grupo-b-reactivo/` (Motor Reactivo Asíncrono):** Implementada con Spring WebFlux, Netty (*Event Loop*), Java 21 `Records`, R2DBC, Apache Kafka y tolerancia a fallos con Resilience4j (*Circuit Breaker*, *Retry*, *Timeout* y *Dead Letter Topic*).

## 2. Estructura del Monorepo
```text
dataminds-benchmark-transaccional/
├── docs/                  # Especificaciones técnicas, contratos y control de progreso
├── infraestructura/       # Docker Compose (PostgreSQL 16, Kafka, Zookeeper, LocalStack)
├── grupo-a-sincrono/      # Prototipo A: Arquitectura Síncrona Bloqueante
├── grupo-b-reactivo/      # Prototipo B: Motor Reactivo Asíncrono (Backend Tridente)
├── pruebas-carga/         # Scripts de estrés en k6 y colecciones Postman
└── .github/workflows/     # Pipelines de Integración Continua (GitHub Actions)
```

## 3. Flujo de Trabajo (GitFlow)
* `main`: Versiones estables y entregables finales validados.
* `develop`: Rama de integración continua.
* `feature/*`: Desarrollo aislado por módulo (`feature/docs-y-specs`, `feature/infraestructura-docker`, `feature/grupo-a-sincrono`, `feature/grupo-b-reactivo`, `feature/pruebas-k6`).
