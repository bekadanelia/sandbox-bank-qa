-- Duplicates: two customers with the same email, ignoring upper and lower case.
SELECT lower(email) AS email, count(*) AS customers
FROM customers
GROUP BY lower(email)
HAVING count(*) > 1
