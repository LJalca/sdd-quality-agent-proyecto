# Research: Registro digital de peso por caja

**Feature**: US-01 · E-01 · `001-registro-peso-caja`  
**Date**: 2026-06-27

## R1 — Generador OpenAPI para Spring Boot

**Decision**: Usar `org.openapi.generator` Gradle plugin (v7.x) con generador `spring` y
patrón **delegate** (`useSpringBoot3`, `interfaceOnly=false`, `delegatePattern=true`).

**Rationale**:

- Alineado con constitución IV (API First): el contrato en `contracts/openapi.yaml` es la
  fuente de verdad.
- El patrón delegate separa stubs generados (capa `api`) de implementación en adaptadores
  que invocan casos de uso (capa `application`).
- Compatible con Spring Boot 4.x y Java 25.

**Alternatives considered**:

| Alternativa | Descartada porque |
|-------------|-------------------|
| springdoc-openapi (code-first) | Invierte API First; genera contrato desde código |
| Escritura manual de controllers/DTOs | Viola constitución; divergencia contrato/código |
| Generador `spring-boot` sin delegate | Acopla lógica a clases generadas difíciles de extender |

**Output path**: `build/generated/openapi/src/main/java`  
**API package**: `org.ups.rpescado.api.generated`  
**Implementación delegate**: `org.ups.rpescado.api.adapter`

---

## R2 — Resolución automática de turno operativo

**Decision**: Derivar turno desde `Clock` del sistema con ventanas configurables en
`application.yaml`:

| Turno | Horario por defecto |
|-------|---------------------|
| MANANA | 06:00 – 13:59 |
| TARDE | 14:00 – 21:59 |
| NOCHE | 22:00 – 05:59 |

El turno se fija al **iniciar la descarga** y se propaga a todos los registros de esa sesión.

**Rationale**:

- Cumple FR-002 sin intervención manual del operador.
- El turno queda consistente para toda la descarga aunque cruce medianoche (edge case raro).

**Alternatives considered**:

- Selección manual en pantalla: más pasos en planta; reservado para override futuro (YAGNI).
- Turno por registro individual: inconsistente si la descarga dura varias horas.

---

## R3 — Rango operativo de peso por caja

**Decision**: Valores por defecto configurables:

- **Mínimo**: 0.5 kg (500 g)
- **Máximo**: 200 kg
- **Confirmación explícita**: peso < 1 kg o > 150 kg requiere flag `confirmarAtipico: true`
  en el request (edge case del spec).

**Rationale**:

- Cubre FR-005 y el edge case de valores atípicos.
- Rangos ajustables vía `rpescado.peso.min-kg`, `rpescado.peso.max-kg` sin redeploy de lógica.

**Alternatives considered**:

- Hardcode en dominio: viola configurabilidad del spec.
- Sin confirmación atípica: no cumple edge case de pesos extremos.

---

## R4 — Estrategia BDD con Cucumber + Spring Boot Test

**Decision**:

| Capa | Herramienta | Ubicación |
|------|-------------|-----------|
| Unitarias | JUnit 5 + mocks | `src/test/java/.../unit/` |
| Integración | `@DataJpaTest` / `@SpringBootTest` + Cucumber | `.../integration/` |
| Funcionales | `@SpringBootTest` + `MockMvc` + Cucumber `.feature` | `.../functional/` |

Escenarios `.feature` en español, mapeados 1:1 a acceptance scenarios del spec.

**Rationale**: Cumple constitución II; Cucumber expresa Given-When-Then; MockMvc valida
contrato OpenAPI en funcional.

**Alternatives considered**:

- Solo JUnit sin Cucumber: pierde legibilidad BDD para stakeholders.
- RestAssured: válido pero MockMvc suficiente para monolito Spring MVC.

---

## R5 — Persistencia y sesión de descarga

**Decision**: JPA + H2 (dev/test). Entidades `DescargaCamion` y `RegistroPesoCaja` con FK
`descarga_id`. Índice único compuesto `(descarga_id, numero_caja)` para FR-006.

**Iniciar descarga**: incluido en alcance mínimo de US-01 (POST `/descargas`) porque FR-008
exige sesión activa; sin esto la feature no es implementable ni testeable.

**Rationale**: YAGNI — no anticipar PostgreSQL hasta despliegue productivo; JPA adapter en
infraestructura respeta arquitectura limpia.

**Alternatives considered**:

- Asumir descarga preexistente sin API: bloquea independent test del spec.
- Event sourcing: sobre-ingeniería para US-01.

---

## R6 — Alcance de interfaz de usuario (FR-004)

**Decision**: **Fuera de alcance** de `rpescado-service` (backend REST). Este servicio
expone API optimizada para clientes de planta (respuestas rápidas, payloads simples).
FR-004 será responsabilidad del cliente UI (tablet/terminal) en feature futura.

**Rationale**: El proyecto actual es un microservicio Spring Boot sin frontend. Documentar
en plan evita scope creep; la API soporta el flujo que la UI consumirá.

**Alternatives considered**:

- Thymeleaf embebido: fuera del stack actual; YAGNI.

---

## R7 — Esquemas y datos precargados en `src/main/resources`

**Decision**: Centralizar artefactos estáticos del servicio bajo `src/main/resources/`:

| Ruta | Propósito |
|------|-----------|
| `openapi/recepcion-api.yaml` | Contrato OpenAPI canónico para build/runtime (input de openapi-generator) |
| `db/schema.sql` | DDL de tablas `descarga_camion` y `registro_peso_caja` |
| `db/data.sql` | Datos precargados de demo (descarga ACTIVA + 1 registro) |
| `config/rpescado.yaml` | Defaults de peso y turno (importado por `application.yaml`) |

**Sincronización contrato**: `specs/001-registro-peso-caja/contracts/openapi.yaml` permanece como
artefacto de diseño de la feature; MUST mantenerse alineado con
`src/main/resources/openapi/recepcion-api.yaml` (copia canónica para Gradle).

**Carga de datos**:

- Perfil **`dev`**: aplica `schema.sql` + `data.sql` vía `spring.sql.init`.
- Perfil **`test`**: schema sin data precargada (`spring.sql.init.mode=never` o schema only)
  para aislar pruebas BDD.

**Rationale**:

- Esquemas versionados junto al JAR facilitan despliegue reproducible.
- Datos precargados aceleran desarrollo local y validación quickstart sin POST manual previo.
- Separar `config/rpescado.yaml` mantiene `application.yaml` limpio.

**Alternatives considered**:

- Solo JPA `ddl-auto=create-drop`: sin control explícito del schema; dificulta auditoría DDL.
- Datos precargados en todos los perfiles: contamina pruebas automatizadas.
