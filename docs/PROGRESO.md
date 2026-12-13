# Control de Progreso del Proyecto — DATAMINDS UNIMINUTO

## Etapa 1: Cimientos del Monorepo y Documentación
- [x] Repositorio GitHub creado (`4lejandroquintero/dataminds-benchmark-transaccional`)
- [x] Estructura base y ramas GitFlow (`main`, `develop`, `feature/docs-y-specs`)
- [x] `.gitignore`, `README.md`, `docs/SPECS_TECNICAS.md` y `docs/PROGRESO.md`
- [x] Merge de `feature/docs-y-specs` hacia `develop`

## Etapa 2: Infraestructura en Contenedores (`infraestructura/`)
- [x] `infraestructura/postgres/init.sql`
- [x] `infraestructura/docker-compose.yml` (PostgreSQL 16 + Kafka + Zookeeper + LocalStack)

## Etapa 3: Grupo A — Línea Base Síncrona (`grupo-a-sincrono/`)
- [X] Proyecto Maven Java 21 + Spring Web MVC + JDBC/JPA + OpenAPI
- [X] Arquitectura Hexagonal (`domain`, `application`, `infrastructure`)
- [X] Dockerfile con límites fijos (`1.0 vCPU`, `1024m`)

## Etapa 4: Grupo B — Motor Reactivo Asíncrono (`grupo-b-reactivo/`)
- [x] Proyecto Maven Java 21 + Spring WebFlux + R2DBC + Kafka + Resilience4j
- [x] Arquitectura Hexagonal (`domain`, `application`, `infrastructure`) + DLT
- [x] Pruebas unitarias con `StepVerifier` e integración con `Testcontainers`
- [x] Dockerfile con límites fijos (`1.0 vCPU`, `1024m`)

## Etapa 5: Banco de Estrés (`pruebas-carga/`) y Cierre de Tesis
- [ ] Scripts k6 (carga progresiva, estrés y falla controlada)
- [ ] Recolección de métricas (p50, p95, p99, RPS, Heap/CPU, HTTP 5xx)
- [ ] Redacción final de Capítulos 4, 5 y Apéndices C, D, E en `v6`
