# Quickstart: Reserva de cita en línea 24/7

Guía para validar de extremo a extremo la historia US-01 una vez implementada.

## Prerrequisitos

- Java 25 (toolchain configurado vía Gradle, ver `build.gradle`).
- Sin dependencias externas: el perfil de desarrollo/pruebas usa H2 en
  memoria (ya configurado en el proyecto).
- Contrato fuente en `specs/001-reserva-cita-online/contracts/openapi.yaml`
  copiado a `src/main/resources/openapi/openapi.yaml` (ver `plan.md` →
  Project Structure).
- Esquema y datos de prueba precargados automáticamente al arrancar, desde
  `src/main/resources/db/schema.sql` y `src/main/resources/db/data.sql` (ver
  `research.md` §6): no se requiere ningún paso manual de creación de
  médicos o franjas horarias antes de ejecutar los escenarios siguientes.

## Levantar el servicio

```bash
./gradlew bootRun
```

El servicio expone la API descrita en `contracts/openapi.yaml` (ver
`data-model.md` para el significado de cada entidad).

## Escenario 1 — Reserva exitosa fuera de horario de atención telefónica

1. Consultar franjas disponibles de un médico para una fecha futura:
   `GET /medicos/{medicoId}/franjas?fecha=YYYY-MM-DD`
   → **Esperado**: 200 con al menos una franja en estado `DISPONIBLE`.
2. Confirmar la reserva sobre una de esas franjas:
   `POST /citas` con `{ "pacienteId": ..., "franjaHorariaId": ... }`
   → **Esperado**: 201 con la `Cita` creada en estado `CONFIRMADA`.
3. Verificar que la franja consultada en el paso 1 ya no aparece como
   `DISPONIBLE` al repetir la consulta del paso 1.
4. Verificar (según el adaptador de notificación configurado, ver
   `research.md` §2) que se generó un intento de envío de confirmación por
   WhatsApp para el `pacienteId` de la cita creada.

Corresponde al criterio de aceptación 1 de `spec.md` (US-01).

## Escenario 2 — Franja ya ocupada

1. Repetir el paso 2 del Escenario 1 usando el mismo `franjaHorariaId` que ya
   fue confirmado.
   → **Esperado**: 409 (conflicto), con el cuerpo de error indicando que la
   franja no está disponible.
2. Repetir la consulta `GET /medicos/{medicoId}/franjas?fecha=YYYY-MM-DD` y
   confirmar que la franja aparece en estado `OCUPADA` (no se ofrece como
   opción para una nueva reserva).

Corresponde al criterio de aceptación 2 de `spec.md` (US-01).

## Pruebas automatizadas equivalentes

- **Funcionales (Cucumber)**: `src/test/resources/features/reserva-cita-online.feature`
  ejecuta ambos escenarios anteriores contra la API (ver `research.md` §3).
- **Unitarias**: reglas de disponibilidad y el caso de uso `ReservarCitaUseCase`
  en `src/test/java/.../unit/`.
- **Integración**: restricción de unicidad de franja y transición de estado en
  `src/test/java/.../integration/` contra H2.

Ejecutar todas las pruebas y generar el reporte de cobertura:

```bash
./gradlew test jacocoTestReport jacocoTestCoverageVerification
```

→ **Esperado**: build exitoso solo si la cobertura por clase es >80% y la
cobertura global es ≥80% (Principio V de la constitución).
