# karii Voi API starter

A separate Kotlin/Ktor server module. It currently exposes only `GET /health` and includes an initial PostgreSQL migration. It is intentionally not wired to the Android client yet.

Run locally with JDK 17 and Gradle 8.11.1:

```bash
gradle run
```

Then check `http://localhost:8080/health`.

Before exposing this service publicly, add database connectivity, migrations runner, request validation, rate limiting, structured logging, authentication with a vetted password hashing library, secure refresh-token rotation, TLS termination, authorization checks, monitoring, and integration tests. Never store raw passwords or place server secrets in the APK.
