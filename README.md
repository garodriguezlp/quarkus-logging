# Quarkus Logging POC (JBang)

This POC shows how to control Quarkus logging dynamically with a verbose flag in a single-file JBang app. The CLI toggles log levels at runtime to reveal REST client traffic without enabling noisy logs by default.

## What this demonstrates

- Quarkus + JBang single-file app.
- REST client logging enabled but gated by a runtime verbose flag.
- Dynamic log level changes for specific categories.
- Clear separation between normal info logs and verbose debug logs.

## How to run

Requirements: JBang and Java 17+

Run with default (non-verbose) logging:

```bash
jbang QLogging.java 1
```

Run with verbose logging:

```bash
jbang QLogging.java --verbose 1
```

You can override Quarkus version:

```bash
jbang -Dquarkus.version=3.15.1 QLogging.java --verbose 1
```

## How the logging approach works

1. Configure Quarkus logging defaults in the JBang file headers.
2. Keep global level conservative (WARN) while enabling console TRACE.
3. Use category log levels to control noise.
4. On `--verbose`, call a method that raises log levels for the categories you care about.

Key sections in QLogging.java:

- Quarkus logging config (JBang header): sets global and console defaults.
- `setLoggingLevel(Level level)`: updates selected logger categories at runtime.
- Verbose flag: triggers dynamic log level changes.

## Replicate this approach in other JBang Quarkus apps

1. Add Quarkus dependencies in the JBang header:

```text
//DEPS io.quarkus:quarkus-bom:${quarkus.version:3.15.1}@pom
//DEPS io.quarkus:quarkus-picocli
//DEPS io.quarkus:quarkus-rest-client-reactive
//DEPS io.quarkus:quarkus-rest-client-reactive-jackson
```

2. Add Quarkus logging config in the JBang header:

```text
//Q:CONFIG quarkus.log.level=WARN
//Q:CONFIG quarkus.log.min-level=TRACE
//Q:CONFIG quarkus.log.console.level=TRACE
//Q:CONFIG quarkus.log.console.format=%d{HH:mm:ss.SSS} %-5p [%c{1.}] (%t) %m%n
```

3. Configure REST client logging and URL:

```text
//Q:CONFIG quarkus.rest-client."jsonplaceholder".url=https://jsonplaceholder.typicode.com
//Q:CONFIG quarkus.rest-client.logging.scope=all
//Q:CONFIG quarkus.rest-client.logging.body-limit=5000
```

4. Implement a verbose flag and dynamic log level update:

- Parse a `--verbose` option with Picocli.
- Set log level to `Level.FINE` (or `Level.FINEST`) when verbose is true.
- Limit the categories you turn up to reduce noise.

Example categories:

- `dev.gustavo.qlogging`
- `org.jboss.resteasy.reactive.client.logging`

## Lessons learned

- Keep default logging quiet and elevate only when needed.
- Dynamic category log levels are more precise than global log levels.
- REST client logging is useful but can be noisy without gating.
- Use clear log prefixes (Command/Service) for quick traceability.
- JBang headers are a convenient place to keep minimal Quarkus config for POCs.
