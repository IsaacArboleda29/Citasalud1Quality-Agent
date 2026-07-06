---

description: "Task list template for feature implementation"
---

# Tasks: Reserva de cita en línea 24/7

**Input**: Design documents from `/specs/001-reserva-cita-online/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/openapi.yaml, quickstart.md

**Tests**: Incluidas — la constitución del proyecto (Principio II, BDD Testing
Discipline) exige pruebas unitarias, de integración y funcionales para toda
funcionalidad; no son opcionales en este proyecto.

**Organization**: Un único user story (US1, P1) según `spec.md`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1)
- Include exact file paths in descriptions

## Path Conventions

Proyecto único (backend Spring Boot), Clean Architecture, según `plan.md` →
Project Structure:

- `src/main/java/org/ups/citasalud/{domain,application,infrastructure,interfaces}`
- `src/main/resources/openapi/openapi.yaml`
- `src/main/resources/db/{schema.sql,data.sql}`
- `src/test/java/org/ups/citasalud/{unit,integration,functional}`
- `src/test/resources/features/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Inicialización del proyecto, contrato API-First, esquema/datos de
base de datos y pipeline de calidad (JaCoCo en CI)

- [X] T001 Crear el esqueleto de paquetes de Clean Architecture: `src/main/java/org/ups/citasalud/domain/model/`, `domain/port/`, `application/reservacita/`, `infrastructure/persistence/`, `infrastructure/notificacion/`, `interfaces/rest/`
- [X] T002 Copiar el contrato fuente `specs/001-reserva-cita-online/contracts/openapi.yaml` a `src/main/resources/openapi/openapi.yaml`
- [X] T003 [P] Crear el DDL de las tablas `medico`, `franja_horaria`, `paciente`, `cita` (incluyendo la restricción de unicidad de franja médico+fecha+horaInicio) en `src/main/resources/db/schema.sql`, según `data-model.md` y `research.md` §6
- [X] T004 [P] Crear datos precargados de ejemplo (médicos, franjas horarias en estado `DISPONIBLE` para fechas futuras, pacientes con número de WhatsApp de prueba) en `src/main/resources/db/data.sql`, según `research.md` §6
- [X] T005 [P] Añadir y configurar `org.openapitools.openapi-generator-gradle-plugin` en `build.gradle` (generador `spring`, `interfaceOnly=true`, input `src/main/resources/openapi/openapi.yaml`, output `build/generated/openapi`) según `research.md` §4
- [X] T006 [P] Añadir y configurar el plugin `jacoco` en `build.gradle` con `jacocoTestCoverageVerification` (regla `CLASS` mínimo 0.80 `LINE`, regla `BUNDLE` mínimo 0.80), excluyendo `build/generated/**` y la clase `CitaSalud1ServiceApplication`, según `research.md` §5
- [X] T007 [P] Añadir dependencias de Cucumber-JVM + `junit-platform-suite` (motor JUnit Platform) en `build.gradle` para las pruebas funcionales, según `research.md` §3
- [X] T008 [P] Añadir y configurar `springdoc-openapi` en `build.gradle` para exponer la documentación interactiva (Swagger UI) del contrato ya generado por `openapi-generator`
- [X] T009 Configurar `spring.sql.init.mode=always` (perfil de desarrollo/pruebas) en `src/main/resources/application.yaml` para que Spring Boot ejecute `schema.sql`/`data.sql` automáticamente sobre H2 al arrancar, según `research.md` §6 (depende de T003, T004)
- [X] T010 [P] Configurar pipeline de CI (p. ej. `.github/workflows/ci.yml`) que ejecute `./gradlew test jacocoTestReport jacocoTestCoverageVerification` en cada push/PR, fallando el build si no se cumplen los umbrales de cobertura, según los Principios II y V de la constitución

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Modelo de dominio y puertos que toda la User Story 1 requiere

**⚠️ CRITICAL**: Ninguna tarea de la User Story 1 puede iniciarse hasta completar esta fase

- [X] T011 [P] Crear modelo de dominio `Paciente` (id, numeroWhatsapp) en `src/main/java/org/ups/citasalud/domain/model/Paciente.java`, según `data-model.md`
- [X] T012 [P] Crear modelo de dominio `Medico` (id, especialidad) en `src/main/java/org/ups/citasalud/domain/model/Medico.java`, según `data-model.md`
- [X] T013 [P] Crear modelo de dominio `FranjaHoraria` (id, medicoId, fecha, horaInicio, horaFin, estado `DISPONIBLE`/`OCUPADA`) con la regla de transición de estado descrita en `data-model.md`, en `src/main/java/org/ups/citasalud/domain/model/FranjaHoraria.java`
- [X] T014 Crear modelo de dominio `Cita` (id, pacienteId, franjaHorariaId, estado `CONFIRMADA`, creadaEn) con las invariantes de `data-model.md`, en `src/main/java/org/ups/citasalud/domain/model/Cita.java` (depende de T011, T012, T013)
- [X] T015 [P] Definir el puerto `CitaRepository` (consultar franjas disponibles por médico/fecha; confirmar reserva de forma atómica devolviendo conflicto si la franja ya no está disponible) en `src/main/java/org/ups/citasalud/domain/port/CitaRepository.java`, según `research.md` §1
- [X] T016 [P] Definir el puerto `NotificacionPaciente` (notificar confirmación de cita) en `src/main/java/org/ups/citasalud/domain/port/NotificacionPaciente.java`, según `research.md` §2

