-- ============================================================
-- V2: Datos de prueba
-- ============================================================

-- Personas / Clientes
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
VALUES
    ('José Lema',      'Masculino', 35, '1234567890', 'Otavalo sn y principal', '098254785'),
    ('Marianela Monge','Femenino',  30, '0987654321', 'Amazonas y NNUU',        '097548965'),
    ('Juan Osorio',    'Masculino', 28, '1122334455', '13 de junio y Equinoccial', '098874587')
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

-- Cuentas
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id)
VALUES
    ('478758',  'AHORRO',    2000.00, 2000.00, true, 'CLI001'),
    ('225487',  'CORRIENTE', 100.00,  100.00,  true, 'CLI002'),
    ('495878',  'AHORRO',    0.00,    0.00,    true, 'CLI002'),
    ('496825',  'AHORRO',    540.00,  540.00,  true, 'CLI003'),
    ('585545',  'CORRIENTE', 1000.00, 1000.00, true, 'CLI001')
ON CONFLICT DO NOTHING;
