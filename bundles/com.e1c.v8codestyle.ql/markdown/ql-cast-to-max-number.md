# Query cast to max number

Do not cast values to the maximum possible number like `CAST(... AS NUMBER(31, N))`: the maximum length
and precision of a number differ between the supported DBMS, so such a query may behave differently
and even fail on some of them. Specify the minimal sufficient length and precision.

The check inspects cast expressions with an explicitly specified length and reports when the length exceeds
the "Maximum cast number length" setting (31 by default). Precision is checked when the
"Maximum cast number precision" setting is not -1 (-1 by default, precision is not checked).

## Noncompliant Code Example

```bsl
SELECT
    CAST(Goods.Quantity AS NUMBER(38, 10)) AS Quantity
FROM
    Document.GoodsReceipt.Goods AS Goods
```

## Compliant Solution

```bsl
SELECT
    CAST(Goods.Quantity AS NUMBER(15, 3)) AS Quantity
FROM
    Document.GoodsReceipt.Goods AS Goods
```

## See

- [General configuration requirements, p. 1.2](https://its.1c.ru/db/v8std#content:467:hdoc:1.2)

