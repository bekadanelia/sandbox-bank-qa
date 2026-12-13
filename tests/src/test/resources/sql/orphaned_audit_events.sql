-- Orphans: audit events that point to a transfer, account or customer that does not exist.
-- The audit table has no foreign keys on purpose, so the database cannot stop this by itself.
SELECT a.id, a.event_type, a.entity_type, a.entity_id
FROM audit_events a
WHERE (a.entity_type = 'TRANSFER' AND NOT EXISTS (SELECT 1 FROM transfers t WHERE t.id = a.entity_id))
   OR (a.entity_type = 'ACCOUNT' AND NOT EXISTS (SELECT 1 FROM accounts x WHERE x.id = a.entity_id))
   OR (a.entity_type = 'CUSTOMER' AND NOT EXISTS (SELECT 1 FROM customers c WHERE c.id = a.entity_id))