**Checkpoint**: Modelo de dominio y puertos listos — puede iniciarse la User Story 1

---

## Phase 3: User Story 1 - Reservar cita en línea en cualquier momento (Priority: P1) 🎯 MVP

**Goal**: El paciente consulta franjas disponibles de un médico, confirma una
reserva sobre una franja disponible (recibiendo confirmación por WhatsApp), y
si intenta confirmar una franja ya ocupada el sistema lo informa e invita a
elegir otra (FR-001 a FR-008 de `spec.md`).

**Independent Test**: Ejecutar los dos escenarios de `quickstart.md` contra el
servicio levantado con `./gradlew bootRun` (con el esquema y los datos
precargados de `src/main/resources/db/` ya aplicados automáticamente): (1)
reserva exitosa sobre una franja disponible con confirmación por WhatsApp,
(2) intento de reserva sobre una franja ya ocupada devuelve conflicto y no
altera la cita existente.

### Tests for User Story 1 ⚠️

> **NOTE: Escribir estas pruebas PRIMERO y verificar que fallan antes de implementar**

- [X] T017 [P] [US1] Feature Gherkin con los dos escenarios de aceptación de `spec.md` (reserva exitosa fuera de horario telefónico; franja ya ocupada) en `src/test/resources/features/reserva-cita-online.feature`
- [X] T018 [P] [US1] Step definitions del feature anterior, invocando la API vía MockMvc/RestAssured, en `src/test/java/org/ups/citasalud/functional/ReservaCitaStepDefinitions.java`
- [X] T019 [P] [US1] Suite/runner de Cucumber sobre JUnit Platform en `src/test/java/org/ups/citasalud/functional/CucumberTestSuite.java`
- [X] T020 [P] [US1] Prueba unitaria Given/When/Then de las reglas de disponibilidad y transición de estado de `FranjaHoraria` en `src/test/java/org/ups/citasalud/unit/domain/FranjaHorariaTest.java`
- [X] T021 [P] [US1] Prueba unitaria Given/When/Then de `ReservarCitaUseCase` (con `CitaRepository` y `NotificacionPaciente` doblados) cubriendo reserva exitosa y conflicto de franja ocupada, en `src/test/java/org/ups/citasalud/unit/application/ReservarCitaUseCaseTest.java`
- [X] T022 [P] [US1] Prueba de integración del adaptador JPA de `CitaRepository` contra H2 (arrancado con `schema.sql`/`data.sql`), verificando la restricción de unicidad de franja y la transición atómica `DISPONIBLE → OCUPADA`, en `src/test/java/org/ups/citasalud/integration/persistence/CitaRepositoryJpaAdapterIT.java` (depende de T003, T004, T009)

### Implementation for User Story 1

- [X] T023 [US1] Implementar `ReservarCitaUseCase` (orquesta: validar franja disponible, confirmar cita, transicionar franja a `OCUPADA`, invocar notificación) en `src/main/java/org/ups/citasalud/application/reservacita/ReservarCitaUseCase.java` (depende de T014, T015, T016)
- [X] T024 [P] [US1] Crear entidades JPA `FranjaHorariaJpaEntity` y `CitaJpaEntity` (mapeadas al esquema de `schema.sql`, con restricción de unicidad médico+fecha+horaInicio) en `src/main/java/org/ups/citasalud/infrastructure/persistence/` (depende de T003)
- [X] T025 [US1] Implementar `CitaRepositoryJpaAdapter` (implementa el puerto `CitaRepository` con actualización condicional atómica para evitar doble reserva, según `research.md` §1) en `src/main/java/org/ups/citasalud/infrastructure/persistence/CitaRepositoryJpaAdapter.java` (depende de T024, T015)
- [X] T026 [US1] Implementar `WhatsappNotificacionAdapter` (implementa el puerto `NotificacionPaciente`, envío desacoplado que no revierte la cita ante fallo, según `research.md` §2) en `src/main/java/org/ups/citasalud/infrastructure/notificacion/WhatsappNotificacionAdapter.java` (depende de T016)
- [X] T027 [US1] Implementar el controlador REST (implementa la interfaz generada por `openapi-generator` a partir de `openapi.yaml`, cubriendo las operaciones `listarFranjasDisponibles` y `reservarCita`, delega en `ReservarCitaUseCase`) en `src/main/java/org/ups/citasalud/interfaces/rest/CitasController.java` (depende de T002, T005, T023)
- [X] T028 [P] [US1] Implementar el mapeo DTO↔dominio (`FranjaHoriaDto`↔`FranjaHoraria`, `Cita`↔`CitaDto`) en `src/main/java/org/ups/citasalud/interfaces/rest/CitaDtoMapper.java`
- [X] T029 [US1] Implementar manejo de errores (409 franja no disponible, 422 solicitud inválida) mediante `@ControllerAdvice` en `src/main/java/org/ups/citasalud/interfaces/rest/ApiExceptionHandler.java`
- [X] T030 [US1] Añadir logging estructurado de la operación de reserva (creación de cita, conflicto de franja, resultado de notificación) en `ReservarCitaUseCase` y los adaptadores de infraestructura

