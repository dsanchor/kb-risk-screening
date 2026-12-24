# Relaciones técnicas del repositorio

Estado: **pendiente de revisión humana**. Este documento no está aprobado.

## 1. Identidad y procedencia

| Campo | Valor |
|-------|-------|
| Versión del contrato | `1.0` |
| ID estable del documento | `github:dsanchor/kb-risk-screening:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-risk-screening` |
| URL del repositorio | https://github.com/dsanchor/kb-risk-screening (propietario y repositorio confirmados en `<github-context>` del workflow) |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit analizado (código) | `c27135341f0612a3d00164330be59252bd4476c8` (rama `main`, `git rev-parse HEAD`) |
| SHA del skill `acquire-codebase-knowledge` | `0205208ddd355a41ddf4936838748f74047f08fa` (`.github/workflows/generate-codebase-knowledge.md:12`) |
| SHA del skill `map-repository-relationships` | `006318fa22ded6e9c3336798c18ad1399cc4c3f7` (`.github/workflows/generate-codebase-knowledge.md:14`) |
| Fecha de extracción | 2026-12-24 (fecha de ejecución del análisis) |
| Rama de publicación | [TODO] no disponible antes de la PR |
| Commit de documentación | [TODO] no disponible antes de la publicación |
| Revisión | Pendiente. No hay aprobación humana |

## 2. Entidades

Identificadores provisionales: el repositorio no define identificadores canónicos.
No se asume identidad global ni fusión entre fuentes.

| Tipo | Identificador (provisional) | Nombre | Alias / tipo técnico | Evidencia |
|------|-----------------------------|--------|----------------------|-----------|
| `Sistema` | `risk-screening` (provisional) | Aplicación de cribado de transferencias | Spring Boot 3.4.3, Java 17 (`spring.application.name=risk-screening`) | `pom.xml:4`; `src/main/resources/application.properties:1` |
| `Componente` | `risk-screening.app` (provisional) | Aplicación Spring Boot principal (único ejecutable del repositorio) | Ejecutable (`@SpringBootApplication`, `main`) | `src/main/java/com/example/bank/risk/RiskApplication.java:6-8` |
| `Interfaz` | `risk-screening.api.screenings` (provisional) | API REST entrante `POST /api/v1/screenings` y `GET /api/v1/screenings/{id}` | HTTP/REST | `src/main/java/com/example/bank/risk/api/ScreeningController.java:19-20, 28-33` |
| `Interfaz` | `customer-service.api.customers` (provisional, proveedor no resuelto) | API REST saliente `GET /api/v1/customers/{id}` | HTTP/REST, URL configurable | `src/main/java/com/example/bank/risk/client/CustomerClient.java:16, 22-23`; `src/main/resources/application.properties:6` |
| `AlmacenDatos` | `risk-screening.h2.transfer_screenings` (provisional) | Tabla `transfer_screenings` en H2 en fichero | JPA/H2, fichero `./data/risk-screening` | `src/main/java/com/example/bank/risk/domain/Screening.java:12-13`; `src/main/resources/application.properties:3` |

No se identifican entidades de tipo `Evento`. No hay mensajería, colas ni publicación de eventos en el código (búsqueda de Kafka, Rabbit, JMS, `ApplicationEventPublisher` y `@EventListener` sin resultados).

## 3. Relaciones respaldadas por evidencia

Cada relación incluye el commit analizado. Solo se listan relaciones con evidencia directa.

| # | Origen (tipo, id, nombre) | Predicado | Destino (tipo, id, nombre) | Evidencia | Símbolo | Commit |
|---|---------------------------|-----------|----------------------------|-----------|---------|--------|
| R1 | `Componente` `risk-screening.app` (Aplicación Spring Boot principal) | `expone` | `Interfaz` `risk-screening.api.screenings` (API REST entrante: `POST` y `GET /api/v1/screenings`) | `src/main/java/com/example/bank/risk/api/ScreeningController.java:19-20, 28-33` | `ScreeningController.screen`, `ScreeningController.get` | `c27135341f0612a3d00164330be59252bd4476c8` |
| R2 | `Componente` `risk-screening.app` | `invoca` | `Interfaz` `customer-service.api.customers` (`GET /api/v1/customers/{id}`; proveedor no resuelto) | `src/main/java/com/example/bank/risk/client/CustomerClient.java:16, 22-23`; `src/main/java/com/example/bank/risk/service/ScreeningService.java:35`; `src/main/resources/application.properties:6` | `CustomerClient.get`, llamado desde `ScreeningService.screen` | `c27135341f0612a3d00164330be59252bd4476c8` |
| R3 | `Componente` `risk-screening.app` | `usaAlmacen` | `AlmacenDatos` `risk-screening.h2.transfer_screenings` (lectura y escritura) | `src/main/java/com/example/bank/risk/service/ScreeningService.java:24` (lectura `findById`), `:40` (escritura `save`), `:45` (lectura `findById`); `src/main/java/com/example/bank/risk/repository/ScreeningRepository.java:6`; `src/main/java/com/example/bank/risk/domain/Screening.java:12-13`; `src/main/resources/application.properties:3` | `ScreeningService.screen`, `ScreeningService.get` | `c27135341f0612a3d00164330be59252bd4476c8` |

