# Right set: Interactive clear deletion mark predefined data

The right "Interactive clear deletion mark predefined data" should not be set in any role,
including **FullAccess** and **SystemAdministrator** (except for separate justified cases).

Clearing the deletion mark of a predefined item bypassing the configuration code breaks the application logic:
the code relies on predefined items to exist and accesses them by name.

The check inspects all roles of the configuration and reports every case when the right
"Interactive clear deletion mark predefined data" is set for any metadata object.

## Noncompliant Code Example

The right "Interactive clear deletion mark predefined data" is set in a role (for example, **Accountant**)
for a metadata object.

## Compliant Solution

The right "Interactive clear deletion mark predefined data" is not set in any role of the configuration
for any metadata object.

## See

- [Standard roles, p. 5](https://its.1c.ru/db/v8std#content:488:hdoc:5)

