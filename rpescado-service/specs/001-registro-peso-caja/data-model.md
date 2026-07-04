# Data Model: Registro digital de peso por caja

**Feature**: `001-registro-peso-caja`  
**Date**: 2026-06-27

## Entity Relationship

```text
┌─────────────────────┐       1     *  ┌──────────────────────┐
│   DescargaCamion    │────────────────│  RegistroPesoCaja    │
│                     │                │                      │
│ id (PK)             │                │ id (PK)              │
│ fechaInicio         │                │ descarga_id (FK)     │
│ turno               │                │ numeroCaja           │
│ estado              │                │ pesoKg               │
│ identificadorCamion │                │ fechaRegistro        │
│ operadorInicio      │                │ turno                │
└─────────────────────┘                │ operadorId           │
                                       └──────────────────────┘
         UNIQUE (descarga_id, numeroCaja)
```

## Entities

### DescargaCamion (Truck Unloading Session)

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | yes | Identificador interno |
| identificadorCamion | String(50) | yes | Patente o código del camión |
| fechaInicio | Instant | yes | Timestamp de inicio de descarga |
| turno | TurnoOperativo | yes | Turno fijado al iniciar |
| estado | EstadoDescarga | yes | ACTIVA \| FINALIZADA |
| operadorInicio | String(100) | yes | ID/nombre del operador que inició |

**State transitions**:

```text
[created] ──iniciar──▶ ACTIVA ──finalizar──▶ FINALIZADA
```

- Solo descargas `ACTIVA` aceptan nuevos registros de peso (FR-008).
- Descargas `FINALIZADA` son solo lectura.
- API: `PATCH /api/v1/descargas/{descargaId}/finalizar` (`finalizarDescarga`) ejecuta la
  transición ACTIVA → FINALIZADA.

### RegistroPesoCaja (Box Weight Record)

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | yes | Identificador interno |
| descargaId | UUID (FK) | yes | Referencia a descarga activa |
| numeroCaja | Integer | yes | Número secuencial de caja en la descarga (≥ 1) |
| pesoKg | BigDecimal(8,2) | yes | Peso en kilogramos |
| fechaRegistro | Instant | yes | Timestamp automático al confirmar |
| turno | TurnoOperativo | yes | Copiado de la descarga al registrar |
| operadorId | String(100) | yes | Operador que registró |

**Constraints**:

- `pesoKg > 0` (FR-005)
- `pesoKg` dentro de `[minKg, maxKg]` configurable (default 0.5–200)
- `(descargaId, numeroCaja)` UNIQUE (FR-006)
- `descarga.estado = ACTIVA` al insertar (FR-008)

### TurnoOperativo (Value Object / Enum)

| Value | Descripción |
|-------|-------------|
| MANANA | Turno mañana (06:00–13:59 default) |
| TARDE | Turno tarde (14:00–21:59 default) |
| NOCHE | Turno noche (22:00–05:59 default) |

Resuelto por `TurnoResolver` en dominio usando `Clock` + configuración.

### EstadoDescarga (Enum)

| Value | Descripción |
|-------|-------------|
| ACTIVA | Descarga en curso; acepta registros |
| FINALIZADA | Descarga cerrada; solo consulta |

## Domain Rules (Business Logic)

| Rule ID | Description | Source |
|---------|-------------|--------|
| DR-001 | Rechazar registro si descarga no existe | FR-008 |
| DR-002 | Rechazar registro si descarga no está ACTIVA | FR-008 |
| DR-003 | Rechazar peso ≤ 0 o fuera de rango configurado | FR-005 |
| DR-004 | Rechazar numeroCaja duplicado en misma descarga | FR-006 |
| DR-005 | Requerir `confirmarAtipico=true` si peso atípico | Edge case spec |
| DR-006 | Auto-asignar `fechaRegistro` = now() al confirmar | FR-002 |
| DR-007 | Auto-asignar `turno` desde descarga | FR-002 |

## Validation Error Codes

| Code | HTTP | Message (es) |
|------|------|--------------|
| DESCARGA_NO_ENCONTRADA | 404 | La descarga indicada no existe |
| DESCARGA_NO_ACTIVA | 409 | La descarga no está activa |
| PESO_INVALIDO | 400 | El peso debe ser mayor que cero |
| PESO_FUERA_DE_RANGO | 400 | El peso está fuera del rango permitido |
| PESO_ATIPICO_SIN_CONFIRMACION | 422 | Peso atípico; requiere confirmación explícita |
| CAJA_DUPLICADA | 409 | El número de caja ya fue registrado en esta descarga |

## Configuration Properties

Definidas en `src/main/resources/config/rpescado.yaml` (importadas por `application-dev.yaml`):

```yaml
rpescado:
  peso:
    min-kg: 0.5
    max-kg: 200
    atipico-min-kg: 1.0
    atipico-max-kg: 150.0
  turno:
    manana-inicio: "06:00"
    tarde-inicio: "14:00"
    noche-inicio: "22:00"
```

## Persistence Schema (SQL)

DDL canónico en `src/main/resources/db/schema.sql`:

| Tabla SQL | Entidad dominio | Notas |
|-----------|-----------------|-------|
| `descarga_camion` | `DescargaCamion` | PK UUID, estado ACTIVA/FINALIZADA |
| `registro_peso_caja` | `RegistroPesoCaja` | FK + UNIQUE `(descarga_id, numero_caja)` |

Datos precargados (perfil `dev`) en `src/main/resources/db/data.sql`:

- Descarga demo UUID `11111111-1111-1111-1111-111111111111` (ACTIVA, CAM-DEMO-001)
- Registro demo caja 1, 18.50 kg
