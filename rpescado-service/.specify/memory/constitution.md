<!--
Sync Impact Report
==================
Version change: (template) → 1.0.0
Modified principles: N/A (initial ratification)
Added sections:
  - Core Principles (5 principles)
  - Restricciones Técnicas
  - Flujo de Desarrollo y Quality Gates
  - Governance
Removed sections: N/A
Templates requiring updates:
  - .specify/templates/plan-template.md ✅ updated
  - .specify/templates/spec-template.md ✅ updated
  - .specify/templates/tasks-template.md ✅ updated
  - .cursor/rules/specify-rules.mdc ✅ updated
Follow-up TODOs: none
-->

# rpescado-service Constitution

## Core Principles

### I. Arquitectura Limpia (Clean Architecture)

Todo el código MUST organizarse según la Arquitectura Limpia de Robert C. Martin (Uncle Bob),
con dependencias apuntando siempre hacia el dominio (regla de dependencia hacia adentro).

**Capas obligatorias**:

- **Dominio** (`domain/`): entidades, objetos de valor, reglas de negocio y casos de uso
  (ports). NO MUST depender de frameworks, bases de datos ni detalles de infraestructura.
- **Aplicación** (`application/`): orquestación de casos de uso, interfaces (ports) y DTOs
  de aplicación. Depende únicamente del dominio.
- **Infraestructura** (`infrastructure/`): adaptadores concretos (persistencia JPA, clientes
  HTTP, mensajería). Implementa los ports definidos en aplicación/dominio.
- **Presentación/API** (`api/` o `presentation/`): controladores, mappers y adaptadores de
  entrada/salida. Depende de aplicación, nunca al revés.

**Reglas no negociables**:

- La lógica de negocio MUST residir en dominio/aplicación, no en controladores ni en
  repositorios JPA.
- Los frameworks (Spring Boot, JPA, etc.) MUST confinarse a capas externas como detalles de
  implementación.
- Cada feature MUST poder probarse de forma aislada mediante mocks de los ports.

**Rationale**: La separación de responsabilidades reduce acoplamiento, facilita el cambio de
tecnologías externas y mantiene el dominio como fuente de verdad del negocio.

### II. Pruebas BDD (NON-NEGOTIABLE)

Toda funcionalidad MUST contar con pruebas unitarias, de integración y funcionales escritas
con el enfoque BDD (Behavior-Driven Development), usando escenarios Given-When-Then.

**Tipos de prueba obligatorios**:

| Tipo | Ubicación | Alcance |
|------|-----------|---------|
| Unitarias | `src/test/java/.../unit/` | Casos de uso, dominio, lógica aislada con mocks |
| Integración | `src/test/java/.../integration/` | Adaptadores, repositorios, contexto Spring parcial |
| Funcionales | `src/test/java/.../functional/` | Flujos end-to-end vía API (Given-When-Then) |

**Reglas BDD**:

- Los escenarios MUST expresarse en formato **Given / When / Then** (Cucumber `.feature` o
  anotaciones equivalentes con JUnit 5).
- Cada user story del spec MUST mapear al menos a un escenario funcional BDD.
- Las pruebas MUST escribirse antes o en paralelo con la implementación; un PR sin pruebas
  correspondientes MUST rechazarse.
- Las pruebas funcionales MUST validar contratos OpenAPI (request/response conforme al
  contrato).

**Rationale**: BDD alinea implementación y expectativas de negocio; la pirámide unit →
integración → funcional garantiza confianza en cada capa de la arquitectura limpia.

### III. Buenas Prácticas: SOLID, YAGNI, DRY

Todo código MUST adherirse a SOLID, YAGNI y DRY como criterios de diseño y revisión.

**SOLID**:

- **S** — Una clase MUST tener una única razón para cambiar.
- **O** — Las entidades MUST estar abiertas a extensión y cerradas a modificación
  (preferir composición e interfaces).
- **L** — Los subtipos MUST ser sustituibles por sus tipos base sin alterar el
  comportamiento esperado.
- **I** — Las interfaces MUST ser específicas; evitar interfaces monolíticas.
- **D** — Los módulos de alto nivel MUST depender de abstracciones, no de implementaciones
  concretas.

**YAGNI**: No implementar funcionalidad especulativa. Solo código que responda a un
requisito explícito del spec o plan.

**DRY**: No duplicar lógica de negocio. Extraer abstracciones compartidas cuando la
duplicación aparezca en dos o más lugares.

**Rationale**: Estos principios reducen deuda técnica, mejoran mantenibilidad y evitan
sobre-ingeniería incompatible con entregas incrementales.

### IV. API First con OpenAPI

Toda API REST MUST diseñarse bajo el enfoque **API First**: el contrato OpenAPI es la fuente
de verdad y precede a la implementación.

