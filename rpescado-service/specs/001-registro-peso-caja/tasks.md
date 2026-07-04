---
description: "Task list for US-01 Registro digital de peso por caja"
---

# Tasks: Registro digital de peso por caja

**Input**: Design documents from `/specs/001-registro-peso-caja/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md,
`src/main/resources/openapi/recepcion-api.yaml`, quickstart.md

**Tests**: Obligatorios (constitución II). Unit + integration + functional BDD + conformidad
OpenAPI. JaCoCo >80% por clase, ≥80% global (constitución V).

**Scaffold pre-creado** (plan R7): T005–T007 completadas; verificar al implementar.

**Organization**: US-01 (P1). Fases Setup → Foundational → US1 → Polish.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Paralelizable
- **[US1]**: User Story 1

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Clean Architecture, Gradle plugins, resources y estructura de prueba

- [x] T001 Create Clean Architecture package structure under `src/main/java/org/ups/rpescado/{domain,application,infrastructure,api}`
- [x] T002 Configure JaCoCo plugin with per-class >80% and global ≥80% verification in `build.gradle`
- [x] T003 [P] Configure org.openapi.generator plugin with inputSpec `src/main/resources/openapi/recepcion-api.yaml` in `build.gradle`
- [x] T004 [P] Add Cucumber JVM and JUnit Platform dependencies in `build.gradle`
- [x] T005 [P] Verify resources scaffold: `src/main/resources/{openapi/recepcion-api.yaml,db/schema.sql,db/data.sql,config/rpescado.yaml,application-dev.yaml}`
- [x] T006 Verify `src/main/resources/application.yaml` default profile `dev` and sql.init in `application-dev.yaml`
- [x] T007 [P] Verify `src/test/resources/application-test.yaml` uses H2 test profile (create-drop; sin data.sql)
- [x] T008 Register generated OpenAPI sources in `sourceSets` and bind `compileJava` to `openApiGenerate` in `build.gradle`
- [x] T009 [P] Create test package structure `src/test/java/org/ups/rpescado/{unit,integration,functional/features,functional/steps}`
- [x] T010 [P] Verify OpenAPI sync between `specs/001-registro-peso-caja/contracts/openapi.yaml` and `src/main/resources/openapi/recepcion-api.yaml`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Dominio, persistencia JPA alineada a `db/schema.sql`, error handling — BLOQUEA US1

**⚠️ CRITICAL**: Completar antes de Phase 3

- [x] T011 Create `TurnoOperativo` enum in `src/main/java/org/ups/rpescado/domain/model/TurnoOperativo.java`
- [x] T012 [P] Create `EstadoDescarga` enum in `src/main/java/org/ups/rpescado/domain/model/EstadoDescarga.java`
- [x] T013 [P] Create `ErrorCode` enum and `DomainException` in `src/main/java/org/ups/rpescado/domain/exception/`
- [x] T014 Create `DescargaRepository` port in `src/main/java/org/ups/rpescado/domain/port/DescargaRepository.java`
- [x] T015 [P] Create `RegistroPesoRepository` port in `src/main/java/org/ups/rpescado/domain/port/RegistroPesoRepository.java`
- [x] T016 Implement `TurnoResolver` in `src/main/java/org/ups/rpescado/domain/service/TurnoResolver.java` — recibe horarios vía parámetros/`TurnoConfig` POJO inyectado desde infra (sin I/O ni `@ConfigurationProperties` en domain)
- [x] T017 [P] Implement `PesoValidator` with range/atypical rules in `src/main/java/org/ups/rpescado/domain/service/PesoValidator.java`
- [x] T018 Create `PesoProperties` and `TurnoProperties` in `src/main/java/org/ups/rpescado/infrastructure/config/PesoProperties.java` and `TurnoProperties.java` bound to `config/rpescado.yaml`
- [x] T019 Create `TurnoConfigAdapter` wiring `TurnoProperties` → `TurnoResolver` in `src/main/java/org/ups/rpescado/infrastructure/config/ApplicationConfig.java`
- [x] T020 Create `DescargaCamionEntity` mapped to `descarga_camion` in `src/main/java/org/ups/rpescado/infrastructure/persistence/entity/DescargaCamionEntity.java`
- [x] T021 [P] Create `RegistroPesoCajaEntity` mapped to `registro_peso_caja` in `src/main/java/org/ups/rpescado/infrastructure/persistence/entity/RegistroPesoCajaEntity.java`
- [x] T022 Create `DescargaJpaRepository` in `src/main/java/org/ups/rpescado/infrastructure/persistence/repository/DescargaJpaRepository.java`
- [x] T023 [P] Create `RegistroPesoJpaRepository` in `src/main/java/org/ups/rpescado/infrastructure/persistence/repository/RegistroPesoJpaRepository.java`
- [x] T024 Implement `DescargaRepositoryAdapter` in `src/main/java/org/ups/rpescado/infrastructure/persistence/adapter/DescargaRepositoryAdapter.java`
- [x] T025 [P] Implement `RegistroPesoRepositoryAdapter` in `src/main/java/org/ups/rpescado/infrastructure/persistence/adapter/RegistroPesoRepositoryAdapter.java`
- [x] T026 Create `ApiExceptionHandler` in `src/main/java/org/ups/rpescado/api/adapter/ApiExceptionHandler.java`
- [x] T027 Run `./gradlew openApiGenerate` and verify delegates (incl. `finalizarDescarga`) in `build/generated/openapi/src/main/java/org/ups/rpescado/api/generated/`

**Checkpoint**: Ports, JPA adapters, OpenAPI stubs y exception handler listos

---

## Phase 3: User Story 1 - Registro digital de peso por caja (Priority: P1) 🎯 MVP

**Goal**: API REST — iniciar/finalizar descarga, registrar peso, listar registros (FR-001–FR-008).

**Independent Test**: POST descarga → POST registro caja 2 → GET registros; o descarga
precargada `11111111-1111-1111-1111-111111111111` (quickstart.md §0).

### Tests for User Story 1 (MANDATORY — BDD) ⚠️

> Escribir FIRST; MUST fallar antes de implementación

- [x] T028 [P] [US1] Unit test `TurnoResolverTest` in `src/test/java/org/ups/rpescado/unit/domain/service/TurnoResolverTest.java`
- [x] T029 [P] [US1] Unit test `PesoValidatorTest` in `src/test/java/org/ups/rpescado/unit/domain/service/PesoValidatorTest.java`
- [x] T030 [P] [US1] Unit test `RegistrarPesoCajaUseCaseTest` (DR-001–DR-007) in `src/test/java/org/ups/rpescado/unit/application/usecase/RegistrarPesoCajaUseCaseTest.java`
- [x] T031 [P] [US1] Unit test `IniciarDescargaUseCaseTest` in `src/test/java/org/ups/rpescado/unit/application/usecase/IniciarDescargaUseCaseTest.java`
- [x] T032 [P] [US1] Integration test `DescargaRepositoryAdapterIT` in `src/test/java/org/ups/rpescado/integration/persistence/DescargaRepositoryAdapterIT.java`
- [x] T033 [P] [US1] Integration test `RegistroPesoRepositoryAdapterIT` in `src/test/java/org/ups/rpescado/integration/persistence/RegistroPesoRepositoryAdapterIT.java`
- [x] T034 [P] [US1] Cucumber feature in `src/test/resources/org/ups/rpescado/functional/features/registro_peso_caja.feature` — escenarios: AC-1 registro OK; AC-3 listar; AC-4 peso inválido; edge caja duplicada; edge DESCARGA_NO_ACTIVA (PATCH finalizar); edge peso atípico 422; edge peso atípico 201 con `confirmarAtipico`; edge error HTTP estructurado (conectividad simulada)
- [x] T035 [US1] Step definitions with MockMvc in `src/test/java/org/ups/rpescado/functional/steps/RegistroPesoCajaStepDefinitions.java`
- [x] T036 [P] [US1] Cucumber suite in `src/test/java/org/ups/rpescado/functional/CucumberTestSuite.java`
- [x] T037 [P] [US1] OpenAPI contract conformance test validating responses against `src/main/resources/openapi/recepcion-api.yaml` in `src/test/java/org/ups/rpescado/functional/OpenApiContractConformanceTest.java`

### Implementation for User Story 1

- [x] T038 [P] [US1] Domain model `DescargaCamion` in `src/main/java/org/ups/rpescado/domain/model/DescargaCamion.java`
- [x] T039 [P] [US1] Domain model `RegistroPesoCaja` in `src/main/java/org/ups/rpescado/domain/model/RegistroPesoCaja.java`
- [x] T040 [US1] `IniciarDescargaUseCase` in `src/main/java/org/ups/rpescado/application/usecase/IniciarDescargaUseCase.java`
- [x] T041 [US1] `FinalizarDescargaUseCase` in `src/main/java/org/ups/rpescado/application/usecase/FinalizarDescargaUseCase.java`
- [x] T042 [US1] `RegistrarPesoCajaUseCase` in `src/main/java/org/ups/rpescado/application/usecase/RegistrarPesoCajaUseCase.java`
- [x] T043 [US1] `ListarRegistrosPesoUseCase` in `src/main/java/org/ups/rpescado/application/usecase/ListarRegistrosPesoUseCase.java`
- [x] T044 [P] [US1] `ObtenerDescargaUseCase` in `src/main/java/org/ups/rpescado/application/usecase/ObtenerDescargaUseCase.java`
- [x] T045 [US1] `DescargasApiDelegateImpl` (`iniciarDescarga`, `obtenerDescarga`, `finalizarDescarga`) in `src/main/java/org/ups/rpescado/api/adapter/DescargasApiDelegateImpl.java`
- [x] T046 [US1] `RegistrosPesoApiDelegateImpl` in `src/main/java/org/ups/rpescado/api/adapter/RegistrosPesoApiDelegateImpl.java`
- [x] T047 [US1] Register beans in `src/main/java/org/ups/rpescado/infrastructure/config/ApplicationConfig.java`
- [x] T048 [US1] Verify US1 tests green and JaCoCo thresholds for new production classes

**Checkpoint**: US1 completa — API funcional, BDD + OpenAPI conformance en verde

---

## Phase 4: Polish & Cross-Cutting Concerns

- [x] T049 [P] Update smoke test in `src/test/java/org/ups/rpescado/RpescadoServiceApplicationTests.java`
- [x] T050 Run `./gradlew test -Dspring.profiles.active=test jacocoTestReport jacocoTestCoverageVerification`
- [x] T051 [P] Validate quickstart.md §0 (datos precargados) and §3 (happy path)
- [x] T052 [P] Exclude OpenAPI generated code from JaCoCo in `build.gradle` with comment

---

## Dependencies & Execution Order

### Phase Dependencies

| Fase | Depende de | Bloquea |
|------|------------|---------|
| 1 Setup | — | Fase 2 |
| 2 Foundational | Fase 1 | Fase 3 |
| 3 US1 | Fase 2 | Fase 4 |
| 4 Polish | Fase 3 | — |

### Within US1

1. Tests T028–T037 (fallan primero)
2. Models T038–T039
3. Use cases T040–T044
4. Delegates T045–T046 (requieren T027 stubs)
5. Wiring T047 → T048

### Parallel Opportunities

| Fase | Tasks paralelas |
|------|-----------------|
| 1 | T003, T004, T009, T010 |
| 2 | T012–T013, T015, T017, T021, T023, T025 |
| 3 tests | T028–T034, T036, T037 |
| 3 impl | T038, T039, T044 |
| 4 | T049, T051, T052 |

---

## Parallel Example: User Story 1

```bash
T028 TurnoResolverTest | T029 PesoValidatorTest | T030 RegistrarPesoCajaUseCaseTest | T031 IniciarDescargaUseCaseTest
T038 DescargaCamion | T039 RegistroPesoCaja
```

---

## Implementation Strategy

### MVP Scope

**Phase 1 + 2 + 3** = entrega US-01 completa.

### Endpoint Mapping

Fuente: `src/main/resources/openapi/recepcion-api.yaml`

| Endpoint | Tasks |
|----------|-------|
| `POST /api/v1/descargas` | T040, T045 |
| `GET /api/v1/descargas/{descargaId}` | T044, T045 |
| `PATCH .../finalizar` | T041, T045 |
| `POST .../registros-peso` | T042, T046 |
| `GET .../registros-peso` | T043, T046 |

---

## Notes

- **FR-004 / AC-2**: fuera de alcance backend — spec *Out of Scope*; cliente UI futuro
- **TurnoResolver**: domain puro; config vía T018 + T019 (sin leer yaml en domain)
- Entidades JPA alineadas a `src/main/resources/db/schema.sql`
- Perfil `test`: schema.sql sin data.sql
- OpenAPI conformance: T037 (constitución II)
