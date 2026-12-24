# Testing

## 1) Stack de test y comandos

- Framework principal: JUnit 5 (vía `spring-boot-starter-test`, pom.xml:11). Versión [TODO]: gestionada por el parent 3.4.3.
- Asserts y mocks: AssertJ (ScreeningPolicyTest.java:3). No hay librería de mocks en uso (Mockito sin usar).
- Comandos: no ejecutados en este análisis. Son comandos Maven estándar y deben verificarse:

```bash
mvn test                       # [TODO] no ejecutado: ejecutar todos los tests
mvn -Dtest=ScreeningPolicyTest test   # [TODO] no ejecutado: solo el test unitario
# Tests de integración o e2e: [TODO] no existen en el repositorio
# Cobertura: [TODO] no hay JaCoCo configurado en pom.xml
```

## 2) Organización de tests

- Ubicación: `src/test/java/com/example/bank/risk/`. El paquete raíz coincide con el del código, pero el test no replica el subpaquete `service` de la clase probada (ScreeningPolicyTest.java:1, 6).
- Ficheros de test: uno solo, `ScreeningPolicyTest.java`.
- Convención de nombres: `*Test.java`.
- Ficheros de setup o configuración de test: ninguno. No hay `src/test/resources`.

## 3) Matriz de alcance

| Alcance | Cubierto | Objetivo típico | Notas |
|---------|----------|-----------------|-------|
| Unitario | Sí, parcialmente | `ScreeningPolicy.assess` | Un test con tres casos (ScreeningPolicyTest.java:11-20) |
| Integración | No | API REST, JPA, cliente HTTP | Sin `@SpringBootTest`, `MockMvc` ni `@DataJpaTest` (búsqueda sin resultados) |
| E2E | No | Flujo completo POST/GET | No existe |

Decisiones de `ScreeningPolicy.assess` que cubre el único test (verifica solo `decision`; no comprueba `reason`):

- Caso `ACTIVE`/`VERIFIED`/`LOW` → APPROVED (ScreeningPolicyTest.java:14-15).
- Caso riesgo `HIGH` → REVIEW (líneas 16-17).
- Caso `SUSPENDED` → REJECTED (líneas 18-19).

Ramas de decisión sin cobertura en el test:

- Divisa distinta de EUR → REJECTED (ScreeningPolicy.java:12).
- Riesgo `MEDIUM` con importe mayor que 1000.00 → REVIEW (ScreeningPolicy.java:17-18).
- Riesgo distinto de `LOW`/`MEDIUM`/`HIGH` → REVIEW (ScreeningPolicy.java:20-21).
- Importe mayor que 5000.00 → REVIEW (ScreeningPolicy.java:23).
- Valores límite de importe: 1000.00 y 5000.00 (ScreeningPolicy.java:17, 23).

## 4) Aislamiento y mocking

- Estrategia principal: instanciación directa. `ScreeningPolicy` no tiene dependencias (ScreeningPolicyTest.java:13).
- Garantías de aislamiento: no aplican. No hay estado compartido ni fixtures.
- Fallo frecuente: no observado en el código. No hay workflow que ejecute tests: ningún fichero de `.github/workflows/`, `src/` ni `pom.xml` contiene `mvn` (búsqueda sin resultados).

## 5) Cobertura y señales de calidad

- Herramienta de cobertura y umbral: [TODO] ninguna configurada.
- Cobertura actual: [TODO] no medida en este análisis.
- Lagunas conocidas, sin tests en el repositorio:
  - `ScreeningService`: idempotencia (409), error de cliente (503) y lectura (404), ScreeningService.java:24-46.
  - `ScreeningController`: validación de entrada, ScreeningController.java:22-25.
  - `CustomerClient`: validación de respuesta y timeouts, CustomerClient.java:17-27.
  - Repositorio y persistencia JPA.
- Estas lagunas son de cobertura. No son deuda de producción.

## 6) Evidencia

- pom.xml:11 (dependencia de test)
- src/test/java/com/example/bank/risk/ScreeningPolicyTest.java
- src/main/java/com/example/bank/risk/service/ScreeningPolicy.java (código bajo prueba)
- Scan: sección "PERFORMANCE & TESTING" (sin configuraciones de rendimiento ni de test adicionales)
