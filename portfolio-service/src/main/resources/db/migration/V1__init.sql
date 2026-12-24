CREATE TABLE IF NOT EXISTS holdings (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    symbol VARCHAR(255) NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    quantity NUMERIC(38, 2),
    average_buy_price NUMERIC(15, 2),
    total_invested NUMERIC(15, 2),
    updated_at TIMESTAMP(6),
    CONSTRAINT uk_holdings_user_symbol UNIQUE (user_id, symbol)
);
