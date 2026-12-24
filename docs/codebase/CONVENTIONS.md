# Convenciones de código

Código analizado: `0b54c17f942b1b1d6d6251bdfca1273897c5ff02`.

## 1) Reglas de nombres

| Elemento | Regla observada | Ejemplo | Evidencia |
|----------|-----------------|---------|-----------|
| Ficheros | Un tipo público por fichero, nombre igual al tipo (PascalCase) | `ScreeningService.java` | `src/main/java/com/example/bank/risk/service/ScreeningService.java` |
| Métodos | camelCase, verbos cortos de dominio | `screen`, `get`, `assess` | `ScreeningService.java:23, 44`; `ScreeningPolicy.java:11` |
| Tipos y records | PascalCase. Records para DTOs y resultados | `ScreeningRequest`, `Result`, `CustomerProfile` | `ScreeningController.java:22`; `ScreeningPolicy.java:10`; `CustomerClient.java:13` |
| Constantes de enum | UPPER_SNAKE | `APPROVED`, `REVIEW`, `REJECTED` | `Screening.java:15` |
| Códigos de motivo | Cadenas UPPER_SNAKE | `CHECKS_PASSED`, `HIGH_CUSTOMER_RISK` | `ScreeningPolicy.java:12-24` |
| Clave de configuración | Prefijo `bank.services` en kebab-case | `bank.services.customer-url` | `CustomerClient.java:16` |

## 2) Formato y linting

- Formateador: no configurado. No hay `.editorconfig` ni configuración de formato en la raíz.
- Linter: no configurado.
- Reglas aplicadas en tiempo de ejecución: restricciones de Bean Validation en `ScreeningController.java:22-25`.
- Comandos de lint: no hay. Ver `STACK.md` para los comandos Maven.

## 3) Imports y módulos

- Orden de imports: alfabético en un único bloque (`ScreeningController.java:3-17`; `ScreeningService.java:3-11`). No hay herramienta que lo fuerce.
- Imports explícitos: no se encontraron imports con comodín en `src/`.
- Imports estáticos: solo en el test (`ScreeningPolicyTest.java:3`, `assertThat`).
- Exports o barriles: no aplica en Java.

## 4) Errores y logging

- Estrategia de errores por capa:
  - Servicio: lanza `ResponseStatusException` con código HTTP (`ScreeningService.java:29, 37, 45`).
  - Cliente: lanza `RestClientException` si la respuesta es inválida (`CustomerClient.java:24-26`). El servicio la convierte en 503 (`ScreeningService.java:35-38`).
  - Controlador: no define manejadores propios. Búsqueda de `@ControllerAdvice` y `@ExceptionHandler` en `src/` sin resultados.
- Logging: no se usa. Búsquedas de `Logger`, `LoggerFactory`, `log.`, `System.out` y `System.err` en `src/` sin resultados.
- Redacción de datos sensibles: no aplica, porque no hay logging.

## 5) Convenciones de test

- Ubicación: `src/test/java/` con el mismo paquete base que el código (`ScreeningPolicyTest.java:1`).
- Nombre de test: descriptivo, en camelCase (`distinguishesVerifiedLowRiskFromHighRiskAndSuspendedCustomers`, `ScreeningPolicyTest.java:12`).
- Mocking: no se usan mocks. La clase se instancia directamente (`ScreeningPolicyTest.java:13`).
- Cobertura: [TODO] no hay objetivo definido.

## 6) Evidencia

- `src/main/java/com/example/bank/risk/api/ScreeningController.java`
- `src/main/java/com/example/bank/risk/service/ScreeningService.java`
- `src/main/java/com/example/bank/risk/service/ScreeningPolicy.java`
- `src/main/java/com/example/bank/risk/client/CustomerClient.java`
- `src/main/java/com/example/bank/risk/domain/Screening.java`
- `src/test/java/com/example/bank/risk/ScreeningPolicyTest.java`
