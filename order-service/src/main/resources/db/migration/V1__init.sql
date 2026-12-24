CREATE TABLE IF NOT EXISTS orders (
    id VARCHAR(255) PRIMARY KEY,
    userid VARCHAR(255) NOT NULL,
    symbol VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL,
    price NUMERIC(15, 2) NOT NULL,
    total_amount NUMERIC(15, 2) NOT NULL,
    failure_reason VARCHAR(255),
    created_at TIMESTAMP(6),
    executed_at TIMESTAMP(6)
);

CREATE INDEX IF NOT EXISTS idx_orders_userid ON orders (userid);
CREATE INDEX IF NOT EXISTS idx_orders_symbol ON orders (symbol);