**Checkpoint**: La User Story 1 es completamente funcional y comprobable de forma independiente

---

## Phase Final: Polish & Cross-Cutting Concerns

**Purpose**: Verificación de calidad transversal exigida por la constitución del proyecto

- [X] T031 Ejecutar `./gradlew test jacocoTestReport jacocoTestCoverageVerification` y confirmar que se cumplen los umbrales de cobertura (>80% por clase, ≥80% global, Principio V)
- [X] T032 [P] Ejecutar manualmente los dos escenarios de `quickstart.md` contra el servicio levantado (`./gradlew bootRun`) para validar el flujo end-to-end
- [X] T033 Revisar el código de la User Story 1 contra SOLID/YAGNI/DRY (Principio III) y refactorizar cualquier duplicación de la regla de disponibilidad de franja detectada
- [X] T034 [P] Documentar el uso de la API (endpoints, ejemplos de solicitud/respuesta) referenciando `contracts/openapi.yaml`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias — puede iniciarse de inmediato
- **Foundational (Phase 2)**: Depende de Setup — BLOQUEA la User Story 1
- **User Story 1 (Phase 3)**: Depende de Foundational
- **Polish (Final Phase)**: Depende de que la User Story 1 esté completa

### Within User Story 1

- Tests (T017–T022) MUST escribirse y fallar antes de implementar
- Modelos de dominio (Phase 2) antes que caso de uso (T023)
- Caso de uso y puertos antes que adaptadores de infraestructura (T025, T026)
- Adaptadores de infraestructura antes que el controlador REST (T027)
- Controlador antes que manejo de errores y logging (T029, T030)
- `schema.sql`/`data.sql` (T003, T004) antes que la prueba de integración de persistencia (T022) y que las entidades JPA (T024)
- El pipeline de CI (T010) puede configurarse en cualquier momento de la Fase 1, pero solo resulta útil una vez que existen pruebas que ejecutar (Fase 3)

### Parallel Opportunities

- T003, T004, T005, T006, T007, T008, T010 (Setup) pueden ejecutarse en paralelo; T009 depende de T003 y T004
- T011, T012, T013, T015, T016 (Foundational) pueden ejecutarse en paralelo
- T017–T022 (tests de US1) pueden ejecutarse en paralelo entre sí
- T024 y T028 (US1, archivos distintos) pueden ejecutarse en paralelo con otras tareas [P] de la misma fase
- T032 y T034 (Polish) pueden ejecutarse en paralelo

---

## Parallel Example: User Story 1

```bash
# Lanzar juntas todas las pruebas de la User Story 1:
Task: "Feature Gherkin en src/test/resources/features/reserva-cita-online.feature"
Task: "Step definitions en src/test/java/org/ups/citasalud/functional/ReservaCitaStepDefinitions.java"
Task: "Cucumber suite en src/test/java/org/ups/citasalud/functional/CucumberTestSuite.java"
Task: "Unit test FranjaHoraria en src/test/java/org/ups/citasalud/unit/domain/FranjaHorariaTest.java"
Task: "Unit test ReservarCitaUseCase en src/test/java/org/ups/citasalud/unit/application/ReservarCitaUseCaseTest.java"
Task: "Integration test CitaRepositoryJpaAdapter en src/test/java/org/ups/citasalud/integration/persistence/CitaRepositoryJpaAdapterIT.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 única)

1. Completar Phase 1: Setup (incluye esquema/datos precargados en `src/main/resources/db/` y el pipeline de CI)
2. Completar Phase 2: Foundational (CRÍTICO — bloquea la User Story 1)
3. Completar Phase 3: User Story 1
4. **DETENER y VALIDAR**: probar la User Story 1 de forma independiente vía `quickstart.md`
5. Completar Phase Final: Polish (cobertura JaCoCo, documentación)

### Incremental Delivery

Al haber una única User Story (P1) en el alcance actual (US-01), la entrega
incremental coincide con el MVP: Setup + Foundational + US1 + Polish
constituyen la entrega completa de esta iteración. Historias futuras
(cancelación, reprogramación, recordatorios) se planificarán como nuevas
features independientes.

---

## Notes

- [P] tasks = archivos distintos, sin dependencias entre sí
- [US1] mapea la tarea a la única user story de esta iteración
- Verificar que las pruebas fallan antes de implementar (T017–T022 antes de T023+)
- Hacer commit tras cada tarea o grupo lógico de tareas
- Detenerse en el checkpoint de la Phase 3 para validar la User Story 1 antes de pasar a Polish
