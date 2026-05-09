-- ============================================================
-- V1: Schema inicial del sistema bancario
-- ============================================================

CREATE TABLE IF NOT EXISTS persona (
    id             BIGSERIAL    PRIMARY KEY,
    nombre         VARCHAR(120) NOT NULL,
    genero         VARCHAR(20),
    edad           INTEGER,
    identificacion VARCHAR(40)  UNIQUE,
    direccion      VARCHAR(200),
    telefono       VARCHAR(40)
);

CREATE TABLE IF NOT EXISTS cliente (
    persona_id  BIGINT       NOT NULL REFERENCES persona(id) ON DELETE CASCADE,
    cliente_id  VARCHAR(40)  NOT NULL UNIQUE,
    contrasena  VARCHAR(120) NOT NULL,
    estado      BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (persona_id)
);

CREATE TABLE IF NOT EXISTS cuenta (
    numero_cuenta VARCHAR(40)    PRIMARY KEY,
    tipo_cuenta   VARCHAR(20)    NOT NULL,
    saldo_inicial NUMERIC(18, 2) NOT NULL DEFAULT 0,
    saldo_actual  NUMERIC(18, 2) NOT NULL DEFAULT 0,
    estado        BOOLEAN        NOT NULL DEFAULT TRUE,
    cliente_id    VARCHAR(40)    NOT NULL REFERENCES cliente(cliente_id) ON DELETE RESTRICT,
    version       BIGINT         NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS movimiento (
    id              BIGSERIAL      PRIMARY KEY,
    fecha           TIMESTAMPTZ    NOT NULL DEFAULT now(),
    tipo_movimiento VARCHAR(20)    NOT NULL,
    valor           NUMERIC(18, 2) NOT NULL,
    saldo           NUMERIC(18, 2) NOT NULL,
    numero_cuenta   VARCHAR(40)    NOT NULL REFERENCES cuenta(numero_cuenta) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_mov_cuenta_fecha
    ON movimiento (numero_cuenta, fecha DESC);

CREATE TABLE IF NOT EXISTS idempotency_key (
    key             VARCHAR(80)  PRIMARY KEY,
    endpoint        VARCHAR(120) NOT NULL,
    request_hash    VARCHAR(64)  NOT NULL,
    response_status INTEGER      NOT NULL,
    response_body   TEXT         NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
