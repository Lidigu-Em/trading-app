INSERT INTO stocks (symbol, company_name, initial_price, exchange, currency, active)
VALUES
    ('AAPL', 'Apple Inc.', 195.50, 'NASDAQ', 'USD', TRUE),
    ('MSFT', 'Microsoft Corporation', 420.75, 'NASDAQ', 'USD', TRUE),
    ('GOOGL', 'Alphabet Inc.', 175.20, 'NASDAQ', 'USD', TRUE),
    ('AMZN', 'Amazon.com Inc.', 185.30, 'NASDAQ', 'USD', TRUE),
    ('TSLA', 'Tesla Inc.', 250.00, 'NASDAQ', 'USD', TRUE),
    ('NVDA', 'NVIDIA Corporation', 135.80, 'NASDAQ', 'USD', TRUE),
    ('META', 'Meta Platforms Inc.', 590.40, 'NASDAQ', 'USD', TRUE),
    ('NFLX', 'Netflix Inc.', 720.15, 'NASDAQ', 'USD', TRUE)
ON CONFLICT (symbol) DO NOTHING;
