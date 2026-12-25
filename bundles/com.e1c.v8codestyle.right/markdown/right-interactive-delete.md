# Right set: Interactive Delete

The right "Interactive Delete" should not be set in any role, including **FullAccess** and
**SystemAdministrator** (except for separate justified cases). Data must be deleted by the configuration code -
with rights checks and application-level validation - not directly from the user interface.

The check inspects all roles of the configuration and reports every case when the right
"Interactive Delete" is set for any metadata object.

## Noncompliant Code Example

The right "Interactive Delete" is set in a role (for example, **Accountant**) for a metadata object.

## Compliant Solution

The right "Interactive Delete" is not set in any role of the configuration for any metadata object.

## See

- [Standard roles, p. 5](https://its.1c.ru/db/v8std#content:488:hdoc:5)
