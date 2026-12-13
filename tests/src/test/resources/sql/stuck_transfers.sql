-- Stuck transactions: a transfer is decided in the same database transaction that creates it,
-- so a saved transfer must never stay PENDING.
SELECT id, kind, created_at
FROM transfers
WHERE status = 'PENDING'
