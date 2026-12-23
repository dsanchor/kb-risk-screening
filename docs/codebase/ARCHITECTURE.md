# Arquitectura

## 1) Estilo arquitectónico

- Estilo principal: en capas (controlador → servicio → repositorio/entidad), con un adaptador de cliente HTTP saliente.
- Justificación: los paquetes `api`, `service`, `repository`, `domain` y `client` reflejan esas capas. `ScreeningController` delega en `ScreeningService.screen` (ScreeningController.java:30) y el servicio recibe sus dependencias por constructor (ScreeningService.java:18-20).
- Restricciones que condicionan el diseño:
  1. El código no implementa autenticación ni autorización (ScreeningController.java:28-33; sin dependencia de seguridad en pom.xml:6-12).
  2. El esquema de base de datos lo gestiona Hibernate con `ddl-auto=update` (application.properties:4). No hay herramienta de migraciones en el POM.
  3. La decisión depende de una llamada síncrona a un servicio externo (CustomerClient.java:22-29).

## 2) Flujo del sistema

```text
POST /api/v1/screenings -> ScreeningController.screen (valida el DTO)
  -> ScreeningService.screen (transacción; idempotencia por transferId)
  -> CustomerClient.get (GET {customer-url}/api/v1/customers/{id})
  -> ScreeningPolicy.assess (reglas de decisión) -> ScreeningRepository.save -> H2 (transfer_screenings)
```

Pasos con evidencia:

1. Validación de entrada: `@Valid @RequestBody ScreeningRequest` con restricciones de `transferId`, `customerId`, `amount` y `currency` (ScreeningController.java:22-25, 29).
2. Idempotencia: `screenings.findById(transferId)`. Si existe con los mismos datos, devuelve la decisión previa. Si difiere, lanza 409 CONFLICT (ScreeningService.java:24-32).
3. Consulta remota: `customers.get(customerId)`. Si falla, lanza 503 SERVICE_UNAVAILABLE (ScreeningService.java:33-38; CustomerClient.java:23).
4. Decisión: `policy.assess` aplica reglas en orden (ScreeningPolicy.java:11-24).
5. Persistencia: `screenings.save(...)` escribe en la tabla `transfer_screenings` (ScreeningService.java:40; Screening.java:13).

Lectura: `GET /api/v1/screenings/{id}` llama a `ScreeningService.get`, que lanza 404 si no existe (ScreeningService.java:44-46).

## 3) Responsabilidades por capa

| Capa o módulo | Responsabilidad | Fuera de su responsabilidad | Evidencia |
|---------------|-----------------|-----------------------------|-----------|
| `api` | Exponer REST, validar entrada y delegar | Reglas de decisión, acceso directo a BD | ScreeningController.java:19-34 |
| `service` | Orquestar idempotencia, consulta remota, política y persistencia | Detalles HTTP del cliente, SQL | ScreeningService.java:13-47 |
| `service` (política) | Reglas de decisión sin estado ni dependencias | I/O | ScreeningPolicy.java:8-25 |
| `client` | Llamar al servicio de clientes con timeouts y validar la respuesta | Decisiones de riesgo | CustomerClient.java:11-29 |
| `repository` | Acceso a datos mediante Spring Data | Lógica de negocio | ScreeningRepository.java:6 |
| `domain` | Entidad persistida y enum `Decision` | Lógica (solo getters y constructor) | Screening.java:12-36 |

## 4) Patrones reutilizados

| Patrón | Dónde | Motivo observado |
|--------|-------|------------------|
| Inyección por constructor | ScreeningController.java:27; ScreeningService.java:18-20; CustomerClient.java:16 | Dependencias gestionadas por Spring |
| Repositorio | ScreeningRepository.java:6 | Spring Data JPA |
| Adaptador de cliente HTTP | CustomerClient.java:11-29 | Encapsula `RestClient`, timeouts y validación de la respuesta |
| Records como DTO y resultados | ScreeningController.java:22; CustomerClient.java:13; ScreeningPolicy.java:10 | Datos inmutables de transporte |
| Idempotencia por clave natural | ScreeningService.java:24-32; Screening.java:16 | `transferId` es la clave primaria |
| Transacciones declarativas | ScreeningService.java:22, 43 | `@Transactional` y `readOnly` en lectura |

## 5) Riesgos arquitectónicos conocidos

- La transacción abarca la llamada remota. `@Transactional` está sobre `screen` (ScreeningService.java:22-23) y la llamada HTTP ocurre dentro del método (línea 35). Los timeouts de conexión y lectura son de 2 s y 3 s (CustomerClient.java:17-18). Durante ese tiempo la transacción sigue abierta.
- La idempotencia no tiene protección explícita frente a peticiones concurrentes con el mismo `transferId`. Hay una comprobación `findById` seguida de `save` (ScreeningService.java:24, 40) y no hay manejo de colisión de clave primaria. [TODO] verificar el comportamiento concurrente.
- Una dependencia síncrona sin reintentos: un fallo del servicio de clientes se traduce en 503 (ScreeningService.java:35-38). No hay reintentos ni circuit breaker en el código.
- El esquema no está versionado: `ddl-auto=update` (application.properties:4) y ausencia de Flyway o Liquibase en pom.xml.

## 6) Evidencia

- src/main/java/com/example/bank/risk/RiskApplication.java
- src/main/java/com/example/bank/risk/api/ScreeningController.java
- src/main/java/com/example/bank/risk/service/ScreeningService.java
- src/main/java/com/example/bank/risk/service/ScreeningPolicy.java
- src/main/java/com/example/bank/risk/client/CustomerClient.java
- src/main/java/com/example/bank/risk/domain/Screening.java
- src/main/java/com/example/bank/risk/repository/ScreeningRepository.java
- src/main/resources/application.properties
