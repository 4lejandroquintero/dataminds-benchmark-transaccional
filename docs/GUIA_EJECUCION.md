# Guía de Despliegue y Reproducción Experimental

Este documento detalla los comandos exactos para levantar la infraestructura base, compilar los prototipos en contenedores con cuotas idénticas de hardware (`1.0 vCPU` y `1024 MiB` de RAM) y ejecutar el banco de estrés y resiliencia con **k6**.

---

## 1. Requisitos Previos
* **Docker Desktop** en ejecución (con soporte para Docker Compose v2).
* **Java 21 (JDK)** y **Maven 3.9+** (opcional si se ejecutan los contenedores directamente).
* **Git Bash** (en Windows se antepone `MSYS_NO_PATHCONV=1` para evitar la conversión automática de rutas en volúmenes Docker).

---

## 2. Levantar Infraestructura Base (PostgreSQL 16, Kafka y LocalStack)
Desde la raíz del repositorio:

```bash
cd infraestructura
docker compose up -d
docker ps
cd ..
```

* **PostgreSQL 16:** Puerto externo `5435` (`transaccional_db`, usuario `dataminds_user`).
* **Apache Kafka:** Puerto externo `9092` (tópicos `transacciones.ingesta.v1` y `transacciones.ingesta.dlt.v1`).
* **LocalStack (SQS/S3):** Puerto `4566`.

---

## 3. Levantar Aplicaciones con Cuotas Fijas de Hardware
Compila y despliega tanto el **Grupo A (Síncrono - puerto `8081`)** como el **Grupo B (Reactivo - puerto `8082`)** bajo límites estrictos de `1.0 vCPU` y `1024m` de RAM:

```bash
cd infraestructura
docker compose -f docker-compose.benchmark.yml up -d --build
cd ..
```

### Verificación de disponibilidad (Health Checks & Swagger UI)
* **Grupo A (Síncrono):** `http://localhost:8081/swagger-ui.html`
* **Grupo B (Reactivo):** `http://localhost:8082/swagger-ui.html`

---

## 4. Ejecución de Pruebas Unitarias y de Integración (`Testcontainers`)
Para ejecutar las pruebas automatizadas con `JUnit 5`, `StepVerifier` y `Testcontainers` (levanta contenedores efímeros aislados de PostgreSQL y Kafka):

```bash
cd grupo-a-sincrono && mvn test && cd ..
cd grupo-b-reactivo && mvn test && cd ..
```

---

## 5. Banco de Estrés Comparativo con k6 (`200 VUs` Concurrentes)

### 5.1. Corrida Grupo A — Arquitectura Síncrona Bloqueante (`8081`)
```bash
MSYS_NO_PATHCONV=1 docker run --rm -i --network host \
  -v //c/dataminds-benchmark-transaccional/pruebas-carga/k6:/scripts \
  -e TARGET_URL=http://localhost:8081/api/v1/transactions \
  -e ARCH_NAME=GRUPO_A_SINC \
  grafana/k6 run /scripts/benchmark-transaccional.js
```

### 5.2. Reinicio de Contenedores (Limpieza de Caché entre Réplicas)
```bash
docker stats --no-stream dataminds-grupo-a
docker restart dataminds-postgres dataminds-grupo-b
```

### 5.3. Corrida Grupo B — Motor Reactivo Asíncrono (`8082`)
```bash
MSYS_NO_PATHCONV=1 docker run --rm -i --network host \
  -v //c/dataminds-benchmark-transaccional/pruebas-carga/k6:/scripts \
  -e TARGET_URL=http://localhost:8082/api/v1/transactions \
  -e ARCH_NAME=GRUPO_B_REAC \
  grafana/k6 run /scripts/benchmark-transaccional.js
```

---

## 6. Prueba de Resiliencia y Circuit Breaker (`DLT`)
Simula una caída total de PostgreSQL durante 10 segundos bajo carga concurrente (`30 VUs`) para verificar el enrutamiento hacia el *Dead Letter Topic* sin pérdida de transacciones (`0.00 %` errores HTTP 5xx):

```bash
MSYS_NO_PATHCONV=1 docker run --rm -i --network host \
  -v //c/dataminds-benchmark-transaccional/pruebas-carga/k6:/scripts \
  -e TARGET_URL=http://localhost:8082/api/v1/transactions \
  -e ARCH_NAME=GRUPO_B_REAC \
  grafana/k6 run /scripts/test-resiliencia-dlt.js & \
  sleep 5 && docker pause dataminds-postgres && sleep 10 && docker unpause dataminds-postgres && wait
```

---

## 7. Apagado y Limpieza del Entorno
```bash
cd infraestructura
docker compose -f docker-compose.benchmark.yml down
docker compose down -v
cd ..
```
