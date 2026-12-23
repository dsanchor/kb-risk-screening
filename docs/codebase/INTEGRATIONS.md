# Integraciones externas

## 1) Inventario de integraciones

| Sistema | Tipo | Finalidad | Modelo de autenticación | Criticidad | Evidencia |
|---------|------|-----------|-------------------------|------------|-----------|
| Servicio de clientes (`bank.services.customer-url`) | API REST saliente (HTTP) | Obtener estado, KYC, nivel de riesgo y país del cliente. Endpoint `GET /api/v1/customers/{id}` | Ninguno en el código: no se envían cabeceras de autenticación. [TODO] confirmar con el servicio real | Alta: sin su respuesta no hay decisión (503) | CustomerClient.java:16, 22-23; ScreeningService.java:35-38; application.properties:6 |
| Base de datos H2 en fichero | Base de datos embebida | Persistir las decisiones en `transfer_screenings` | Sin credenciales configuradas (`spring.datasource.url` sin usuario ni contraseña) | Alta para la trazabilidad de decisiones | application.properties:3; pom.xml:10; Screening.java:13 |
| API REST entrante | Entrada HTTP | Exponer `/api/v1/screenings` | Ninguno en el código | Alta | ScreeningController.java:20, 28-33 |

## 2) Almacenes de datos

| Almacén | Rol | Capa de acceso | Riesgo clave | Evidencia |
|---------|-----|----------------|--------------|-----------|
| H2 en fichero `./data/risk-screening` | Almacén de decisiones de cribado | `ScreeningRepository` (Spring Data JPA) | Esquema gestionado por `ddl-auto=update`, sin migraciones versionadas. El fichero es relativo al directorio de ejecución | application.properties:3-4; ScreeningRepository.java:6 |

Entidad persistida: `Screening` en la tabla `transfer_screenings`. Clave primaria `transferId` (máximo 40 caracteres). Importe con precisión 19 y escala 2 (Screening.java:13-19).

## 3) Secretos y credenciales

- Fuentes de credenciales: ninguna. El repositorio no contiene credenciales. La búsqueda de `password`, `secret`, `apikey`, `api_key` y `token` en `src/` y `pom.xml` no devolvió resultados.
- Lectura de configuración: solo `bank.services.customer-url`, vía `@Value` (CustomerClient.java:16).
- Comprobación de hardcoding: `application.properties:6` contiene una URL local por defecto (`http://localhost:8101`) en HTTP, sin TLS.
- Rotación y ciclo de vida: [TODO] no aplica en el código.

## 4) Fiabilidad y comportamiento ante fallos

- Reintentos: ninguno. Búsqueda de `Retry` y `retry` sin resultados.
- Timeouts: conexión 2 s y lectura 3 s en `CustomerClient` (CustomerClient.java:17-18). No hay timeouts configurados para la base de datos.
- Circuit breaker o fallback: ninguno. Un fallo se traduce en 503 (ScreeningService.java:35-38).
- Validación de la respuesta: si faltan `id`, `status`, `kycStatus` o `riskLevel`, se lanza excepción (CustomerClient.java:24-27). `countryCode` no se valida.

## 5) Observabilidad de las integraciones

- Logging alrededor de llamadas externas: no. No hay logging en `src/`.
- Métricas y trazas: no. No hay Actuator ni Micrometer en pom.xml:6-12.
- Lagunas de visibilidad: no hay registro de llamadas fallidas al servicio de clientes ni de decisiones tomadas. Tampoco hay métricas de latencia.

## 6) Evidencia

- src/main/java/com/example/bank/risk/client/CustomerClient.java
- src/main/java/com/example/bank/risk/service/ScreeningService.java
- src/main/java/com/example/bank/risk/domain/Screening.java
- src/main/java/com/example/bank/risk/repository/ScreeningRepository.java
- src/main/resources/application.properties
- pom.xml
