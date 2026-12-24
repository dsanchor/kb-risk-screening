# Integraciones externas

Código analizado: `d226035b9bfaae3d2c8a6c6a25d15f5a3f88e8e2`.

## 1) Inventario de integraciones

| Sistema | Tipo | Finalidad | Modelo de autenticación | Criticidad | Evidencia |
|---------|------|-----------|-------------------------|------------|-----------|
| Servicio de clientes (`bank.services.customer-url`) | API REST saliente (HTTP) | Obtener estado, KYC y nivel de riesgo del cliente. `GET /api/v1/customers/{id}`. El campo `countryCode` se recibe pero no se usa | Ninguno en el código: no se envían cabeceras de autenticación. [TODO] confirmar con el servicio real | Alta: sin su respuesta no hay decisión (503) | `CustomerClient.java:13, 16, 22-23`; `ScreeningService.java:35-38`; `application.properties:6` |
| Base de datos H2 | Base de datos embebida en fichero (`runtime`) | Persistir las decisiones en `transfer_screenings` | `application.properties` no define usuario ni contraseña del datasource | [ASK USER] criticidad de negocio. En código, cada decisión se persiste | `pom.xml:10`; `application.properties:3`; `Screening.java:13`; `ScreeningService.java:40` |
| API REST entrante | Entrada HTTP | Exponer `/api/v1/screenings` | Ninguno en el código | [ASK USER] criticidad de negocio | `ScreeningController.java:19-20, 28-33` |

Integraciones de CI (no forman parte del runtime de la aplicación):

- Publicación de documentación en Azure Blob con OIDC: `azure/login@v2` (`publish-codebase-docs.yml:44`) con `id-token: write` (`publish-codebase-docs.yml:14`). Las subidas usan `az storage blob upload` (`publish-codebase-docs.yml:81, 132`). Los nombres de cuenta se leen de variables de repositorio (`publish-codebase-docs.yml:32-33, 52`); sus valores no están en el repositorio: [TODO].
- Skills de generación descargados a SHA fijados (`.github/workflows/generate-codebase-knowledge.md:12, 14`).

## 2) Almacenes de datos

| Almacén | Rol | Capa de acceso | Riesgo clave | Evidencia |
|---------|-----|----------------|--------------|-----------|
| Tabla `transfer_screenings` (H2) | Almacén de decisiones de cribado | `ScreeningRepository` (Spring Data JPA) | Esquema sin migraciones versionadas en el repositorio (no hay Flyway ni Liquibase en `pom.xml`). `ddl-auto=update` lo genera Hibernate en ejecución | `ScreeningRepository.java:6`; `Screening.java:13`; `application.properties:4` |

Entidad persistida: `Screening` en la tabla `transfer_screenings`. Clave primaria `transferId` (longitud máxima 40). Importe con precisión 19 y escala 2 (`Screening.java:13-18`).

## 3) Secretos y credenciales

- Fuentes de credenciales: ninguna observada en `src/` ni en `pom.xml`. Búsquedas de `password`, `secret`, `apikey`, `api_key` y `token` sin resultados.
- Lectura de configuración: solo `bank.services.customer-url`, vía `@Value` (`CustomerClient.java:16`).
- `src/main/resources/application.properties` define `bank.services.customer-url=http://localhost:8101` (`application.properties:6`): valor local con esquema HTTP. No contiene claves de credenciales. El mecanismo de sobrescritura en despliegue es [TODO].
- Rotación y ciclo de vida: [TODO] no aplica en el código observado.

## 4) Fiabilidad y comportamiento ante fallos

- Reintentos: ninguno. Búsquedas de `Retry` y `retry` en `src/` sin resultados.
- Timeouts del cliente de clientes: conexión 2 s y lectura 3 s (`CustomerClient.java:17-18`). No hay timeouts configurados explícitamente para la base de datos en el código.
- Circuit breaker o fallback: ninguno. Un fallo se traduce en 503 (`ScreeningService.java:35-38`).
- Validación de la respuesta: si faltan `id`, `status`, `kycStatus` o `riskLevel`, se lanza `RestClientException` (`CustomerClient.java:24-26`). `countryCode` no se valida.

## 5) Observabilidad de las integraciones

- Logging alrededor de llamadas externas: no. No hay logging en `src/`.
- Métricas y trazas: no. No hay Actuator ni Micrometer en `pom.xml`.
- Lagunas de visibilidad: no hay registro de fallos del servicio de clientes ni de decisiones tomadas. No hay métricas de latencia.

## 6) Evidencia

- `src/main/java/com/example/bank/risk/client/CustomerClient.java`
- `src/main/java/com/example/bank/risk/service/ScreeningService.java`
- `src/main/java/com/example/bank/risk/domain/Screening.java`
- `src/main/java/com/example/bank/risk/repository/ScreeningRepository.java`
- `src/main/resources/application.properties` (claves verificadas en las líneas 1-6)
- `pom.xml`
- `.github/workflows/publish-codebase-docs.yml`
- `.github/workflows/generate-codebase-knowledge.md`
