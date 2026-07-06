#language: es
Característica: Reserva de cita en línea 24/7
  Como paciente
  quiero reservar una cita médica en línea en cualquier momento del día
  para no depender de llamar durante mi horario de almuerzo

  Escenario: Reserva exitosa sobre una franja disponible
    Dado que el paciente accede al sistema fuera del horario de atención telefónica
    Cuando elige un médico, una fecha y una franja horaria disponibles y confirma la reserva
    Entonces la cita queda registrada
    Y el paciente recibe una confirmación por WhatsApp

  Escenario: Intento de reserva sobre una franja ya ocupada
    Dado que un paciente ya reservó una franja horaria disponible
    Cuando otro paciente intenta confirmar la misma franja horaria
    Entonces el sistema la muestra como no disponible
    Y el paciente es invitado a elegir otra franja
