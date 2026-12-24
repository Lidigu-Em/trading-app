CREATE TABLE IF NOT EXISTS stocks (
    symbol VARCHAR(255) PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    initial_prize NUMERIC(15, 2) NOT NULL,
    exchange VARCHAR(255) NOT NULL,
    currency VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);
