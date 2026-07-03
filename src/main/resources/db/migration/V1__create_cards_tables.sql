-- Tabla principal de tarjetas
CREATE TABLE cards (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    pan_encrypted    TEXT         NOT NULL,
    last4            VARCHAR(4)      NOT NULL,
    expiration_month INTEGER NOT NULL CHECK (expiration_month BETWEEN 1 AND 12),
    expiration_year  INTEGER NOT NULL,
    cardholder_name  VARCHAR(100) NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Índices para búsquedas frecuentes
CREATE INDEX idx_cards_last4      ON cards(last4);
CREATE INDEX idx_cards_created_at ON cards(created_at);

-- Tabla para registrar claves de idempotencia
-- Evita crear tarjetas duplicadas en caso de reintentos
CREATE TABLE idempotency_records (
    idempotency_key VARCHAR(255) PRIMARY KEY,
    card_id         UUID         NOT NULL REFERENCES cards(id),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);