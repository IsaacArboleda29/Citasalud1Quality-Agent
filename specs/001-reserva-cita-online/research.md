# Phase 0 Research: Reserva de cita en línea 24/7

## 1. Estrategia de concurrencia para evitar doble reserva de franja

- **Decision**: Modelar la franja horaria (`FranjaHoraria`) como fila única en
  base de datos con una restricción de unicidad a nivel de esquema sobre
  (médico, fecha, hora de inicio), y usar bloqueo optimista (columna de
  versión) o una transacción con `SELECT ... FOR UPDATE`/actualización
  condicional (`UPDATE ... WHERE estado = 'DISPONIBLE'` verificando filas
  afectadas) al confirmar la reserva. El caso de uso trata "0 filas afectadas"
  como conflicto de franja ya ocupada (FR-006/FR-007).
- **Rationale**: Con carga esperada de cientos de citas/día (no miles de
  solicitudes/segundo), una actualización condicional a nivel de base de datos
  es suficiente para garantizar atomicidad sin necesitar coordinación
  distribuida adicional. Es la solución más simple que cumple SC-003 (0%
  dobles reservas) — alineado con YAGNI.
- **Alternatives considered**: Bloqueo distribuido (Redis/ZooKeeper) —
  descartado por sobre-ingeniería para el volumen esperado; bloqueo optimista
  puro con reintentos automáticos — descartado como innecesario porque el
  flujo de usuario ya contempla mostrar la franja como no disponible y pedir
  otra selección (no requiere reintento transparente).

## 2. Canal de notificación por WhatsApp

- **Decision**: Definir un puerto de dominio `NotificacionPaciente` (interfaz)
  con un método para notificar confirmación de cita, implementado en
  `infrastructure/notificacion/` mediante un adaptador HTTP hacia un proveedor
  de mensajería WhatsApp Business API (o un proveedor intermediario
  compatible, p. ej. Twilio/Meta Cloud API). El envío se realiza de forma
  desacoplada (no bloquea ni revierte la confirmación de la cita si falla).
- **Rationale**: El spec (Assumptions) indica que el fallo de WhatsApp no debe
  revertir la cita y que el reintento es un proceso independiente. Definir un
  puerto permite sustituir el proveedor concreto sin tocar el caso de uso
  (Dependency Inversion, Principio I de la constitución).
- **Alternatives considered**: Envío síncrono bloqueante dentro de la misma
  transacción de confirmación — descartado porque acopla la disponibilidad de
  un proveedor externo a la operación crítica de negocio (reserva) y viola
  FR-004 (registro inmediato) si el proveedor está lento o caído.

## 3. Herramienta para pruebas funcionales BDD

- **Decision**: Usar Cucumber-JVM sobre JUnit Platform Engine para las
  pruebas funcionales, con feature files en `src/test/resources/features/`
  que reflejan literalmente los criterios de aceptación Gherkin del spec.
  Las pruebas unitarias y de integración usan JUnit 5 con nomenclatura y
  estructura Given/When/Then (sin necesidad de Cucumber a ese nivel).
- **Rationale**: Cucumber es el estándar de facto para BDD en el ecosistema
  Java/Spring y permite trazabilidad directa entre los escenarios Gherkin del
  spec y las pruebas ejecutables, cumpliendo el Principio II de la
  constitución. Reservarlo solo para el nivel funcional evita la sobrecarga
  de mantener step definitions para pruebas unitarias triviales (YAGNI).
- **Alternatives considered**: Spock (Groovy) — descartado para no introducir
  un segundo lenguaje de pruebas; JUnit 5 puro con `@DisplayName` simulando
  BDD en todos los niveles — descartado para el nivel funcional porque no
  ofrece la trazabilidad directa con el lenguaje Gherkin del spec.

## 4. Generación de contrato con openapi-generator

- **Decision**: Integrar el plugin `org.openapitools.openapi-generator-gradle-plugin`
  en `build.gradle`, generando interfaces de controlador Spring (`interfaceOnly`)
  y DTOs a partir de `src/main/resources/openapi/openapi.yaml` hacia
  `build/generated/openapi`. El controlador en `interfaces/rest/` implementa la
  interfaz generada y delega en el caso de uso de `application/`.
- **Rationale**: Cumple el Principio IV (API-First): el contrato es la fuente
  única de verdad y el código de transporte se deriva de él, evitando que
  controlador y contrato diverjan.
- **Alternatives considered**: Escribir el controlador y DTOs a mano y luego
  documentar con springdoc/anotaciones (contract-last) — descartado por
  contradecir explícitamente el requisito API-First de la constitución.

## 5. Cobertura JaCoCo por clase y global

- **Decision**: Configurar el plugin `jacoco` en `build.gradle` con una tarea
  `jacocoTestCoverageVerification` con dos reglas: `element = CLASS` con
  mínimo `0.80` de `LINE` (o `INSTRUCTION`) y una regla global (`element =
  BUNDLE`) con mínimo `0.80`, excluyendo del cómputo el código generado por
  `openapi-generator` (`build/generated/**`) y clases de configuración/arranque
  sin lógica (p. ej. la clase `*Application`).
- **Rationale**: Cumple el Principio V; excluir el código generado evita que
  clases fuera del control del equipo distorsionen la métrica de cobertura
  por clase.
- **Alternatives considered**: Solo cobertura global sin regla por clase —
  descartado porque el Principio V exige explícitamente ambas métricas.

## 6. Esquema de base de datos y datos precargados

- **Decision**: Versionar el DDL de las tablas `medico`, `franja_horaria`,
  `paciente` y `cita` (incluyendo la restricción de unicidad de franja de
  `research.md` §1) en `src/main/resources/db/schema.sql`, y un conjunto de
  datos de ejemplo (médicos, franjas horarias en estado `DISPONIBLE` para
  fechas futuras, pacientes con número de WhatsApp de prueba) en
  `src/main/resources/db/data.sql`. Ambos scripts se ejecutan mediante la
  inicialización SQL nativa de Spring Boot (`spring.sql.init.mode=always` en
  el perfil de desarrollo/pruebas), apuntando a H2.
- **Rationale**: El proyecto ya usa H2 sin ninguna herramienta de migración
  (Flyway/Liquibase) configurada; introducir una en esta iteración sería
  sobre-ingeniería frente al alcance de US-01 (YAGNI). Usar `schema.sql` +
  `data.sql` es el mecanismo más simple soportado directamente por Spring
  Boot para tener, de forma reproducible, el esquema y datos de prueba
  (médicos y franjas disponibles) listos tanto para `bootRun` como para las
  pruebas de integración y funcionales de `quickstart.md`, sin pasos manuales.
- **Alternatives considered**: Introducir Flyway/Liquibase — descartado por
  ahora al no existir todavía necesidad de migraciones versionadas
  incrementales en producción (puede reconsiderarse en una iteración futura
  si el proyecto avanza más allá de H2); generar los datos de prueba
  únicamente desde código Java (`CommandLineRunner`) — descartado porque
  mezclaría datos de arranque con lógica de aplicación y dificultaría separar
  "esquema y semilla de datos" de "comportamiento", violando la separación de
  responsabilidades del Principio I.

## Resumen

Todos los aspectos técnicos inicialmente marcados como abiertos en el
Technical Context quedan resueltos; no quedan marcadores `NEEDS
CLARIFICATION` pendientes para esta funcionalidad.
