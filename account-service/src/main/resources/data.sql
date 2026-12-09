-- Seed two demo accounts on first startup.
-- ON DUPLICATE KEY UPDATE is a no-op so restarts don't reset balances.
INSERT INTO accounts (id, account_number, balance, owner_id)
VALUES
  (1, 'ACC-001', 10000.0000, 'alice'),
  (2, 'ACC-002',  5000.0000, 'alice')
ON DUPLICATE KEY UPDATE account_number = account_number;
