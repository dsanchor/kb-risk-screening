# Problemas conocidos del código

Código analizado: `118ee1655ce84d2f43e3a89f3cc2c2d9701be30a`.

## 1) Riesgos principales (priorizados)

| Severidad | Problema | Evidencia | Impacto | Acción sugerida |
|-----------|----------|-----------|---------|-----------------|
| Alta | La API no tiene autenticación ni autorización en el código | `ScreeningController.java:28-33`; `pom.xml:7-11` (sin dependencia de seguridad) | Cualquiera con acceso de red a la aplicación puede crear y consultar decisiones | [ASK USER] confirmar la exposición de red. Añadir autenticación antes de exponer el servicio |
| Media | La transacción abarca la llamada HTTP al servicio de clientes | `ScreeningService.java:22-23, 35`; `CustomerClient.java:17-18` | La transacción permanece abierta mientras dura la llamada remota (timeouts de 2 s y 3 s). Riesgo de agotar el pool de conexiones bajo carga | Obtener el perfil antes de abrir la transacción, o separar la transacción de la llamada remota. [ASK USER] confirmar si la llamada dentro de la transacción es intencionada |
| Media | Idempotencia con comprobación previa, sin manejo de colisión de clave primaria | `ScreeningService.java:24, 40`; `Screening.java:16` | Dos peticiones simultáneas con el mismo `transferId` pueden competir entre `findById` y `save`. El resultado concreto no está verificado | [TODO] verificar el comportamiento concurrente. Definir la respuesta esperada y tratar la colisión de clave |
| Media | Sin logging ni auditoría de decisiones | Búsquedas de `Logger`, `log.` y `System.out` en `src/` sin resultados; `pom.xml` sin Actuator ni Micrometer | No hay trazas de decisiones ni de fallos del servicio de clientes | [ASK USER] confirmar el requisito de auditoría. Añadir logging estructurado |
| Media | Esquema de persistencia sin migraciones versionadas en el repositorio | `pom.xml` sin Flyway ni Liquibase. `application.properties:4` usa `spring.jpa.hibernate.ddl-auto=update` | Cambios de esquema no versionados y posible deriva entre entornos | [ASK USER] confirmar la estrategia de esquema. Adoptar una herramienta de migraciones antes de producción |

## 2) Deuda técnica

| Elemento | Por qué existe | Dónde | Riesgo si se ignora | Corrección sugerida |
|----------|----------------|-------|---------------------|---------------------|
| Umbrales de decisión literales | Reglas escritas inline | `ScreeningPolicy.java:17` (1000.00), `:23` (5000.00), `:12` (`"EUR"`) | Cambiar umbrales requiere recompilar y no hay tests de frontera | Externalizar a configuración y añadir tests de frontera |
| `countryCode` recibido y no usado | El campo se parsea pero la política no lo usa | `CustomerClient.java:13`; búsqueda de `countryCode` en `src/main/java` sin otros usos | Campo sin propósito claro en la decisión | [ASK USER] si debe participar en la decisión. Si no, retirarlo del registro |
| Divisa: la validación y la política no coinciden | La validación acepta tres letras mayúsculas; la política rechaza todo lo que no sea EUR | `ScreeningController.java:25`; `ScreeningPolicy.java:12` | Transferencias no EUR se persisten como `REJECTED` (`ScreeningService.java:39-40`) | [ASK USER] confirmar si deben persistirse o rechazarse antes de guardar |
| Cobertura de tests limitada | Solo hay un test | `src/test/java/com/example/bank/risk/ScreeningPolicyTest.java` | Regresiones en el servicio, el controlador y el cliente no se detectan | Añadir tests de integración y de servicio |

Nota sobre el scan: la sección "TODO / FIXME / HACK" lista coincidencias en `.github/skills/acquire-codebase-knowledge/scripts/scan.py`. Son cadenas del propio script, no deuda de producción. Búsqueda de `TODO`, `FIXME` y `HACK` en `src/` sin resultados.

## 3) Riesgos de seguridad