Notas sobre R1-R3:

- Las clases internas (`ScreeningService`, `CustomerClient`, `ScreeningController`, `ScreeningPolicy`) no son `Componente`. Todas se ejecutan dentro de `risk-screening.app`. Por eso la llamada interna `ScreeningService` → `CustomerClient` no genera una relación `llamaA`; su efecto externo queda en R2.
- R3 registra lectura y escritura porque el código usa `findById` (lectura) y `save` (escritura). No se asserta ningún otro acceso.
- No se asserta `llamaA` porque el único destino externo es una interfaz cuyo proveedor no está resuelto (P1).

## 4. Relaciones pendientes de revisión

Relaciones con evidencia parcial o que dependen de configuración en despliegue.
No se publican como hechos.

| # | Hipótesis | Qué falta | Evidencia parcial |
|---|-----------|-----------|-------------------|
| P0 | `risk-screening.app` pertenece al `Sistema` `risk-screening` (`perteneceA`) | No hay declaración explícita de agrupación. El identificador aparece como artefacto Maven y nombre de la aplicación, pero no define pertenencia | `pom.xml:4`; `src/main/resources/application.properties:1` |
| P1 | `customer-service.api.customers` pertenece a otro `Sistema` (servicio de clientes) | Identidad y repositorio del proveedor no están en este repositorio | `src/main/resources/application.properties:6` (URL `http://localhost:8101` configurada) |
| P2 | `risk-screening.app` llama a `customer-service.api.customers` en el despliegue real | El valor real de `bank.services.customer-url` no está en el repositorio; no hay mecanismo de sobrescritura documentado | `src/main/java/com/example/bank/risk/client/CustomerClient.java:16` |

## 5. Preguntas abiertas y limitaciones

1. [ASK USER] ¿Cuál es el sistema proveedor de `GET /api/v1/customers/{id}` y en qué repositorio se define? Sin esa identidad, R2 apunta solo a una interfaz sin proveedor resuelto.
2. [ASK USER] ¿Qué valor de `bank.services.customer-url` se usa en cada despliegue? ¿Se sobrescribe por variable de entorno o por perfil?
3. [ASK USER] ¿Debe persistirse en un almacén compartido en lugar del fichero H2? Esto cambia la relación R3.
4. [ASK USER] ¿El endpoint `/api/v1/screenings` es consumido por algún componente? No hay evidencia de consumidores en este repositorio.
5. [ASK USER] ¿Existen eventos o mensajes publicados/consumidos? El código no contiene mensajería; confirmar que no existen integraciones fuera de este código.
6. [TODO] No se ejecutó Maven ni se verificó el arranque de la aplicación. Las relaciones se basan en lectura estática del código.
7. [TODO] Versiones resueltas de dependencias: no se verificaron (dependencias gestionadas por `spring-boot-starter-parent` 3.4.3).
8. Limitación del análisis: el repositorio contiene un único test (`ScreeningPolicyTest.java`); no hay tests que confirmen las relaciones R5-R7 en tiempo de ejecución.
9. Limitación: los skills se referencian por SHA en el workflow, pero el directorio `.github/skills/` no está versionado en el commit analizado (`git status` muestra `??`). Las relaciones no dependen de esos skills.
10. Alcance: los workflows de `.github/workflows/` (generación y publicación de documentación) no se modelan. No forman parte del runtime de la aplicación; sus nombres de cuenta vienen de variables de repositorio que no están en el código.
11. [ASK USER] ¿`risk-screening` es un `Sistema` que agrupa otros componentes, o es solo el nombre de la aplicación? Esto resuelve P0.

## 6. Actualización y retirada

- Documento estable a reemplazar: `github:dsanchor/kb-risk-screening:docs/graph/RELATIONSHIPS.md`.
- Al cambiar el código, este documento debe regenerarse con el nuevo commit analizado. La extracción debe conservar su fecha solo si el commit y los hallazgos no cambian.
- Eliminar el repositorio o una relación requiere un proceso externo de reconciliación del grafo. Este documento no provoca borrado automático de nodos ni aristas en el grafo.
