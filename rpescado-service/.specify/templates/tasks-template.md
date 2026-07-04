---

description: "Task list template for feature implementation"
---

# Tasks: [FEATURE NAME]

**Input**: Design documents from `/specs/[###-feature-name]/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Per constitution Principle II (BDD), tests are MANDATORY. Every user story MUST
include unit, integration, and functional BDD tasks (Given-When-Then). JaCoCo coverage gates
(>80% per class, ≥80% global) MUST pass before merge (Principle V).

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- **Single project**: `src/`, `tests/` at repository root
- **Web app**: `backend/src/`, `frontend/src/`
- **Mobile**: `api/src/`, `ios/src/` or `android/src/`
- Paths shown below assume single project - adjust based on plan.md structure

<!--
  ============================================================================
  IMPORTANT: The tasks below are SAMPLE TASKS for illustration purposes only.

  The /speckit-tasks command MUST replace these with actual tasks based on:
  - User stories from spec.md (with their priorities P1, P2, P3...)
  - Feature requirements from plan.md
  - Entities from data-model.md
  - Endpoints from contracts/

  Tasks MUST be organized by user story so each story can be:
  - Implemented independently
  - Tested independently
  - Delivered as an MVP increment

  DO NOT keep these sample tasks in the generated tasks.md file.
  ============================================================================
-->

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization and basic structure

- [ ] T001 Create Clean Architecture package structure (domain/application/infrastructure/api)
- [ ] T002 Initialize [language] project with [framework] dependencies
- [ ] T003 [P] Configure JaCoCo plugin with coverage verification (>80% per class, ≥80% global)
- [ ] T004 [P] Configure openapi-generator Gradle plugin and generation task
- [ ] T005 [P] Configure Cucumber/JUnit 5 for BDD (unit/integration/functional test dirs)
- [ ] T006 [P] Configure linting and formatting tools

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure that MUST be complete before ANY user story can be implemented

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

Examples of foundational tasks (adjust based on your project):

- [ ] T007 Define OpenAPI contract in specs/[###-feature]/contracts/openapi.yaml (API First)
- [ ] T008 Run openapi-generator to produce API interfaces and DTO stubs
- [ ] T009 Setup database schema and migrations framework
- [ ] T010 [P] Implement authentication/authorization framework
- [ ] T011 [P] Setup API adapters connecting generated controllers to use cases
- [ ] T012 Create base domain entities that all stories depend on
- [ ] T013 Configure error handling and logging infrastructure
- [ ] T014 Setup environment configuration management

**Checkpoint**: Foundation ready - user story implementation can now begin in parallel

---

## Phase 3: User Story 1 - [Title] (Priority: P1) 🎯 MVP

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 1 (MANDATORY — BDD) ⚠️

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T015 [P] [US1] Unit BDD scenarios for [use case] in src/test/java/.../unit/
- [ ] T016 [P] [US1] Integration BDD scenarios in src/test/java/.../integration/
- [ ] T017 [P] [US1] Functional BDD feature (Given-When-Then) in src/test/java/.../functional/
- [ ] T018 [P] [US1] OpenAPI contract conformance test for [endpoint]

### Implementation for User Story 1

- [ ] T019 [P] [US1] Create [Entity1] in domain/ (depends on T012)
- [ ] T020 [P] [US1] Create [Entity2] in domain/
- [ ] T021 [US1] Implement [UseCase] in application/ (depends on T019, T020)
- [ ] T022 [US1] Implement [Adapter] in infrastructure/ and wire to API stub
- [ ] T023 [US1] Verify JaCoCo coverage >80% per class and ≥80% global for US1 scope

**Checkpoint**: At this point, User Story 1 should be fully functional and testable independently

---

## Phase 4: User Story 2 - [Title] (Priority: P2)

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 2 (MANDATORY — BDD) ⚠️

- [ ] T024 [P] [US2] Unit BDD scenarios in src/test/java/.../unit/
- [ ] T025 [P] [US2] Integration BDD scenarios in src/test/java/.../integration/
- [ ] T026 [P] [US2] Functional BDD feature in src/test/java/.../functional/

### Implementation for User Story 2

- [ ] T027 [P] [US2] Create [Entity] in domain/
- [ ] T028 [US2] Implement [UseCase] in application/
- [ ] T029 [US2] Implement adapters and API wiring
- [ ] T030 [US2] Verify JaCoCo coverage thresholds for US2 scope

**Checkpoint**: At this point, User Stories 1 AND 2 should both work independently

---

## Phase 5: User Story 3 - [Title] (Priority: P3)

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 3 (MANDATORY — BDD) ⚠️

- [ ] T031 [P] [US3] Unit BDD scenarios in src/test/java/.../unit/
- [ ] T032 [P] [US3] Integration BDD scenarios in src/test/java/.../integration/
- [ ] T033 [P] [US3] Functional BDD feature in src/test/java/.../functional/

### Implementation for User Story 3

- [ ] T034 [P] [US3] Create [Entity] in domain/
- [ ] T035 [US3] Implement [UseCase] in application/
- [ ] T036 [US3] Implement adapters and API wiring
- [ ] T037 [US3] Verify JaCoCo coverage thresholds for US3 scope

**Checkpoint**: All user stories should now be independently functional

---

[Add more user story phases as needed, following the same pattern]

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Improvements that affect multiple user stories

- [ ] TXXX [P] Documentation updates in docs/
- [ ] TXXX Code cleanup and refactoring
- [ ] TXXX Performance optimization across all stories
- [ ] TXXX [P] Final JaCoCo report review: all classes >80%, global ≥80%
- [ ] TXXX [P] Regenerate OpenAPI stubs if contracts changed
- [ ] TXXX Security hardening
- [ ] TXXX Run quickstart.md validation

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - BLOCKS all user stories
- **User Stories (Phase 3+)**: All depend on Foundational phase completion
  - User stories can then proceed in parallel (if staffed)
  - Or sequentially in priority order (P1 → P2 → P3)
- **Polish (Final Phase)**: Depends on all desired user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational (Phase 2) - No dependencies on other stories
- **User Story 2 (P2)**: Can start after Foundational (Phase 2) - May integrate with US1 but should be independently testable
- **User Story 3 (P3)**: Can start after Foundational (Phase 2) - May integrate with US1/US2 but should be independently testable

### Within Each User Story

- Tests (if included) MUST be written and FAIL before implementation
- Models before services
- Services before endpoints
- Core implementation before integration
- Story complete before moving to next priority

### Parallel Opportunities

- All Setup tasks marked [P] can run in parallel
- All Foundational tasks marked [P] can run in parallel (within Phase 2)
- Once Foundational phase completes, all user stories can start in parallel (if team capacity allows)
- All tests for a user story marked [P] can run in parallel
- Models within a story marked [P] can run in parallel
- Different user stories can be worked on in parallel by different team members

---

## Parallel Example: User Story 1

```bash
# Launch all tests for User Story 1 together (if tests requested):
Task: "Contract test for [endpoint] in tests/contract/test_[name].py"
Task: "Integration test for [user journey] in tests/integration/test_[name].py"

# Launch all models for User Story 1 together:
Task: "Create [Entity1] model in src/models/[entity1].py"
Task: "Create [Entity2] model in src/models/[entity2].py"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL - blocks all stories)
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: Test User Story 1 independently
5. Deploy/demo if ready

### Incremental Delivery

1. Complete Setup + Foundational → Foundation ready
2. Add User Story 1 → Test independently → Deploy/Demo (MVP!)
3. Add User Story 2 → Test independently → Deploy/Demo
4. Add User Story 3 → Test independently → Deploy/Demo
5. Each story adds value without breaking previous stories

### Parallel Team Strategy

With multiple developers:

1. Team completes Setup + Foundational together
2. Once Foundational is done:
   - Developer A: User Story 1
   - Developer B: User Story 2
   - Developer C: User Story 3
3. Stories complete and integrate independently

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- Each user story should be independently completable and testable
- Verify tests fail before implementing
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
- Avoid: vague tasks, same file conflicts, cross-story dependencies that break independence
