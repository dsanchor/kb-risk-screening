# Arquitectura

Código analizado: `d226035b9bfaae3d2c8a6c6a25d15f5a3f88e8e2`.

## 1) Estilo arquitectónico

- Estilo principal: en capas (controlador → servicio → repositorio/entidad), con un adaptador de cliente HTTP saliente.
- Justificación: los paquetes `api`, `service`, `repository`, `domain` y `client` reflejan esas capas. `ScreeningController.screen` delega en `ScreeningService.screen` (`ScreeningController.java:29-31`), y el servicio recibe sus dependencias por constructor (`ScreeningService.java:18-20`).
- Restricciones que condicionan el diseño:
  1. El código no contiene autenticación ni autorización. No hay dependencia de seguridad en `pom.xml:7-11` ni anotaciones de seguridad en `src/`.
  2. La llamada a la API de clientes es síncrona y ocurre dentro de la decisión (`ScreeningService.java:35`).
  3. El esquema de persistencia no tiene migraciones versionadas en el repositorio: no hay Flyway ni Liquibase en `pom.xml`. El esquema lo genera Hibernate en ejecución con `spring.jpa.hibernate.ddl-auto=update` (`src/main/resources/application.properties:4`).

## 2) Flujo del sistema

```text
POST /api/v1/screenings -> ScreeningController.screen (valida el DTO)
  -> ScreeningService.screen (transacción; idempotencia por transferId)
  -> CustomerClient.get (GET {bank.services.customer-url}/api/v1/customers/{id})
  -> ScreeningPolicy.assess (reglas de decisión) -> ScreeningRepository.save -> tabla transfer_screenings
```

Pasos con evidencia:

1. Validación de entrada: `@Valid @RequestBody ScreeningRequest` con restricciones de `transferId`, `customerId`, `amount` y `currency` (`ScreeningController.java:22-25, 29`).
2. Idempotencia: `screenings.findById(transferId)`. Si existe con los mismos datos devuelve la decisión previa; si difiere, lanza 409 `CONFLICT` (`ScreeningService.java:24-31`).
3. Consulta remota: `customers.get(customerId)`. Si lanza `RestClientException`, responde 503 `SERVICE_UNAVAILABLE` (`ScreeningService.java:35-38`; `CustomerClient.java:22-27`).
4. Decisión: `policy.assess` aplica las reglas en orden de precedencia (`ScreeningPolicy.java:12-24`).
5. Persistencia: `screenings.save(...)` escribe la entidad `Screening` (`ScreeningService.java:40`; `Screening.java:12-14`).

Lectura: `GET /api/v1/screenings/{id}` llama a `ScreeningService.get`, que lanza 404 si no existe (`ScreeningController.java:32-33`; `ScreeningService.java:43-45`).

## 3) Responsabilidades por capa

| Capa o módulo | Responsabilidad | Fuera de su responsabilidad | Evidencia |
|---------------|-----------------|-----------------------------|-----------|
| `api` | Exponer REST, validar entrada y delegar | Reglas de decisión, acceso directo a persistencia | `ScreeningController.java:19-34` |
| `service` | Orquestar idempotencia, consulta remota, política y persistencia | Detalles HTTP del cliente, SQL | `ScreeningService.java:14-47` |
| `service` (política) | Reglas de decisión sin dependencias externas | I/O | `ScreeningPolicy.java:8-26` |
| `client` | Llamar al servicio de clientes con timeouts y validar la respuesta | Decisiones de riesgo | `CustomerClient.java:11-29` |
| `repository` | Acceso a datos mediante Spring Data | Lógica de negocio | `ScreeningRepository.java:6` |
| `domain` | Entidad persistida y enum `Decision` | Lógica (solo getters y constructor) | `Screening.java:12-36` |

## 4) Patrones reutilizados

| Patrón | Dónde | Motivo observado |
|--------|-------|------------------|
| Inyección por constructor | `ScreeningController.java:27`; `ScreeningService.java:18-20`; `CustomerClient.java:16` | Dependencias gestionadas por Spring |
| Repositorio | `ScreeningRepository.java:6` | Spring Data JPA |
| Adaptador de cliente HTTP | `CustomerClient.java:11-29` | Encapsula `RestClient`, timeouts y validación de la respuesta |
| Records como DTO y resultados | `ScreeningController.java:22`; `CustomerClient.java:13`; `ScreeningPolicy.java:10` | Datos inmutables de transporte |
| Idempotencia por clave natural | `ScreeningService.java:24-31`; `Screening.java:16` | `transferId` es la clave primaria |
| Transacciones declarativas | `ScreeningService.java:22, 43` | `@Transactional` y `readOnly = true` en lectura |

## 5) Riesgos arquitectónicos conocidos

- La transacción abarca la llamada remota: `@Transactional` está sobre `screen` (`ScreeningService.java:22-23`) y la llamada HTTP ocurre dentro del método (línea 35). Los timeouts de conexión (2 s) y lectura (3 s) están en `CustomerClient.java:17-18`.
- La idempotencia no tiene protección explícita frente a peticiones concurrentes con el mismo `transferId`: hay una comprobación `findById` (línea 24) seguida de `save` (línea 40) y no hay manejo de colisión de clave primaria. [TODO] verificar el comportamiento concurrente.
- Dependencia síncrona sin reintentos ni circuit breaker: un fallo del servicio de clientes se traduce en 503 (`ScreeningService.java:35-38`). Búsquedas de `Retry` y `CircuitBreaker` en `src/` sin resultados.

## 6) Evidencia

- `src/main/java/com/example/bank/risk/RiskApplication.java`
- `src/main/java/com/example/bank/risk/api/ScreeningController.java`
- `src/main/java/com/example/bank/risk/service/ScreeningService.java`
- `src/main/java/com/example/bank/risk/service/ScreeningPolicy.java`
- `src/main/java/com/example/bank/risk/client/CustomerClient.java`
- `src/main/java/com/example/bank/risk/domain/Screening.java`
- `src/main/java/com/example/bank/risk/repository/ScreeningRepository.java`
- `src/main/resources/application.properties`
