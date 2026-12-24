# Relaciones técnicas del repositorio

## 1. Identidad y procedencia

| Campo | Valor |
|-------|-------|
| Versión del contrato | `3.0` |
| ID estable del documento | `github:dsanchor/kb-risk-screening:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-risk-screening` |
| URL del repositorio | https://github.com/dsanchor/kb-risk-screening |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit de código analizado | `d226035b9bfaae3d2c8a6c6a25d15f5a3f88e8e2` |
| Fecha de extracción | 2026-12-24 |

Relationship count: 3

## Relaciones con evidencia directa

Las rutas son relativas al repositorio. Los números de línea corresponden al commit indicado en la sección de identidad.

### Componente y API REST entrante

Risk Screening (`github:dsanchor/kb-risk-screening:componente:risk-screening`) es una aplicación Spring Boot ejecutable, con clase de arranque `com.example.bank.risk.RiskApplication`.

Risk Screening expone la API REST de screenings (`github:dsanchor/kb-risk-screening:interfaz:rest-api-v1-screenings`), con los endpoints `POST /api/v1/screenings` y `GET /api/v1/screenings/{id}`.

Evidencia: `src/main/java/com/example/bank/risk/RiskApplication.java:6-8`; `src/main/java/com/example/bank/risk/api/ScreeningController.java:19-20, 28-31, 32-33`; símbolos `ScreeningController.screen` y `ScreeningController.get`.

### Llamada saliente a `GET /api/v1/customers/{id}`

Risk Screening (`github:dsanchor/kb-risk-screening:componente:risk-screening`) invoca mediante una petición HTTP `GET /api/v1/customers/{id}` la interfaz `github:dsanchor/kb-risk-screening:interfaz:rest-api-v1-customers-by-id`. La URL base de esa interfaz se toma de la propiedad `bank.services.customer-url`, y el cuerpo de la respuesta se mapea al registro `CustomerProfile`.

Evidencia: `src/main/java/com/example/bank/risk/client/CustomerClient.java:16, 22-23`; invocación desde `src/main/java/com/example/bank/risk/service/ScreeningService.java:35`; símbolo `CustomerClient.get`.

### Almacén de decisiones de cribado

Risk Screening (`github:dsanchor/kb-risk-screening:componente:risk-screening`) usa el almacén `github:dsanchor/kb-risk-screening:almacendatos:transfer_screenings`, la tabla `transfer_screenings`, mapeada por la entidad JPA `Screening` con `transferId` como clave primaria. La base de datos es H2 en fichero (`jdbc:h2:file:./data/risk-screening`).

Dirección observada: el servicio lee el almacén con `findById` (`ScreeningService.java:24, 45`) y escribe con `save` (`ScreeningService.java:40`).

Evidencia: `src/main/java/com/example/bank/risk/service/ScreeningService.java:24, 40, 45`; `src/main/java/com/example/bank/risk/repository/ScreeningRepository.java:6`; `src/main/java/com/example/bank/risk/domain/Screening.java:12-16`; `src/main/resources/application.properties:3`; símbolos `ScreeningService.screen` y `ScreeningService.get`.