**Reglas no negociables**:

- Cada endpoint MUST tener un contrato OpenAPI 3.x versionado en
  `specs/[###-feature]/contracts/` (por feature) o `src/main/resources/openapi/` (contrato
  global del servicio).
- El código de interfaces/controladores/DTOs de API MUST generarse con
  **openapi-generator** (plugin Gradle o CLI); la implementación manual de contratos
  generables MUST evitarse.
- Cambios en la API MUST iniciar con una actualización del contrato OpenAPI, revisión del
  diff del contrato y regeneración de stubs antes de implementar lógica.
- Los contratos MUST incluir schemas, códigos de respuesta, ejemplos y validaciones
  documentadas.

**Flujo API First**:

1. Definir/actualizar contrato OpenAPI.
2. Ejecutar openapi-generator para producir interfaces y modelos.
3. Implementar casos de uso en capas internas (dominio/aplicación).
4. Conectar adaptadores de presentación a los casos de uso.
5. Validar conformidad con pruebas de contrato y funcionales BDD.

**Rationale**: API First garantiza contratos estables, documentación viva y generación
consistente, reduciendo divergencia entre documentación e implementación.

### V. Cobertura de Código con JaCoCo

La cobertura de pruebas MUST medirse con **JaCoCo** y cumplir umbrales mínimos en cada
build/PR.

**Umbrales obligatorios**:

| Métrica | Umbral | Verificación |
|---------|--------|--------------|
| Cobertura por clase | **> 80%** | Ninguna clase de producción por debajo del 80% |
| Cobertura global | **≥ 80%** | Promedio del proyecto completo |

**Reglas**:

- JaCoCo MUST configurarse en Gradle (`jacoco` plugin) con reportes HTML y XML en
  `build/reports/jacoco/`.
- El build MUST fallar si algún umbral no se cumple (`jacocoTestCoverageVerification`).
- Las clases de configuración Spring puras, main application y código generado por
  openapi-generator MAY excluirse explícitamente con justificación documentada en
  `build.gradle`.
- Los reportes JaCoCo MUST revisarse en cada PR; la cobertura MUST NOT disminuir sin
  aprobación explícita.

**Rationale**: Umbrales medibles garantizan que BDD y pruebas automatizadas cubren el código
de producción de forma verificable en CI.

## Restricciones Técnicas

Stack y herramientas obligatorias para este servicio:

- **Lenguaje**: Java 25 (toolchain Gradle)
- **Framework**: Spring Boot 4.x (Web MVC, Data JPA)
- **Build**: Gradle con plugins `java`, `jacoco`, openapi-generator
- **Pruebas**: JUnit 5, Spring Boot Test, Cucumber (BDD)
- **Contratos**: OpenAPI 3.x + openapi-generator
- **Cobertura**: JaCoCo con verificación de umbrales en build
- **Arquitectura de paquetes**: `org.ups.rpescado.{domain,application,infrastructure,api}`

## Flujo de Desarrollo y Quality Gates

Todo feature MUST pasar los siguientes gates antes de merge:

1. **Constitution Check** (en plan.md): verificar alineación con las 5 principles.
2. **Contrato OpenAPI** definido y stubs generados antes de implementación.
3. **Pruebas BDD** (unit + integration + functional) en verde.
4. **JaCoCo**: cobertura por clase > 80% y global ≥ 80%.
5. **Revisión de código** verificando SOLID, YAGNI, DRY y capas de arquitectura limpia.
6. **Sin violaciones** de dependencias entre capas (dominio NO importa infraestructura).

## Governance

Esta constitución es la autoridad máxima sobre prácticas de desarrollo en rpescado-service.
Ante conflicto entre esta constitución y otra guía, prevalece la constitución.

**Procedimiento de enmienda**:

1. Proponer cambio documentando rationale e impacto en templates y CI.
2. Incrementar versión según semver (MAJOR/MINOR/PATCH).
3. Propagar cambios a `.specify/templates/*` y `.cursor/rules/specify-rules.mdc`.
4. Registrar fecha de enmienda en el encabezado de versión.

**Política de versionado**:

- **MAJOR**: eliminación o redefinición incompatible de un principio.
- **MINOR**: nuevo principio o expansión material de uno existente.
- **PATCH**: clarificaciones, correcciones de redacción, refinamientos no semánticos.

**Cumplimiento**: Todo PR y revisión MUST verificar adherencia a esta constitución. Las
violaciones MUST documentarse en la tabla Complexity Tracking del plan con justificación
explícita. Para guía operativa durante el desarrollo, consultar el plan de la feature
activa en `specs/` y las reglas del agente en `.cursor/rules/specify-rules.mdc`.

**Version**: 1.0.0 | **Ratified**: 2026-06-27 | **Last Amended**: 2026-06-27
