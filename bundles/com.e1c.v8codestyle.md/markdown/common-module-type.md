# Common module has incorrect type

Common module properties - execution context (Server, Client (managed application), Client (ordinary
application), External connection), as well as the "Server call", "Global", "Privileged" flags and the
return values reuse mode - must match one of the standard common module types: server, server call,
client, client-server and their variants (cached, global, privileged).

A non-standard combination of flags makes the module unavailable where it is expected, or executable
where it must not run. The check picks the type closest to the module name and reports which settings differ.

## Noncompliant Code Example

The `ОбщегоНазначенияКлиентСервер` common module with the "Server call" flag set: this flag must be
cleared for a client-server module.

## Compliant Solution

The `ОбщегоНазначенияКлиентСервер` common module with the context: Server, External connection,
Client (managed application), Client (ordinary application) - without the "Server call" flag.

## See

- [Common module creation rules, p. 1.2](https://its.1c.ru/db/v8std#content:469:hdoc:1.2)

