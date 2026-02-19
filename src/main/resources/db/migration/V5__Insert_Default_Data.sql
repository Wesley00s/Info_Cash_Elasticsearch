INSERT INTO authors (id, name, specialty)
VALUES (1, 'System Administrator', 'Financial Markets')
ON CONFLICT (id) DO NOTHING;

INSERT INTO categories (id, name)
VALUES (1, 'Stocks')
ON CONFLICT (id) DO NOTHING;

INSERT INTO assets (id, ticker, company_name)
VALUES (1, 'VALE3', 'Vale S.A.')
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('authors', 'id'), (SELECT MAX(id) FROM authors));
SELECT setval(pg_get_serial_sequence('categories', 'id'), (SELECT MAX(id) FROM categories));
SELECT setval(pg_get_serial_sequence('assets', 'id'), (SELECT MAX(id) FROM assets));