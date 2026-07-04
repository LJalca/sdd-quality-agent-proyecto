# Feature Specification: Registro digital de peso por caja

**Feature Branch**: `001-registro-peso-caja`

**Created**: 2026-06-27

**Status**: Draft

**Epic**: E-01 · **Story**: US-01 · **Estimación**: 5 pts

**Input**: User description: "US-01 · Registro digital de peso por caja · épica E-01 · 5 pts. Como operador de recepción de materia prima, quiero registrar digitalmente el peso de cada caja al descargar el camión, para eliminar la planilla de papel y evitar pérdida o deterioro de los datos."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Registro digital de peso por caja (Priority: P1)

Como operador de recepción de materia prima, durante la descarga de un camión necesito
registrar el peso de cada caja directamente en el sistema, de modo que cada registro quede
almacenado de forma permanente con la fecha, el turno y el número de caja, sin depender de
planillas de papel que se deterioran en el ambiente de planta.

**Why this priority**: Es la única user story de esta feature y constituye el MVP de la
épica E-01. Sin registro digital confiable no se elimina el papel ni se protegen los datos
de recepción.

**Independent Test**: Se puede verificar registrando el peso de una caja durante una
descarga activa y comprobando que el registro persiste con fecha, turno y número de caja,
sin usar planilla física.

**Acceptance Scenarios**:

1. **Given** un camión en proceso de descarga con sesión de recepción activa,
   **When** el operador ingresa el peso de una caja en el sistema,
   **Then** el registro queda guardado con fecha, turno y número de caja sin depender de
   papel.

2. **Given** un entorno de planta pesquera húmedo y frío,
   **When** el operador utiliza la pantalla de recepción para registrar el peso de una caja,
   **Then** puede completar el registro con una interfaz legible y usable (texto grande,
   contraste adecuado, campos accesibles con guantes o en condiciones de humedad).

   > **Alcance US-01 (backend)**: AC-2 se cumple en un **cliente UI futuro** (tablet/terminal).
   > Este servicio expone API REST; ver sección *Out of Scope*.

3. **Given** un camión en descarga con al menos una caja ya registrada,
   **When** el operador consulta los registros de la descarga en curso,
   **Then** visualiza la lista de cajas registradas con peso, número de caja, fecha y turno.

4. **Given** un operador que intenta registrar una caja,
   **When** ingresa un peso inválido (vacío, cero o fuera de rango permitido),
   **Then** el sistema muestra un mensaje claro de error y no guarda el registro hasta que
   los datos sean válidos.

### Edge Cases

- ¿Qué ocurre si se intenta registrar el mismo número de caja dos veces en la misma
  descarga? El sistema MUST alertar al operador y evitar duplicados en la misma sesión.
- ¿Qué ocurre si se pierde conectividad momentánea durante el registro? El operador MUST
  recibir retroalimentación clara (error HTTP o timeout visible en cliente); los registros
  confirmados MUST permanecer disponibles al restablecer la conexión. *Backend*: respuestas
  de error estructuradas (`ErrorResponse`); reintento es responsabilidad del cliente UI.
- ¿Qué ocurre si la descarga del camión no fue iniciada previamente? El sistema MUST
  impedir registros huérfanos y responder con código `DESCARGA_NO_ACTIVA` (HTTP 409) guiando
  al operador a iniciar la sesión de descarga.
- ¿Qué ocurre con pesos extremadamente altos o bajos fuera del rango operativo esperado?
  El sistema MUST solicitar confirmación explícita antes de aceptar valores atípicos.

## API Contracts *(mandatory for REST endpoints)*

- **Contract location**: `src/main/resources/openapi/recepcion-api.yaml` (canónico);
  espejo de diseño en `specs/001-registro-peso-caja/contracts/openapi.yaml`
- **Endpoints covered**: Iniciar/finalizar descarga, registrar y consultar peso por caja
- **openapi-generator**: Input desde `resources/openapi/` (ver plan.md)

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema MUST permitir al operador de recepción registrar el peso de una
  caja asociado a una descarga de camión activa.
- **FR-002**: Cada registro MUST persistir automáticamente la **fecha** de registro, el
  **turno** operativo y el **número de caja**, sin intervención manual en esos campos cuando
  el flujo lo permita.
- **FR-003**: El sistema MUST impedir la pérdida de registros confirmados; los datos
  guardados MUST permanecer accesibles después del registro.
- **FR-004** *(deferido — cliente UI)*: La pantalla de recepción MUST ser usable en
  condiciones de planta pesquera. **Fuera de alcance de `rpescado-service`** en US-01;
  responsabilidad del cliente UI (tablet/terminal). El backend expone API REST optimizada
  para consumo por dicho cliente.
- **FR-005**: El sistema MUST validar el peso ingresado (obligatorio, mayor que cero,
  dentro de rango operativo configurable) antes de confirmar el registro.
- **FR-006**: El sistema MUST detectar y rechazar números de caja duplicados dentro de la
  misma sesión de descarga, informando al operador.
- **FR-007**: El operador MUST poder consultar los registros de cajas de la descarga en
  curso antes de finalizar la sesión.
- **FR-008**: El sistema MUST requerir una sesión de descarga activa antes de aceptar
  registros de peso.

## Out of Scope (US-01 backend)

- **UI de recepción en planta** (FR-004, AC-2): legibilidad, contraste, campos táctiles —
  feature futura del cliente frontend/tablet.
- **SC-003** (evaluación con operadores en planta simulada): actividad de validación UX
  post-integración UI + backend.
- **SC-005** (eliminación planillas de papel): outcome de negocio medible tras despliegue
  completo (UI + backend en producción).

### Key Entities Sesión operativa que agrupa el proceso de descarga de un camión;
  atributos: identificador, fecha/hora de inicio, turno, estado (activa/finalizada).
- **Registro de peso por caja**: Captura digital del peso de una caja; atributos: peso
  (kilogramos), número de caja, fecha y hora de registro, turno, referencia a la descarga
  activa, operador que registró.
- **Turno operativo**: Período de trabajo (ej. mañana, tarde, noche) asignado automáticamente
  según horario o seleccionado al iniciar la descarga.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El 100% de los registros de peso confirmados incluyen fecha, turno y número
  de caja sin intervención en planilla física.
- **SC-002**: Un operador capacitado puede registrar el peso de una caja en menos de 30
  segundos desde que tiene el dato disponible.
- **SC-003**: Al menos el 90% de los operadores evaluados completan un registro de prueba
  en condiciones simuladas de planta (húmedo/frío) sin asistencia adicional.
- **SC-004**: Cero registros huérfanos (sin descarga activa asociada) en operación normal
  tras el despliegue.
- **SC-005**: Reducción del 100% del uso de planillas de papel para registro de peso por
  caja en recepción de materia prima.

## Assumptions

- El peso se expresa en **kilogramos**, unidad estándar en recepción de materia prima
  pesquera.
- Existe un flujo previo o simultáneo para **iniciar la sesión de descarga** del camión;
  esta feature asume que la descarga puede marcarse como activa (US posterior o existente).
- Los turnos operativos están predefinidos en el sistema o se derivan del horario de
  registro.
- El operador está identificado en el sistema al momento del registro (autenticación
  gestionada por capacidades transversales del proyecto).
- La pantalla de recepción se usa en terminal fijo o tablet en zona de descarga; no se
  requiere app móvil personal en esta iteración.
- El rango operativo de peso válido por caja será configurable por administración de planta
  (valores por defecto razonables en implementación).
