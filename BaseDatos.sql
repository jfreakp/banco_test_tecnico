-- ============================================================
-- BaseDatos.sql — Sistema Bancario
-- Compatible con PostgreSQL 16+
-- ============================================================

-- ── Schema ───────────────────────────────────────────────────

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
    tipo_cuenta   VARCHAR(20)    NOT NULL,   -- AHORRO | CORRIENTE
    saldo_inicial NUMERIC(18, 2) NOT NULL DEFAULT 0,
    saldo_actual  NUMERIC(18, 2) NOT NULL DEFAULT 0,
    estado        BOOLEAN        NOT NULL DEFAULT TRUE,
    cliente_id    VARCHAR(40)    NOT NULL REFERENCES cliente(cliente_id) ON DELETE RESTRICT,
    version       BIGINT         NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS movimiento (
    id              BIGSERIAL      PRIMARY KEY,
    fecha           TIMESTAMPTZ    NOT NULL DEFAULT now(),
    tipo_movimiento VARCHAR(20)    NOT NULL,   -- DEPOSITO | RETIRO
    valor           NUMERIC(18, 2) NOT NULL,   -- positivo=crédito, negativo=débito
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

-- ── Datos de prueba ──────────────────────────────────────────

INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
VALUES
    ('José Lema',       'Masculino', 35, '1234567890', 'Otavalo sn y principal',      '098254785'),
    ('Marianela Monge', 'Femenino',  30, '0987654321', 'Amazonas y NNUU',             '097548965'),
    ('Juan Osorio',     'Masculino', 28, '1122334455', '13 de junio y Equinoccial',   '098874587')
ON CONFLICT DO NOTHING;

INSERT INTO cliente (persona_id, cliente_id, contrasena, estado)
SELECT p.id, 'CLI001', '1234', true FROM persona p WHERE p.identificacion = '1234567890'
ON CONFLICT DO NOTHING;

INSERT INTO cliente (persona_id, cliente_id, contrasena, estado)
SELECT p.id, 'CLI002', '5678', true FROM persona p WHERE p.identificacion = '0987654321'
ON CONFLICT DO NOTHING;

INSERT INTO cliente (persona_id, cliente_id, contrasena, estado)
SELECT p.id, 'CLI003', '1245', true FROM persona p WHERE p.identificacion = '1122334455'
ON CONFLICT DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id)
VALUES
    ('478758', 'AHORRO',    2000.00, 2000.00, true, 'CLI001'),
    ('225487', 'CORRIENTE',  100.00,  100.00, true, 'CLI002'),
    ('495878', 'AHORRO',       0.00,    0.00, true, 'CLI002'),
    ('496825', 'AHORRO',     540.00,  540.00, true, 'CLI003'),
    ('585545', 'CORRIENTE', 1000.00, 1000.00, true, 'CLI001')
ON CONFLICT DO NOTHING;
