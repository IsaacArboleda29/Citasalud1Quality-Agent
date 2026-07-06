# Implementation Plan: Reserva de cita en línea 24/7

**Branch**: `001-reserva-cita-online` | **Date**: 2026-07-05 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-reserva-cita-online/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

Permitir que un paciente reserve una cita médica en línea en cualquier momento
(24/7), eligiendo médico, fecha y franja horaria entre las disponibles,
recibiendo confirmación inmediata por WhatsApp, y evitando dobles reservas
sobre la misma franja. El enfoque técnico expone un endpoint REST diseñado
API-First (contrato OpenAPI generado con `openapi-generator`), implementado
sobre Clean Architecture (dominio de agenda/citas aislado de Spring/JPA/HTTP),
con control de concurrencia a nivel de persistencia para garantizar unicidad
de la franja reservada, y notificación asíncrona por WhatsApp desacoplada del
flujo de confirmación de la cita.

## Technical Context

**Language/Version**: Java 25 (Gradle toolchain, ya configurado en `build.gradle`)

**Primary Dependencies**: Spring Boot 4.1 (Web MVC, Data JPA), Lombok,
`openapi-generator-gradle-plugin` (generación de interfaces de controlador y
DTOs a partir del contrato OpenAPI), springdoc-openapi (exposición de la
documentación interactiva del contrato ya generado), Cucumber-JVM + JUnit
Platform Engine (pruebas funcionales BDD sobre la API)

**Storage**: Base de datos relacional vía Spring Data JPA; H2 para desarrollo
y pruebas (ya configurado en el proyecto). El modelo de franjas/citas se
diseña de forma independiente del motor concreto. El esquema (DDL) y los
datos precargados (médicos, franjas horarias, pacientes) se versionan como
scripts SQL en `src/main/resources/db/` (`schema.sql`, `data.sql`), según
`research.md` §6.

**Testing**: JUnit 5 + Mockito (unitarias), `@DataJpaTest`/Spring Boot Test
con H2 (integración), Cucumber-JVM (funcionales, feature files en Gherkin
ejecutados contra la API vía MockMvc/RestAssured), JaCoCo (cobertura)

**Target Platform**: Servicio backend REST desplegado como aplicación Spring
Boot (JVM), consumido por un cliente web/móvil no incluido en este repositorio

**Project Type**: web-service (backend único, sin frontend en este repositorio)

**Performance Goals**: Detección de conflicto de franja respondida en <2s
(p95), acorde a SC-004; confirmación exitosa de reserva respondida en <2s
(p95) como supuesto adicional de rendimiento (no derivado directamente de
ningún Success Criterion del spec); envío de la solicitud de notificación
WhatsApp encolada en <1min tras la confirmación (SC-002 — "encolado" es una
garantía más débil que "enviado"; ver Assumptions en `spec.md`)

**Constraints**: Disponibilidad de reserva 24/7 (sin ventana de mantenimiento
que coincida con horario de atención); garantía de unicidad de franja bajo
confirmaciones concurrentes (0% de dobles reservas, SC-003); fallo de envío de
WhatsApp no debe revertir ni bloquear la cita ya confirmada

**Scale/Scope**: Alcance de esta iteración: un único endpoint funcional de
reserva (consultar disponibilidad, confirmar cita) para el flujo del paciente;
volumen esperado acorde a una clínica/consultorio (cientos de citas/día, no
miles de solicitudes concurrentes por segundo)

