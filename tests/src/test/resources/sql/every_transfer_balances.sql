-- Double entry: inside one transfer, debits equal credits in every currency.
SELECT transfer_id,
       currency,
       sum(amount) FILTER (WHERE direction = 'DEBIT')  AS debits,
       sum(amount) FILTER (WHERE direction = 'CREDIT') AS credits
FROM ledger_entries
GROUP BY transfer_id, currency
HAVING coalesce(sum(amount) FILTER (WHERE direction = 'DEBIT'), 0)
    <> coalesce(sum(amount) FILTER (WHERE direction = 'CREDIT'), 0)