| Riesgo | Categoría OWASP | Evidencia | Mitigación actual | Brecha |
|--------|-----------------|-----------|-------------------|--------|
| Endpoints sin autenticación | A01 Control de acceso roto / A07 Fallos de autenticación | `ScreeningController.java:28-33` | Ninguna en el código | Falta autenticación y autorización |
| Llamada saliente sin cabeceras de autenticación | A07 Fallos de autenticación | `CustomerClient.java:22-23` (ninguna cabecera en la petición) | Timeouts de 2 s y 3 s | Sin autenticación de servicio. La URL de `application.properties:6` (`http://localhost:8101`) es HTTP y local; el valor de despliegue es [TODO] |
| Validación de entrada parcial | Patrones y tamaños en el DTO | `ScreeningController.java:22-25`; `customerId` se pasa como variable de ruta (`CustomerClient.java:23`) | El patrón limita el alfabeto de `transferId` y `customerId` | Sin validación del importe más allá de `@DecimalMin` y `@Digits`. Brecha menor |
| Mensajes de error internos | A05 Configuración insegura | `ScreeningService.java:29, 37, 45` | Mensajes fijos en `ResponseStatusException` | [TODO] verificar la configuración de errores en ejecución |
| Credenciales en el código | N/A | Búsqueda de `password`, `secret`, `apikey`, `token` en `src/` y `pom.xml` sin resultados | Ninguna credencial en el código | N/A |

## 4) Rendimiento y escalado

| Problema | Evidencia | Síntoma actual | Riesgo de escalado | Mejora sugerida |
|----------|-----------|----------------|--------------------|-----------------|
| Transacción abierta durante la llamada remota | `ScreeningService.java:22-35` | Duración de la transacción acotada por los timeouts de 2 s y 3 s | Agotamiento del pool de conexiones | Ver sección 1 |
| Llamada remota síncrona por petición | `CustomerClient.java:23` | Latencia añadida a cada screening | Sin caché ni reintentos | [TODO] medir antes de decidir |

## 5) Áreas frágiles y de alto churn

El clon es superficial (`git rev-parse --is-shallow-repository` devuelve `true`) y solo contiene el commit analizado. Por eso el ranking de churn del scan no es informativo.

| Área | Por qué es frágil | Señal de churn | Estrategia segura de cambio |
|------|-------------------|----------------|-----------------------------|
| `ScreeningPolicy.java` | Reglas de negocio con varias ramas y umbrales literales | Sin historial. Por estructura: 7 salidas de decisión (`ScreeningPolicy.java:12-24`) | Añadir tests de frontera antes de cambiar umbrales |
| `ScreeningService.java` | Combina transacción, llamada remota, idempotencia y persistencia | Sin historial. Por estructura concentra el flujo | Cambiar en pasos pequeños y con tests de los códigos 409, 503 y 404 |
| `.github/workflows/generate-codebase-knowledge.lock.yml` | Fichero generado (`.gitattributes:1`) | Excluido del análisis de convenciones | No editar a mano |

## 6) Preguntas `[ASK USER]`

1. [ASK USER] ¿El endpoint `/api/v1/screenings` debe estar protegido con autenticación o solo es accesible desde una red interna?
2. [ASK USER] ¿La base de datos embebida es solo para desarrollo o se usará en producción? El datasource es un fichero H2 local (`application.properties:3`). ¿Se planea usar Flyway o Liquibase?
3. [ASK USER] ¿Las transferencias en divisas distintas de EUR deben persistirse como `REJECTED` (comportamiento actual) o rechazarse antes de guardar?
4. [ASK USER] ¿Son correctos los umbrales de 1000.00 (riesgo MEDIUM) y 5000.00 (importe), y deben ser configurables?
5. [ASK USER] ¿El campo `countryCode` debe intervenir en la decisión? Hoy no se usa.
6. [ASK USER] ¿Qué respuesta se espera ante peticiones concurrentes con el mismo `transferId`: 409, la decisión previa o un error?
7. [ASK USER] ¿Debe existir logging o auditoría de cada decisión?
8. [ASK USER] ¿Qué URL se usa para `bank.services.customer-url` en cada despliegue, y cómo se sobrescribe por entorno? El valor del repositorio es `http://localhost:8101` (`application.properties:6`). ¿Debe usar HTTPS?
9. [ASK USER] ¿Debe mantenerse la llamada remota dentro de la transacción, o es un efecto no deseado?
10. [ASK USER] ¿Cuál es el comando oficial de build y test del equipo? El repositorio no tiene wrapper `mvnw`.

## 7) Evidencia

- Scan: secciones "CODE METRICS", "GIT RECENT COMMITS", "TODO / FIXME / HACK", "SECURITY & COMPLIANCE" y "PERFORMANCE & TESTING"
- `src/main/java/com/example/bank/risk/service/ScreeningService.java`
- `src/main/java/com/example/bank/risk/service/ScreeningPolicy.java`
- `src/main/java/com/example/bank/risk/api/ScreeningController.java`
- `src/main/java/com/example/bank/risk/client/CustomerClient.java`
- `src/main/java/com/example/bank/risk/domain/Screening.java`
- `pom.xml`
- `src/main/resources/application.properties`