# Role Right has RLS

Full-access roles - **FullAccess** and **SystemAdministrator** - grant unrestricted access to data,
so record-level access restrictions (RLS) should not be set for them: such conditions do not restrict
these roles, but they complicate rights maintenance and mislead the administrator.

The check inspects all RLS conditions in roles whose names match the "Role name pattern" setting
(`ПолныеПрава|АдминистраторСистемы|FullAccess|SystemAdministrator` by default).
Objects whose names match the "Excluded object name pattern" setting are skipped.

## Noncompliant Code Example

An RLS condition, for example `WHERE Contractors.DeletionMark = FALSE`, is set for the "Read" right
of the `Catalog.Contractors` object in the **FullAccess** role.

## Compliant Solution

No RLS conditions are set in the **FullAccess** and **SystemAdministrator** roles.

## See

- [Standard roles](https://its.1c.ru/db/v8std#content:488:hdoc)
