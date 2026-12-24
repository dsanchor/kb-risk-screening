# Relaciones técnicas del repositorio

## 1. Identidad y procedencia

| Campo | Valor |
|-------|-------|
| Versión del contrato | `2.0` |
| ID estable del documento | `github:dsanchor/kb-risk-screening:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-risk-screening` |
| URL del repositorio | https://github.com/dsanchor/kb-risk-screening |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit de código analizado | `0b54c17f942b1b1d6d6251bdfca1273897c5ff02` |
| Fecha de extracción | 2026-12-24 |

Relationship count: 3

## 2. Relaciones con evidencia directa

Cada bloque es una relación directa y autocontenida. Las rutas son relativas al repositorio y los números de línea corresponden al commit indicado en cada bloque.

### R1 · `expone`

- **Origen**: `Componente` `github:dsanchor/kb-risk-screening:componente:risk-screening` (aplicación Spring Boot ejecutable, `artifactId` Maven; clase de arranque `com.example.bank.risk.RiskApplication`)
- **Destino**: `Interfaz` `github:dsanchor/kb-risk-screening:interfaz:rest-api-v1-screenings` (API REST entrante `/api/v1/screenings`)
- **Protocolo observado**: HTTP. `POST /api/v1/screenings` y `GET /api/v1/screenings/{id}`
- **Evidencia**: `src/main/java/com/example/bank/risk/RiskApplication.java:6-8`; `src/main/java/com/example/bank/risk/api/ScreeningController.java:19-20, 28-31, 32-33`
- **Símbolos**: `ScreeningController.screen`, `ScreeningController.get`
- **Repositorio / commit**: `dsanchor/kb-risk-screening` @ `0b54c17f942b1b1d6d6251bdfca1273897c5ff02`

### R2 · `invoca`

- **Origen**: `Componente` `github:dsanchor/kb-risk-screening:componente:risk-screening` (aplicación Spring Boot ejecutable, `artifactId` Maven; clase de arranque `com.example.bank.risk.RiskApplication`)
- **Destino**: `Interfaz` `github:dsanchor/kb-risk-screening:interfaz:rest-api-v1-customers-by-id` (API REST saliente `GET /api/v1/customers/{id}`; URL base configurable mediante la propiedad `bank.services.customer-url`)
- **Protocolo observado**: HTTP `GET /api/v1/customers/{id}`; el cuerpo de respuesta se mapea al registro `CustomerProfile`
- **Evidencia**: `src/main/java/com/example/bank/risk/client/CustomerClient.java:16, 22-23`; `src/main/java/com/example/bank/risk/service/ScreeningService.java:35`
- **Símbolos**: `CustomerClient.get`, invocado desde `ScreeningService.screen`
- **Repositorio / commit**: `dsanchor/kb-risk-screening` @ `0b54c17f942b1b1d6d6251bdfca1273897c5ff02`

### R3 · `usaAlmacen`

- **Origen**: `Componente` `github:dsanchor/kb-risk-screening:componente:risk-screening` (aplicación Spring Boot ejecutable, `artifactId` Maven; clase de arranque `com.example.bank.risk.RiskApplication`)
- **Destino**: `AlmacenDatos` `github:dsanchor/kb-risk-screening:almacendatos:transfer_screenings` (tabla `transfer_screenings`, mapeada por la entidad JPA `Screening`)
- **Dirección observada**: lectura (`findById`, líneas 24 y 45) y escritura (`save`, línea 40)
- **Evidencia**: `src/main/java/com/example/bank/risk/service/ScreeningService.java:24, 40, 45`; `src/main/java/com/example/bank/risk/repository/ScreeningRepository.java:6`; `src/main/java/com/example/bank/risk/domain/Screening.java:12-14`
- **Símbolos**: `ScreeningService.screen`, `ScreeningService.get`
- **Repositorio / commit**: `dsanchor/kb-risk-screening` @ `0b54c17f942b1b1d6d6251bdfca1273897c5ff02`

