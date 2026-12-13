-- Duplicates: the same transfer posted twice to the same account in the same direction.
SELECT transfer_id, account_id, direction, count(*) AS entries
FROM ledger_entries
GROUP BY transfer_id, account_id, direction
HAVING count(*) > 1
