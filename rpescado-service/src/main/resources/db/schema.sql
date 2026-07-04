-- Schema: recepción materia prima — US-01
-- Alineado con data-model.md (DescargaCamion, RegistroPesoCaja)

CREATE TABLE IF NOT EXISTS descarga_camion (
    id                  UUID         PRIMARY KEY,
    identificador_camion VARCHAR(50) NOT NULL,
    fecha_inicio        TIMESTAMP    NOT NULL,
    turno               VARCHAR(10)  NOT NULL,
    estado              VARCHAR(15)  NOT NULL,
    operador_inicio     VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS registro_peso_caja (
    id              UUID          PRIMARY KEY,
    descarga_id     UUID          NOT NULL,
    numero_caja     INTEGER       NOT NULL,
    peso_kg         DECIMAL(8, 2) NOT NULL,
    fecha_registro  TIMESTAMP     NOT NULL,
    turno           VARCHAR(10)   NOT NULL,
    operador_id     VARCHAR(100)  NOT NULL,
    CONSTRAINT fk_registro_descarga
        FOREIGN KEY (descarga_id) REFERENCES descarga_camion (id),
    CONSTRAINT uk_descarga_numero_caja
        UNIQUE (descarga_id, numero_caja)
);

CREATE INDEX IF NOT EXISTS idx_registro_descarga_id ON registro_peso_caja (descarga_id);
