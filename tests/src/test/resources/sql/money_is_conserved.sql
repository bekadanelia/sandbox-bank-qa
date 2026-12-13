-- Reconciliation of the whole bank: deposits come out of the bank's own cash account,
-- so all balances in one currency add up to zero. Money is never created or lost.
SELECT currency, sum(balance) AS difference
FROM accounts
GROUP BY currency
HAVING sum(balance) <> 0
