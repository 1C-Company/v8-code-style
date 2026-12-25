# Query string literal contains non CamelCase content

String constants in query texts must follow the variable naming rules: they should be written as a single
CamelCase word, without spaces and special symbols - for example, "CompleteDocumentCreation".
Such a literal needs no translation; if its value is displayed to the user, pass it as a parameter
and set it with NStr.

The check reports literals where letters are mixed with special symbols (spaces, punctuation marks, etc.).
Literals whose content matches the "Regular expression to skip literal content" setting are not checked.

## Noncompliant Code Example

```bsl
SELECT
    "Complete document creation" AS Recommendation
```

## Compliant Solution

```bsl
SELECT
    "CompleteDocumentCreation" AS Recommendation
```

## See

- [Queries, dynamic lists and DCS reports: localization requirements](https://its.1c.ru/db/v8std#content:762:hdoc:2)
- [Query text formatting](https://its.1c.ru/db/v8std#content:437:hdoc)

