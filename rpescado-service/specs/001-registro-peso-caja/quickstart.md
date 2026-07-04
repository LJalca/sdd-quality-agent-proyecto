# Quickstart: Registro digital de peso por caja

**Feature**: `001-registro-peso-caja`  
**Date**: 2026-06-27

Guía de validación end-to-end. Referencias:
[data-model.md](./data-model.md) ·
[`src/main/resources/openapi/recepcion-api.yaml`](../../src/main/resources/openapi/recepcion-api.yaml)

## Prerequisites

- Java 25 JDK
- Gradle wrapper (`./gradlew`)
- Feature implementada según `plan.md` y `tasks.md`
- Perfil **`dev`** activo (default) — carga `db/schema.sql` + `db/data.sql`

## 0. Datos precargados (perfil dev)

Al iniciar con perfil `dev`, el servicio carga automáticamente:

| Recurso | Contenido |
|---------|-----------|
| `src/main/resources/db/schema.sql` | Tablas `descarga_camion`, `registro_peso_caja` |
| `src/main/resources/db/data.sql` | Descarga demo ACTIVA + registro caja 1 |

**Descarga demo precargada**:

- ID: `11111111-1111-1111-1111-111111111111`
- Camión: `CAM-DEMO-001`
- Registro existente: caja 1, 18.50 kg

Validación rápida sin POST previo:

```bash
curl -s "http://localhost:8080/api/v1/descargas/11111111-1111-1111-1111-111111111111/registros-peso" | jq .
```

**Expected**: HTTP 200, `total: 1`, registro con caja 1.

## 1. Build y generación de stubs

```bash
./gradlew openApiGenerate compileJava
```

Input del generador: `src/main/resources/openapi/recepcion-api.yaml`

Verificar delegates en `build/generated/openapi/src/main/java/org/ups/rpescado/api/generated/`.

## 2. Ejecutar la aplicación

```bash
./gradlew bootRun
```

Servidor en `http://localhost:8080` (perfil `dev`).

## 3. Escenario happy path (curl)

### 3.1 Iniciar descarga

```bash
curl -s -X POST http://localhost:8080/api/v1/descargas \
  -H "Content-Type: application/json" \
  -d '{"identificadorCamion":"CAM-001","operadorId":"op.recepcion.01"}' | jq .
```

Guardar `id` como `DESCARGA_ID`.

**Expected**: HTTP 201, `estado: "ACTIVA"`, `turno` según hora actual.

### 3.2 Registrar peso de caja

```bash
curl -s -X POST "http://localhost:8080/api/v1/descargas/${DESCARGA_ID}/registros-peso" \
  -H "Content-Type: application/json" \
  -d '{"numeroCaja":1,"pesoKg":25.5,"operadorId":"op.recepcion.01"}' | jq .
```

**Expected**: HTTP 201 con `fechaRegistro`, `turno`, `numeroCaja: 1`, `pesoKg: 25.5`.

### 3.3 Consultar registros de la descarga

```bash
curl -s "http://localhost:8080/api/v1/descargas/${DESCARGA_ID}/registros-peso" | jq .
```

**Expected**: HTTP 200, `total: 1`, lista con el registro anterior.

### 3.4 Finalizar descarga (edge case tests)

```bash
curl -s -X PATCH "http://localhost:8080/api/v1/descargas/${DESCARGA_ID}/finalizar" | jq .
curl -s -X POST "http://localhost:8080/api/v1/descargas/${DESCARGA_ID}/registros-peso" \
  -H "Content-Type: application/json" \
  -d '{"numeroCaja":99,"pesoKg":10,"operadorId":"op.recepcion.01"}' | jq .
```

**Expected**: PATCH 200 `estado: FINALIZADA`; POST registro 409 `DESCARGA_NO_ACTIVA`.

## 4. Escenarios de validación BDD

| Escenario spec | Acción | Expected |
|----------------|--------|----------|
| AC-1 Registro exitoso | POST registro en descarga ACTIVA | 201 + metadatos automáticos |
| AC-3 Consulta registros | GET registros descarga demo | 200, total ≥ 1 |
| AC-4 Peso inválido | POST con `pesoKg: 0` | 400 `PESO_INVALIDO` |
| Edge: caja duplicada | POST mismo `numeroCaja` dos veces | 409 `CAJA_DUPLICADA` |
| Edge: sin descarga activa | PATCH finalizar + POST registro | 409 `DESCARGA_NO_ACTIVA` |
| Edge: peso atípico | POST `pesoKg: 0.8` sin confirmación | 422 |
| Edge: peso atípico OK | POST `pesoKg: 0.8`, `confirmarAtipico: true` | 201 |
| Edge: conectividad | API retorna `ErrorResponse` en error; GET confirma persistencia | Error estructurado al cliente |

## 5. Ejecutar pruebas automatizadas

```bash
./gradlew test -Dspring.profiles.active=test
./gradlew jacocoTestReport
./gradlew jacocoTestCoverageVerification
```

Perfil `test` usa `src/test/resources/application-test.yaml` (sin data precargada).

## 6. Validación de contrato OpenAPI

Contrato canónico: `src/main/resources/openapi/recepcion-api.yaml`

Las pruebas funcionales MUST validar conformidad request/response con ese contrato.

## Troubleshooting

| Problema | Solución |
|----------|----------|
| 404 en registros | Verificar `DESCARGA_ID` o usar UUID demo precargado |
| Error schema/data init | Revisar `application-dev.yaml` y scripts en `resources/db/` |
| openApiGenerate falla | Verificar path `src/main/resources/openapi/recepcion-api.yaml` |
| Tests ven data demo | Confirmar perfil `test` sin `data.sql` (solo schema.sql) |
