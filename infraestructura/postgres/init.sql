CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS transacciones (
    id UUID PRIMARY KEY,
    referencia_externa VARCHAR(64) NOT NULL UNIQUE,
    cuenta_origen VARCHAR(32) NOT NULL,
    cuenta_destino VARCHAR(32) NOT NULL,
    monto NUMERIC(15, 2) NOT NULL CHECK (monto > 0),
    moneda VARCHAR(3) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    arquitectura_origen VARCHAR(20) NOT NULL,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_transacciones_referencia ON transacciones(referencia_externa);
CREATE INDEX IF NOT EXISTS idx_transacciones_arquitectura ON transacciones(arquitectura_origen);
CREATE INDEX IF NOT EXISTS idx_transacciones_estado ON transacciones(estado);
