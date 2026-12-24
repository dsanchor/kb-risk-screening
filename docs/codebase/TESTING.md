# Testing

Código analizado: `118ee1655ce84d2f43e3a89f3cc2c2d9701be30a`.

## 1) Stack de test y comandos

- Framework principal: JUnit 5 (vía `spring-boot-starter-test`, `pom.xml:11`). Versión: gestionada por el parent 3.4.3 [TODO] no verificada en ejecución.
- Asserts y mocks: AssertJ (`ScreeningPolicyTest.java:3`). No hay librería de mocks en uso.
- Comandos: no ejecutados en este análisis (la ejecución de comandos fue denegada por el entorno). Son comandos Maven estándar y deben verificarse:

```bash
mvn test                              # [TODO] no ejecutado: ejecutar todos los tests
mvn -Dtest=ScreeningPolicyTest test   # [TODO] no ejecutado: solo el test unitario
# Tests de integración o e2e: no existen en el repositorio
# Cobertura: no hay JaCoCo configurado en pom.xml
```

## 2) Organización de tests

- Ubicación: `src/test/java/com/example/bank/risk/`. El paquete raíz coincide con el del código, pero el test no replica el subpaquete `service` de la clase probada (`ScreeningPolicyTest.java:1, 6`).
- Ficheros de test: uno solo, `ScreeningPolicyTest.java`.
- Convención de nombres: `*Test.java`.
- Ficheros de setup o configuración de test: ninguno. No existe `src/test/resources`.

## 3) Matriz de alcance

| Alcance | Cubierto | Objetivo típico | Notas |
|---------|----------|-----------------|-------|
| Unitario | Sí, parcialmente | `ScreeningPolicy.assess` | Un único método de test con tres casos (`ScreeningPolicyTest.java:11-19`) |
| Integración | No | API REST, JPA, cliente HTTP | Sin `@SpringBootTest`, `MockMvc` ni `@DataJpaTest` (búsqueda sin resultados) |
| E2E | No | Flujo completo POST/GET | No existe |

Casos que cubre el único test (verifica solo `decision`, no `reason`):

- `ACTIVE`/`VERIFIED`/`LOW`, importe 100.00 → `APPROVED` (`ScreeningPolicyTest.java:14-15`).
- Riesgo `HIGH` → `REVIEW` (`ScreeningPolicyTest.java:16-17`).
- `SUSPENDED` → `REJECTED` (`ScreeningPolicyTest.java:18-19`).

Ramas de decisión sin cobertura (`ScreeningPolicy.java`):

- Divisa distinta de EUR → `REJECTED` (línea 12).
- Cliente no `ACTIVE` o no `VERIFIED` → `REJECTED` con `CUSTOMER_NOT_ELIGIBLE` (líneas 13-14). El caso `SUSPENDED` del test entra por esta rama.
- Riesgo `MEDIUM` con importe mayor que 1000.00 → `REVIEW` (líneas 17-18).
- Riesgo distinto de `LOW`, `MEDIUM` y `HIGH` → `REVIEW` (líneas 20-21).
- Importe mayor que 5000.00 → `REVIEW` (línea 23).
- Valores límite: 1000.00 y 5000.00 (líneas 17 y 23).

## 4) Aislamiento y mocking

- Estrategia principal: instanciación directa. `ScreeningPolicy` no tiene dependencias (`ScreeningPolicyTest.java:13`).
- Garantías de aislamiento: no aplican. No hay estado compartido ni fixtures.
- Fallo frecuente: no observado. No hay workflow que ejecute tests: ningún fichero de `.github/workflows/` ni de `src/` invoca `mvn`.

## 5) Cobertura y señales de calidad

- Herramienta de cobertura y umbral: [TODO] ninguna configurada.
- Cobertura actual: [TODO] no medida en este análisis.
- Lagunas conocidas, sin tests en el repositorio:
  - `ScreeningService`: idempotencia (409), error de cliente (503) y lectura (404) (`ScreeningService.java:24-45`).
  - `ScreeningController`: validación de entrada (`ScreeningController.java:22-25`).
  - `CustomerClient`: validación de respuesta y timeouts (`CustomerClient.java:17-27`).
  - Repositorio y persistencia JPA.
- Son lagunas de cobertura, no deuda de producción.

## 6) Evidencia

- `pom.xml:11` (dependencia de test)
- `src/test/java/com/example/bank/risk/ScreeningPolicyTest.java`
- `src/main/java/com/example/bank/risk/service/ScreeningPolicy.java` (código bajo prueba)
