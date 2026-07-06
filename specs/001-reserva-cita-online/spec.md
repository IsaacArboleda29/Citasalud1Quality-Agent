# Feature Specification: Reserva de cita en línea 24/7

**Feature Branch**: `001-reserva-cita-online`

**Created**: 2026-07-05

**Status**: Draft

**Input**: User description: "US-01 · Reserva de cita en linea 24/7 · epica E-01 · 8 pts — Como paciente, quiero reservar una cita en linea en cualquier momento del dia, para no tener que llamar durante mi horario de almuerzo ni acumular intentos fallidos."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Reservar cita en línea en cualquier momento (Priority: P1)

Como paciente, quiero reservar una cita médica en línea en cualquier momento del
día (incluso fuera del horario de atención telefónica), eligiendo médico, fecha
y hora entre las franjas disponibles, para no depender de llamar durante mi
horario de almuerzo ni acumular intentos fallidos por líneas ocupadas.

**Why this priority**: Es la funcionalidad núcleo de la épica E-01: sin la
capacidad de reservar en línea 24/7, no existe producto. Habilita el flujo de
valor principal (autoservicio del paciente) y es la base sobre la que se
construyen historias futuras (cancelación, reprogramación, recordatorios).

**Independent Test**: Puede probarse de forma completa accediendo al sistema
fuera del horario de atención telefónica, seleccionando un médico, una fecha y
una franja horaria disponibles, confirmando la reserva, y verificando que la
cita queda registrada y que se recibe la confirmación por WhatsApp — sin
necesidad de ninguna otra historia de usuario implementada.

**Acceptance Scenarios**:

1. **Given** el paciente accede al sistema fuera del horario de atención
   telefónica, **When** elige médico, fecha y hora disponibles y confirma,
   **Then** la cita queda registrada y el paciente recibe confirmación por
   WhatsApp.
2. **Given** el paciente intenta seleccionar una franja ya ocupada, **When**
   intenta confirmarla, **Then** el sistema la muestra como no disponible y lo
   invita a elegir otra franja.

---

### Edge Cases

- ¿Qué ocurre si dos pacientes seleccionan la misma franja disponible casi
  simultáneamente e intentan confirmar al mismo tiempo? El sistema MUST
  garantizar que solo una de las confirmaciones tenga éxito y la otra reciba el
  aviso de franja no disponible (ver FR-006).
- ¿Qué ocurre si el envío de la confirmación por WhatsApp falla (número
  inválido, servicio no disponible)? La reserva ya registrada MUST mantenerse
  válida; el sistema MUST registrar el fallo de notificación para reintento o
  seguimiento posterior, sin revertir la cita (ver Assumptions).
- ¿Qué ocurre si el paciente no completa la selección de médico/fecha/hora y
  abandona el proceso? No debe quedar ninguna cita registrada ni una franja
  bloqueada de forma permanente.
- ¿Qué ocurre si el paciente intenta reservar una franja fuera del rango de
  disponibilidad configurado por el médico (por ejemplo, un horario ya
  vencido)? El sistema MUST rechazar la selección y no debe presentarla como
  disponible.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema MUST permitir a cualquier paciente consultar médicos,
  fechas y franjas horarias disponibles en cualquier momento del día, todos los
  días de la semana (disponibilidad 24/7), sin restricción al horario de
  atención telefónica.
- **FR-002**: El sistema MUST permitir al paciente seleccionar un médico, una
  fecha y una franja horaria entre las opciones disponibles.
- **FR-003**: El sistema MUST permitir al paciente confirmar la reserva de la
  franja seleccionada.
- **FR-004**: El sistema MUST registrar la cita como confirmada inmediatamente
  después de una confirmación exitosa.
- **FR-005**: El sistema MUST enviar al paciente una confirmación de la cita
  por WhatsApp inmediatamente después de registrar la cita.
- **FR-006**: El sistema MUST validar la disponibilidad de la franja en el
  momento de la confirmación, de forma que dos pacientes no puedan reservar
  exitosamente la misma franja del mismo médico.
- **FR-007**: El sistema MUST mostrar como "no disponible" cualquier franja que
  ya haya sido reservada y MUST invitar al paciente a elegir otra franja
  disponible cuando intente confirmar una franja ocupada.
- **FR-008**: El sistema MUST impedir la selección de franjas que no
  correspondan a la disponibilidad vigente del médico (franjas vencidas o no
  configuradas).

### Key Entities

- **Cita**: Representa la reserva confirmada de un paciente con un médico en
  una fecha y hora específicas. Atributos clave: paciente asociado, médico
  asociado, fecha, hora, estado (confirmada), momento de creación.
- **Paciente**: Persona que solicita y posee la cita. Atributos clave:
  identificador, datos de contacto necesarios para recibir la confirmación por
  WhatsApp (número telefónico).
- **Médico**: Profesional de salud que atiende la cita. Atributos clave:
  identificador, especialidad, franjas de disponibilidad configuradas.
- **Franja horaria (disponibilidad)**: Bloque de tiempo específico de un
  médico que puede estar disponible u ocupado. Atributos clave: médico
  asociado, fecha, hora de inicio/fin, estado (disponible/ocupado).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un paciente puede completar la reserva de una cita (elegir
  médico, fecha, hora y confirmar) en menos de 3 minutos, en cualquier momento
  del día.
- **SC-002**: El 100% de las citas confirmadas exitosamente generan el envío
  de una confirmación por WhatsApp en menos de 1 minuto tras la confirmación.
- **SC-003**: 0% de citas duplicadas (doble reserva) para la misma combinación
  de médico, fecha y hora.
- **SC-004**: Cuando un paciente intenta reservar una franja ya ocupada, recibe
  el aviso de no disponibilidad en menos de 2 segundos y, en al menos el 90%
  de los casos, logra completar la reserva de una franja alternativa en la
  misma sesión.

## Assumptions

- El envío de la confirmación por WhatsApp puede implementarse como un
  encolado asíncrono hacia el proveedor de mensajería (no como entrega
  garantizada al dispositivo del paciente) dentro de la ventana de 1 minuto
  de SC-002; la entrega final depende de la disponibilidad del proveedor
  externo y está fuera del control directo del sistema.
- El paciente ya cuenta con una cuenta o identificación registrada en el
  sistema, incluyendo un número de teléfono válido para WhatsApp; el flujo de
  registro/autenticación del paciente está fuera del alcance de esta historia.
- Las franjas de disponibilidad de cada médico ya existen y son gestionadas por
  otra funcionalidad (configuración de agenda médica); esta historia solo
  cubre la reserva sobre franjas ya existentes.
- Si el envío de la confirmación por WhatsApp falla, la cita permanece válida y
  el reintento o notificación alternativa se gestiona como un proceso
  independiente (fuera del alcance de esta historia).
- La cancelación o reprogramación de una cita ya reservada está fuera del
  alcance de esta historia (US-01) y se abordará en historias posteriores.
