# API: Reserva de cita en línea 24/7 (US-01)

Contrato fuente (API-First, Principio IV): `specs/001-reserva-cita-online/contracts/openapi.yaml`
(copiado en build a `src/main/resources/openapi/openapi.yaml`, usado por `openapi-generator`).
Documentación interactiva servida por springdoc en `/swagger-ui.html` una vez el
servicio está levantado (`./gradlew bootRun`).

## `GET /medicos/{medicoId}/franjas?fecha=YYYY-MM-DD`

Lista las franjas horarias del médico para la fecha dada.

```bash
curl "http://localhost:8080/medicos/11111111-1111-1111-1111-111111111111/franjas?fecha=2026-07-10"
```

Respuesta `200`:

```json
[
  {
    "id": "55555555-5555-5555-5555-555555555551",
    "medicoId": "11111111-1111-1111-1111-111111111111",
    "fecha": "2026-07-10",
    "horaInicio": "08:00:00",
    "horaFin": "08:30:00",
    "estado": "DISPONIBLE"
  }
]
```

## `POST /citas`

Confirma la reserva de una franja horaria disponible.

```bash
curl -X POST http://localhost:8080/citas \
  -H "Content-Type: application/json" \
  -d '{"pacienteId":"33333333-3333-3333-3333-333333333333","franjaHorariaId":"55555555-5555-5555-5555-555555555551"}'
```

- `201 Created` — cita confirmada; se encola la notificación por WhatsApp (FR-005).
- `409 Conflict` — la franja ya no está disponible (FR-006/FR-007); elegir otra franja.
- `422 Unprocessable Entity` — la franja no existe o ya no está vigente (FR-008).

## Datos de prueba precargados

`src/main/resources/db/data.sql` precarga médicos, pacientes y franjas
`DISPONIBLE` (ver ese archivo para los IDs exactos) para poder ejecutar los
escenarios de `specs/001-reserva-cita-online/quickstart.md` sin pasos manuales.
