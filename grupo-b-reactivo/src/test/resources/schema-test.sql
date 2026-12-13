CREATE TABLE IF NOT EXISTS transactions (
    id UUID PRIMARY KEY,
    external_reference VARCHAR(64) NOT NULL UNIQUE,
    source_account VARCHAR(32) NOT NULL,
    target_account VARCHAR(32) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    origin_architecture VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
