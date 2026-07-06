# Data Model: Reserva de cita en línea 24/7

Entidades de dominio derivadas del spec (`spec.md` → Key Entities), modeladas
sin dependencias de framework (Principio I — Clean Architecture). Las
anotaciones de persistencia (JPA) viven exclusivamente en
`infrastructure/persistence/` como entidades separadas, mapeadas hacia/desde
estos modelos de dominio. El DDL correspondiente a estas tablas
(`medico`, `franja_horaria`, `paciente`, `cita`) y los datos precargados de
ejemplo se versionan en `src/main/resources/db/schema.sql` y
`src/main/resources/db/data.sql` (ver `research.md` §6, `plan.md` → Project
Structure).

## Paciente

Persona que solicita y posee la cita.

| Campo | Tipo | Reglas |
|-------|------|--------|
| id | identificador único | requerido, inmutable |
| numeroWhatsapp | teléfono (E.164) | requerido; usado como destino de la confirmación (FR-005) |

## Medico

Profesional de salud que atiende la cita.

| Campo | Tipo | Reglas |
|-------|------|--------|
| id | identificador único | requerido, inmutable |
| especialidad | texto | requerido |

## FranjaHoraria

Bloque de tiempo específico de un médico que puede estar disponible u ocupado.
Es el agregado raíz sobre el que se aplica el control de concurrencia (ver
`research.md` §1).

| Campo | Tipo | Reglas |
|-------|------|--------|
| id | identificador único | requerido, inmutable |
| medicoId | referencia a Medico | requerido |
| fecha | fecha | requerido; MUST ser fecha/hora futura respecto al momento de la reserva (FR-008) |
| horaInicio / horaFin | hora | requerido; único junto con `medicoId` y `fecha` (restricción de unicidad, FR-006) |
| estado | enum: `DISPONIBLE` \| `OCUPADA` | transición `DISPONIBLE → OCUPADA` solo ocurre al confirmar una Cita exitosamente |

**Transición de estado**:

```text
DISPONIBLE --(confirmar cita exitosa, FR-004)--> OCUPADA
DISPONIBLE --(intento de confirmar franja ya OCUPADA)--> (sin cambio; error de conflicto, FR-007)
```

## Cita

Representa la reserva confirmada de un paciente con un médico en una franja
horaria específica.

| Campo | Tipo | Reglas |
|-------|------|--------|
| id | identificador único | requerido, inmutable |
| pacienteId | referencia a Paciente | requerido |
| franjaHorariaId | referencia a FranjaHoraria | requerido; único (una franja solo puede tener una Cita, FR-006) |
| estado | enum: `CONFIRMADA` | valor fijo en el alcance de esta historia (cancelación/reprogramación fuera de alcance) |
| creadaEn | fecha-hora | requerido; momento de confirmación (FR-004) |

**Invariantes**:

- Una `Cita` MUST solo poder crearse si la `FranjaHoraria` referenciada estaba
  en estado `DISPONIBLE` en el momento de la confirmación (FR-006).
- Crear una `Cita` MUST transicionar la `FranjaHoraria` asociada a `OCUPADA`
  en la misma operación atómica (ver `research.md` §1).

## NotificacionConfirmacion (concepto de dominio, no persistido como entidad)

Representa el intento de envío de la confirmación por WhatsApp tras crear una
`Cita`. Modelado como un puerto (`NotificacionPaciente`, ver `research.md` §2)
en lugar de una entidad persistida, ya que el fallo de envío no afecta la
validez de la `Cita` (Assumptions del spec).

| Campo (payload del puerto) | Tipo | Reglas |
|------|------|--------|
| citaId | referencia a Cita | requerido |
| numeroWhatsapp | teléfono | requerido (tomado de Paciente) |
| mensaje | texto | contiene médico, fecha y hora de la cita confirmada |
