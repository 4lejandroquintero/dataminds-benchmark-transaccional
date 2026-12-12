# Especificaciones Técnicas y Contratos Experimentales

Este documento fija las reglas de igualdad experimental para que el **Grupo A (Síncrono)** y el **Grupo B (Reactivo)** sean 100 % comparables bajo el diseño cuasiexperimental de la investigación.

---

## 1. Cuotas Fijas de Hardware en Docker (Igualdad de Condiciones)
Ambos contenedores de aplicación correrán bajo exactamente los mismos límites de recursos:
* **CPU:** `1.0 vCPU` (`cpus: '1.0'`)
* **Memoria RAM contenedor:** `1024 MB` (`mem_limit: 1024m`)
* **Memoria Heap JVM:** `-Xms512m -Xmx768m`
* **Base de datos:** PostgreSQL 16 (instancia limpia reiniciada entre réplicas).

---

## 2. Modelo de Datos (PostgreSQL 16)
Tabla única `transacciones`:
* `id` (`UUID`, Primary Key)
* `referencia_externa` (`VARCHAR(64)`, Unique, Not Null — clave de idempotencia)
* `cuenta_origen` (`VARCHAR(32)`, Not Null)
* `cuenta_destino` (`VARCHAR(32)`, Not Null)
* `monto` (`NUMERIC(15, 2)`, Not Null, `> 0`)
* `moneda` (`VARCHAR(3)`, Not Null — ej. `COP`, `USD`)
* `estado` (`VARCHAR(20)`, Not Null — `PROCESADA`, `EN_COLA`, `RECHAZADA`, `FALLIDA_DLT`)
* `arquitectura_origen` (`VARCHAR(20)`, Not Null — `GRUPO_A_SINC` o `GRUPO_B_REAC`)
* `fecha_creacion` (`TIMESTAMP WITH TIME ZONE`, Not Null)

---

## 3. Contrato REST Equivalente (Puertos de Entrada)
* **Grupo A (Síncrono):** `http://localhost:8081`
* **Grupo B (Reactivo):** `http://localhost:8082`

### Endpoints obligatorios en ambos grupos:
1. **`POST /api/v1/transacciones`** (Ingesta transaccional)
   * **Request JSON:**
     ```json
     {
       "referenciaExterna": "TX-2026-00001",
       "cuentaOrigen": "1002003001",
       "cuentaDestino": "9008007002",
       "monto": 250000.00,
       "moneda": "COP"
     }
     ```
   * **Response `201 Created`:**
     ```json
     {
       "id": "550e8400-e29b-41d4-a716-446655440000",
       "referenciaExterna": "TX-2026-00001",
       "estado": "PROCESADA",
       "arquitecturaOrigen": "GRUPO_B_REAC",
       "fechaCreacion": "2026-12-12T18:00:00Z"
     }
     ```
2. **`GET /api/v1/transacciones/{id}`** (Consulta por ID -> `200 OK` o `404 Not Found`).
3. **`GET /api/v1/transacciones/health`** (Verificación rápida de estado y métricas JVM).

---

## 4. Tópicos de Mensajería (Solo Grupo B — Apache Kafka)
* **Tópico principal de ingesta:** `transacciones.ingesta.v1`
* **Dead Letter Topic (Resiliencia):** `transacciones.ingesta.dlt.v1`
