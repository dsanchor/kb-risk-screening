# Problemas conocidos del código

## 1) Riesgos principales (priorizados)

| Severidad | Problema | Evidencia | Impacto | Acción sugerida |
|-----------|----------|-----------|---------|-----------------|
| Alta | La API no tiene autenticación ni autorización | ScreeningController.java:28-33; pom.xml:6-12 (sin dependencia de seguridad) | Cualquiera con acceso de red puede crear y consultar decisiones | [ASK USER] confirmar la exposición. Añadir autenticación antes de exponer el servicio |
| Media | La transacción abarca la llamada HTTP al servicio de clientes | ScreeningService.java:22-23, 35; CustomerClient.java:17-18 | Conexión de BD ocupada hasta 5 s por petición. Riesgo de agotar el pool bajo carga | Obtener el perfil antes de abrir la transacción, o separar la transacción de la llamada remota |
| Media | Idempotencia sin protección frente a concurrencia | ScreeningService.java:24, 40; Screening.java:16 | Dos peticiones simultáneas con el mismo `transferId` pueden devolver un error no controlado en lugar de 409 o la decisión previa. [TODO] verificar | Capturar la violación de clave primaria, o usar un bloqueo o restricción explícita |
| Media | Llamada HTTP a la configuración por defecto sin TLS | application.properties:6 | Datos de cliente en tránsito sin cifrar si el valor por defecto se usa en despliegue | [ASK USER] confirmar el esquema en despliegue. Usar HTTPS |
| Media | Sin logging ni auditoría de decisiones | Búsqueda de `Logger` y `log.` en `src/` sin resultados; pom.xml sin Actuator | Sin trazas de decisiones ni de fallos del servicio de clientes | [ASK USER] confirmar el requisito de auditoría. Añadir logging estructurado |
| Media | Esquema gestionado por `ddl-auto=update` y sin migraciones | application.properties:4; pom.xml sin Flyway ni Liquibase | Cambios de esquema no versionados y posible deriva entre entornos | Adoptar una herramienta de migraciones antes de producción |

## 2) Deuda técnica

| Elemento | Por qué existe | Dónde | Riesgo si se ignora | Corrección sugerida |
|----------|----------------|-------|---------------------|---------------------|
| Umbrales de decisión literales | Reglas escritas inline | ScreeningPolicy.java:17 (1000.00), :23 (5000.00), :12 (`"EUR"`) | Cambiar umbrales requiere recompilar y no hay tests de límites | Externalizar a configuración y añadir tests de frontera |
| `countryCode` recibido y no usado | El campo se parsea pero la política no lo usa | CustomerClient.java:13; búsqueda de `countryCode` solo en esa línea | Campo sin propósito claro. [ASK USER] si debe participar en la decisión | Decidir si se usa o se elimina |
| Divisa: la validación y la política no coinciden | La validación acepta tres letras mayúsculas; la política rechaza todo lo que no sea EUR | ScreeningController.java:25; ScreeningPolicy.java:12 | Transferencias no EUR se persisten como REJECTED (ScreeningService.java:40) | [ASK USER] confirmar si deben persistirse o rechazarse antes |
| Cobertura de tests limitada | Solo hay un test | src/test/java/com/example/bank/risk/ScreeningPolicyTest.java | Regresiones en el servicio, el controlador y el cliente no se detectan | Añadir tests de integración y de servicio |

Nota sobre el scan: la sección "TODO / FIXME / HACK" lista coincidencias en `.github/skills/acquire-codebase-knowledge/scripts/scan.py`. Son cadenas del propio script, no deuda de producción. En `src/` no hay TODO, FIXME ni HACK (búsqueda con `git grep`).

## 3) Riesgos de seguridad

| Riesgo | Categoría OWASP | Evidencia | Mitigación actual | Brecha |
|--------|-----------------|-----------|-------------------|--------|
| Endpoints sin autenticación | A01 Control de acceso roto / A07 Fallos de autenticación | ScreeningController.java:28-33 | Ninguna | Falta autenticación y autorización |
| Llamada saliente sin autenticación ni TLS por defecto | A02 Fallos criptográficos | CustomerClient.java:22-23; application.properties:6 | Timeouts | Sin autenticación de servicio ni TLS en el valor por defecto |
| Validación de entrada parcial | Patrones y tamaños en el DTO; `customerId` pasa como variable de ruta (CustomerClient.java:23) | El patrón limita el alfabeto. La brecha es menor |
| Mensajes de error internos | A05 Configuración insegura | ScreeningService.java:29, 37, 45 | Mensajes fijos. La causa no se incluye en el cuerpo de la respuesta de forma explícita | Ninguna observada. [TODO] verificar la configuración de errores en ejecución |
| Credenciales en el código | N/A | Búsqueda de `password`, `secret`, `apikey`, `token` sin resultados | Ninguna credencial | N/A |

