CREATE TABLE IF NOT EXISTS medico (
    id UUID NOT NULL PRIMARY KEY,
    especialidad VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS paciente (
    id UUID NOT NULL PRIMARY KEY,
    numero_whatsapp VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS franja_horaria (
    id UUID NOT NULL PRIMARY KEY,
    medico_id UUID NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado VARCHAR(20) NOT NULL,
    CONSTRAINT fk_franja_medico FOREIGN KEY (medico_id) REFERENCES medico (id),
    CONSTRAINT uk_franja_medico_fecha_hora UNIQUE (medico_id, fecha, hora_inicio)
);

CREATE TABLE IF NOT EXISTS cita (
    id UUID NOT NULL PRIMARY KEY,
    paciente_id UUID NOT NULL,
    franja_horaria_id UUID NOT NULL,
    estado VARCHAR(20) NOT NULL,
    creada_en TIMESTAMP NOT NULL,
    CONSTRAINT fk_cita_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id),
    CONSTRAINT fk_cita_franja FOREIGN KEY (franja_horaria_id) REFERENCES franja_horaria (id),
    CONSTRAINT uk_cita_franja UNIQUE (franja_horaria_id)
);