**Nota de alcance de Success Criteria**: SC-001 (reserva completa en <3 min)
y la fracción de SC-004 relativa a "90% completa una franja alternativa en
la misma sesión" son métricas de experiencia de usuario que dependen del
cliente (web/móvil) consumidor de esta API, no incluido en este repositorio.
Este backend solo puede garantizar las condiciones necesarias (disponibilidad
24/7, latencia de API <2s, feedback inmediato de conflicto); la validación
completa de SC-001/SC-004 requiere pruebas end-to-end con el cliente real,
fuera del alcance de esta iteración.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Gate | Estado |
|-----------|------|--------|
| I. Clean Architecture | El diseño separa `domain` (entidades Cita/Franja/reglas de disponibilidad), `application` (caso de uso "reservar cita"), `infrastructure` (JPA, adaptador WhatsApp) e `interfaces` (controlador REST generado desde OpenAPI). Las capas internas no referencian Spring/JPA. | PASS |
| II. BDD Testing Discipline | Los dos criterios de aceptación Gherkin del spec se traducen en escenarios de Cucumber (funcionales); el caso de uso y las reglas de disponibilidad tienen pruebas unitarias Given/When/Then; el repositorio JPA tiene prueba de integración que verifica la restricción de unicidad de franja. | PASS |
| III. SOLID/YAGNI/DRY | Solo se modela lo requerido por US-01 (sin cancelación/reprogramación, fuera de alcance). Una única fuente de verdad para la regla de disponibilidad de franja (en el dominio), sin duplicarla en el adaptador REST. | PASS |
| IV. API-First con OpenAPI | El contrato `contracts/openapi.yaml` se define antes de la implementación del controlador; `openapi-generator` se usa para generar las interfaces de controlador/DTOs a partir de dicho contrato. | PASS |
| V. Cobertura JaCoCo | El plan incluye pruebas en los tres niveles suficientes para cubrir dominio, caso de uso, adaptadores y controlador; se requiere configurar `violationRules` de JaCoCo (>80% por clase, ≥80% global) como parte de las tareas de implementación. | PASS (pendiente de configuración en `build.gradle` durante implementación) |

No se identifican violaciones que requieran justificación en la sección
Complexity Tracking.

## Project Structure

### Documentation (this feature)

```text
specs/001-reserva-cita-online/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md        # Phase 1 output (/speckit-plan command)
├── quickstart.md        # Phase 1 output (/speckit-plan command)
├── contracts/           # Phase 1 output (/speckit-plan command)
│   └── openapi.yaml
└── tasks.md             # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)

```text
src/main/java/org/ups/citasalud/
├── domain/
│   ├── model/            # Cita, Paciente, Medico, FranjaHoraria (entidades de dominio, sin anotaciones JPA)
│   └── port/              # Interfaces (puertos): CitaRepository, NotificacionPaciente
├── application/
│   └── reservacita/       # Caso de uso ReservarCitaUseCase + reglas de negocio de disponibilidad
├── infrastructure/
│   ├── persistence/        # Entidades JPA + adaptadores que implementan domain/port (CitaRepository)
│   └── notificacion/       # Adaptador de envío de confirmación por WhatsApp
└── interfaces/
    └── rest/               # Controlador REST (implementa la interfaz generada por openapi-generator) + mapeo DTO↔dominio

src/main/resources/
├── application.yaml
├── openapi/
│   └── openapi.yaml        # Copia del contrato fuente usada por el plugin openapi-generator en build time
└── db/
    ├── schema.sql          # DDL de las tablas medico, franja_horaria, paciente, cita (+ restricción de unicidad de franja)
    └── data.sql            # Datos precargados (médicos, franjas horarias disponibles, pacientes) para dev y pruebas

build/generated/openapi/     # Código generado por openapi-generator (interfaces de controlador, DTOs) — no versionado

src/test/java/org/ups/citasalud/
├── unit/                   # Pruebas unitarias de domain/ y application/ (Given/When/Then)
├── integration/            # Pruebas de integración de infrastructure/ (persistencia, adaptador WhatsApp)
└── functional/             # Step definitions de Cucumber

src/test/resources/features/
└── reserva-cita-online.feature   # Escenarios Gherkin (mapean los criterios de aceptación del spec)
```

**Structure Decision**: Proyecto único (backend Spring Boot ya existente en
este repositorio, sin frontend). Se adopta la estructura de Clean Architecture
dentro de `src/main/java/org/ups/citasalud/` con los paquetes `domain`,
`application`, `infrastructure` e `interfaces`, y se añade el contrato OpenAPI
en `specs/001-reserva-cita-online/contracts/openapi.yaml` (copiado a
`src/main/resources/openapi/` para su uso por `openapi-generator` en build
time). Las pruebas se organizan en `unit/`, `integration/` y `functional/`
bajo `src/test/java`, con los escenarios BDD en `src/test/resources/features/`.
El esquema relacional y los datos precargados (médicos, franjas horarias y
pacientes de ejemplo) se versionan en `src/main/resources/db/schema.sql` y
`src/main/resources/db/data.sql`, ejecutados automáticamente por la
inicialización SQL de Spring Boot sobre H2 (ver `research.md` §6), de modo
que tanto el entorno de desarrollo (`bootRun`) como las pruebas de integración
y funcionales arrancan con datos consistentes sin pasos manuales.

## Complexity Tracking

> No violations to justify — this section is intentionally left without
> entries because the Constitution Check above shows all gates as PASS.
