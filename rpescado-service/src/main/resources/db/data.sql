-- Datos precargados para desarrollo y demos (perfil dev)
-- UUID fijo para validación rápida en quickstart.md

INSERT INTO descarga_camion (id, identificador_camion, fecha_inicio, turno, estado, operador_inicio)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    'CAM-DEMO-001',
    CURRENT_TIMESTAMP,
    'MANANA',
    'ACTIVA',
    'op.recepcion.01'
);

INSERT INTO registro_peso_caja (id, descarga_id, numero_caja, peso_kg, fecha_registro, turno, operador_id)
VALUES (
    '22222222-2222-2222-2222-222222222222',
    '11111111-1111-1111-1111-111111111111',
    1,
    18.50,
    CURRENT_TIMESTAMP,
    'MANANA',
    'op.recepcion.01'
);
