# Implementation Plan: Registro digital de peso por caja

**Branch**: `001-registro-peso-caja` | **Date**: 2026-06-27 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-registro-peso-caja/spec.md`

**Note**: Generado por `/speckit-plan`. Última actualización: estructura `resources` con
esquemas y datos precargados (research R7).

## Summary

Implementar la US-01 de la épica E-01: API REST para registrar digitalmente el peso de cada
caja durante la descarga de un camión, persistiendo fecha, turno y número de caja sin
planilla de papel. Enfoque **API First** con OpenAPI + openapi-generator, **Arquitectura
Limpia** en capas, esquemas SQL y datos precargados en **`src/main/resources`**, y pruebas
**BDD** con verificación JaCoCo ≥ 80%.

Alcance backend: CRUD mínimo de sesión de descarga + registro/consulta de peso por caja.
La usabilidad en planta (FR-004) queda en cliente UI futuro.

## Technical Context

**Language/Version**: Java 25 (Gradle toolchain)

**Primary Dependencies**: Spring Boot 4.1.0, Spring Web MVC, Spring Data JPA, Lombok,
openapi-generator Gradle plugin 7.x, Cucumber JVM 7.x

**Storage**: H2 (dev/test); schema DDL en `resources/db/schema.sql`; seed data en
`resources/db/data.sql` (perfil `dev`); JPA entities alineadas al schema SQL

**Testing**: JUnit 5, Spring Boot Test, MockMvc, Cucumber (BDD `.feature` en español),
JaCoCo con `jacocoTestCoverageVerification`; perfil `test` sin data precargada

**Target Platform**: Linux/Windows server, JAR Spring Boot desplegable

**Project Type**: Web service (REST API monolito modular por capas)

**Performance Goals**: Registro de peso < 500 ms p95 (soporta SC-002: < 30 s operador total)

**Constraints**: Sin frontend en este repo; operador autenticado vía `operadorId` en request

**Scale/Scope**: 1 descarga activa por operador, ~200 cajas/descarga

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Verificar cumplimiento con `.specify/memory/constitution.md` (v1.0.0):

- [x] **I. Arquitectura Limpia**: capas `domain/application/infrastructure/api`; JPA solo en
      infrastructure; delegates generados en api.
- [x] **II. Pruebas BDD**: escenarios spec → `.feature` funcional; unit + integration +
      functional planificados.
- [x] **III. SOLID / YAGNI / DRY**: ports para repos; reglas en casos de uso.
- [x] **IV. API First**: contrato canónico en `src/main/resources/openapi/recepcion-api.yaml`;
      openapi-generator con delegate pattern.
- [x] **V. JaCoCo**: plugin Gradle + verificación >80% por clase, ≥80% global.

*Post Phase 1 (actualizado)*: data-model, resources (openapi + db + config) y estructura de
paquetes confirman alineación. ✅

## Project Structure

### Documentation (this feature)

```text
specs/001-registro-peso-caja/
├── plan.md              # This file
├── research.md          # Phase 0 — decisiones (R1–R7)
├── data-model.md        # Phase 1 — entidades y reglas
├── quickstart.md        # Phase 1 — validación E2E
├── contracts/
│   └── openapi.yaml     # Artefacto de diseño (sync con resources/openapi)
├── checklists/
│   └── requirements.md
└── tasks.md             # Tareas de implementación
```

### Source Code (repository root)

```text
src/main/java/org/ups/rpescado/
├── domain/
│   ├── model/              # DescargaCamion, RegistroPesoCaja, TurnoOperativo, EstadoDescarga
│   ├── port/               # DescargaRepository, RegistroPesoRepository
│   ├── service/            # TurnoResolver, PesoValidator
│   └── exception/          # DomainException, ErrorCode
├── application/
│   └── usecase/            # IniciarDescarga, RegistrarPesoCaja, ListarRegistrosPeso, ...
├── infrastructure/
│   ├── persistence/
│   │   ├── entity/         # JPA entities (alineadas a db/schema.sql)
│   │   ├── repository/     # Spring Data JPA
│   │   └── adapter/        # Repository port implementations
│   └── config/             # Properties binding, ApplicationConfig
└── api/
    └── adapter/            # OpenAPI delegate implementations → use cases