## 4) Rendimiento y escalado

| Problema | Evidencia | Síntoma actual | Riesgo de escalado | Mejora sugerida |
|----------|-----------|----------------|--------------------|-----------------|
| Transacción abierta durante la llamada remota | ScreeningService.java:22-35 | Tiempo de transacción acotado solo por timeouts de 2 s y 3 s | Agotamiento del pool de conexiones | Ver sección 1 |
| Base de datos H2 en fichero | application.properties:3 | Sin medición en el repositorio | Una base de datos embebida en fichero no se comparte entre instancias | [ASK USER] confirmar si H2 es solo para desarrollo |
| Llamada remota síncrona por petición | CustomerClient.java:23 | Latencia añadida a cada screening | Sin caché ni reintentos | [TODO] medir antes de decidir |

## 5) Áreas frágiles y de alto churn

El historial de git tiene un único commit (`c271353`, igual al commit analizado). Por eso el ranking de churn del scan no es informativo: todos los ficheros aparecen con churn 1.

| Área | Por qué es frágil | Señal de churn | Estrategia segura de cambio |
|------|-------------------|----------------|-----------------------------|
| `ScreeningPolicy.java` | Reglas de negocio con varias ramas y umbrales literales | Sin historial. Por estructura: 7 salidas de decisión (ScreeningPolicy.java:12-24) | Añadir tests de frontera antes de cambiar umbrales |
| `ScreeningService.java` | Combina transacción, llamada remota, idempotencia y persistencia | Sin historial. Por estructura: concentra el flujo | Cambiar en pasos pequeños y con tests de los códigos 409, 503 y 404 |
| `generate-codebase-knowledge.lock.yml` | Fichero generado (`.gitattributes:1`) | Excluido del análisis de convenciones | No editar a mano |

## 6) Preguntas `[ASK USER]`

1. [ASK USER] ¿El endpoint `/api/v1/screenings` debe estar protegido con autenticación o solo es accesible desde una red interna?
2. [ASK USER] ¿H2 en fichero es solo para desarrollo, o se usará en producción? ¿Se planea usar Flyway o Liquibase en lugar de `ddl-auto=update`?
3. [ASK USER] ¿Las transferencias en divisas distintas de EUR deben persistirse como REJECTED (comportamiento actual) o rechazarse antes de guardar?
4. [ASK USER] ¿Son correctos los umbrales de 1000.00 (riesgo MEDIUM) y 5000.00 (importe) y deben ser configurables?
5. [ASK USER] ¿El campo `countryCode` debe intervenir en la decisión? Hoy no se usa.
6. [ASK USER] ¿Qué respuesta se espera ante peticiones concurrentes con el mismo `transferId`: 409, la decisión previa o un error?
7. [ASK USER] ¿Debe existir logging o auditoría de cada decisión?
8. [ASK USER] ¿La URL del servicio de clientes en despliegue usa HTTPS? ¿Cómo se sobrescribe `bank.services.customer-url` por entorno?
9. [ASK USER] ¿Debe mantenerse la llamada remota dentro de la transacción, o es un efecto no deseado?
10. [ASK USER] ¿Cuál es el comando oficial de build y test del equipo? El repositorio no tiene wrapper `mvnw`.

## 7) Evidencia

- Scan: secciones "CODE METRICS", "GIT RECENT COMMITS", "HIGH-CHURN FILES", "TODO / FIXME / HACK", "SECURITY & COMPLIANCE" y "PERFORMANCE & TESTING"
- src/main/java/com/example/bank/risk/service/ScreeningService.java
- src/main/java/com/example/bank/risk/service/ScreeningPolicy.java
- src/main/java/com/example/bank/risk/api/ScreeningController.java
- src/main/java/com/example/bank/risk/client/CustomerClient.java
- src/main/resources/application.properties
- pom.xml
