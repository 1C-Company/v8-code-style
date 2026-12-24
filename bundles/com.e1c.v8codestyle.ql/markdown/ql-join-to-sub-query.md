# Query join with sub query

Do not join tables with nested queries: the DBMS cannot easily estimate the size of such a dataset,
so the optimizer may choose a poor join plan. As a result the query runs slowly and unstably, and the speed
differs between DBMS.

Such a query should be rewritten using temporary tables. The exception is a nested query that returns
few records.

The check reports every join whose source is a nested query, no matter on which side of the join it is.

## Noncompliant Code Example

```bsl
SELECT
    Sales.Ref AS Ref
FROM
    Document.GoodsAndServicesSales AS Sales
    LEFT JOIN (
        SELECT
            Limits.Company AS Company,
            SUM(Limits.Amount) AS Amount
        FROM
            InformationRegister.Limits AS Limits
        GROUP BY
            Limits.Company
    ) AS Limits
    ON Sales.Company = Limits.Company
```

## Compliant Solution

```bsl
SELECT
    Limits.Company AS Company,
    SUM(Limits.Amount) AS Amount
PUT TempLimits
FROM
    InformationRegister.Limits AS Limits
GROUP BY
    Limits.Company
;

////////////////////////////////////////////////////////////////////////////////
// Join the data with the temporary table

SELECT
    Sales.Ref AS Ref
FROM
    Document.GoodsAndServicesSales AS Sales
    LEFT JOIN TempLimits AS Limits
    ON Sales.Company = Limits.Company
```

## See

- [Restrictions on joins with nested queries and virtual tables](https://its.1c.ru/db/v8std#content:655:hdoc:1.1)
- [Using temporary tables](https://its.1c.ru/db/v8std#content:777:hdoc)