src/main/resources/                    # ← esquemas y datos precargados
├── application.yaml                   # Perfil default: dev
├── application-dev.yaml               # sql.init + import config/rpescado.yaml
├── openapi/
│   └── recepcion-api.yaml             # Contrato OpenAPI CANÓNICO (openapi-generator input)
├── db/
│   ├── schema.sql                     # DDL: descarga_camion, registro_peso_caja
│   └── data.sql                       # Datos demo: descarga ACTIVA + 1 registro
└── config/
    └── rpescado.yaml                  # Defaults peso/turno

src/test/resources/
└── application-test.yaml              # sql.init.mode=never, ddl-auto=create-drop

build/generated/openapi/               # Código generado — NO editar

src/test/java/org/ups/rpescado/
├── unit/
├── integration/
└── functional/
    ├── features/
    └── steps/
```

**Structure Decision**: Monolito Spring Boot con Clean Architecture. Los **esquemas**
(OpenAPI + SQL) y **datos precargados** viven en `src/main/resources/` y se empaquetan en
el JAR. El contrato en `specs/.../contracts/` es espejo de diseño; la fuente de build es
`resources/openapi/recepcion-api.yaml` (ver research R7).

### Resources — responsabilidades

| Recurso | Rol |
|---------|-----|
| `openapi/recepcion-api.yaml` | Fuente de verdad para openapi-generator y documentación runtime |
| `db/schema.sql` | Schema relacional explícito; JPA `ddl-auto=validate` en dev |
| `db/data.sql` | Descarga demo `11111111-...` ACTIVA + registro caja 1 para quickstart |
| `config/rpescado.yaml` | Parámetros operativos (rangos peso, ventanas turno) |

### Perfiles Spring

| Perfil | Schema | Data precargada | Uso |
|--------|--------|-----------------|-----|
| `dev` (default) | `schema.sql` + JPA validate | `data.sql` | Desarrollo local, demos |
| `test` | `schema.sql` (sin data) | ninguna | Pruebas BDD aisladas; ver `application-test.yaml` |

## Phase 0 Output

Ver [research.md](./research.md) — 7 decisiones (R1–R7), sin NEEDS CLARIFICATION pendientes.

## Phase 1 Output

| Artifact | Path | Status |
|----------|------|--------|
| Data model | [data-model.md](./data-model.md) | ✅ actualizado |
| OpenAPI (diseño) | [contracts/openapi.yaml](./contracts/openapi.yaml) | ✅ |
| OpenAPI (canónico) | `src/main/resources/openapi/recepcion-api.yaml` | ✅ |
| SQL schema | `src/main/resources/db/schema.sql` | ✅ |
| Seed data | `src/main/resources/db/data.sql` | ✅ |
| Config defaults | `src/main/resources/config/rpescado.yaml` | ✅ |
| Quickstart | [quickstart.md](./quickstart.md) | ✅ actualizado |

### Endpoints (contrato)

| Method | Path | operationId | FR |
|--------|------|-------------|-----|
| POST | `/api/v1/descargas` | iniciarDescarga | FR-008 |
| GET | `/api/v1/descargas/{descargaId}` | obtenerDescarga | consulta |
| PATCH | `/api/v1/descargas/{descargaId}/finalizar` | finalizarDescarga | cierre sesión / tests edge |
| POST | `/api/v1/descargas/{descargaId}/registros-peso` | registrarPesoCaja | FR-001–006 |
| GET | `/api/v1/descargas/{descargaId}/registros-peso` | listarRegistrosPeso | FR-007 |

### openapi-generator (Gradle)

```groovy
openApiGenerate {
    generatorName = "spring"
    inputSpec = "$rootDir/src/main/resources/openapi/recepcion-api.yaml"
    outputDir = "$buildDir/generated/openapi"
    apiPackage = "org.ups.rpescado.api.generated"
    modelPackage = "org.ups.rpescado.api.generated.model"
    configOptions = [
        useSpringBoot3: "true",
        delegatePattern: "true",
        interfaceOnly: "false"
    ]
}
```

## Complexity Tracking

> Sin violaciones de constitución.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |

## Next Steps

1. `/speckit-implement` — ejecutar tasks.md (T001 en adelante).
2. Mantener sync `specs/.../contracts/openapi.yaml` ↔ `resources/openapi/recepcion-api.yaml` (T010).
3. Cliente UI futuro para FR-004 / AC-2.
