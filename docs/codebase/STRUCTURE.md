# Estructura del código

## 1) Mapa de primer nivel

| Ruta | Propósito | Evidencia |
|------|-----------|-----------|
| `pom.xml` | Descriptor Maven: parent Spring Boot, dependencias y plugin | pom.xml |
| `src/main/java/com/example/bank/risk/` | Código de producción (paquete base `com.example.bank.risk`) | árbol del scan |
| `src/main/resources/` | `application.properties` | árbol del scan |
| `src/test/java/com/example/bank/risk/` | Único test: `ScreeningPolicyTest` | árbol del scan |
| `.github/workflows/` | Workflows de CI: generación de esta documentación (`generate-codebase-knowledge.md` y su `.lock.yml` generado) y publicación en Azure Blob (`publish-codebase-docs.yml`) | git ls-files |
| `.github/aw/actions-lock.json` | Fichero de bloqueo de acciones del workflow (contenido no inspeccionado) | git ls-files |
| `.github/skills/` | Skills `acquire-codebase-knowledge` y `map-repository-relationships` usados por el workflow. No están versionados en el commit analizado | generate-codebase-knowledge.md:11-14; `git status` (`??`) |
| `.gitattributes` | Marca `.github/workflows/*.lock.yml` como generados | .gitattributes:1 |
| `docs/codebase/` | Destino de estos siete documentos (creado por el paso pre-agent) | generate-codebase-knowledge.md |
| `docs/graph/` | Destino de `RELATIONSHIPS.md` (creado por el paso pre-agent) | generate-codebase-knowledge.md:19 |

No hay `README`, PRD, TRD, ROADMAP ni SPEC en el repositorio. Ver CONCERNS.md para las preguntas de intención.

## 2) Puntos de entrada

- Entrada principal: `src/main/java/com/example/bank/risk/RiskApplication.java:6-8` (`@SpringBootApplication` y `main`).
- Entradas secundarias (workers, CLI, jobs): ninguna. Búsquedas de `@Scheduled` y `@Async` no devolvieron resultados.
- Selección de entrada: solo hay una clase con `main` (RiskApplication.java:8). No hay `start-class` ni `mainClass` en pom.xml (búsqueda sin resultados; plugin en pom.xml:13).
- Endpoints HTTP:
  - `POST /api/v1/screenings` (ScreeningController.java:20, 28-31)
  - `GET /api/v1/screenings/{id}` (ScreeningController.java:32-33)

## 3) Límites de módulo

Los paquetes son los observados en el árbol. No hay reglas de arquitectura documentadas [TODO].

| Paquete | Contenido observado | Dependencias observadas |
|---------|---------------------|-------------------------|
| `api` | `ScreeningController`, record `ScreeningRequest` | `domain`, `service` (ScreeningController.java:3-4) |
| `service` | `ScreeningService`, `ScreeningPolicy` | `client`, `domain`, `repository` (ScreeningService.java:3-5) |
| `repository` | `ScreeningRepository` (interfaz Spring Data JPA) | `domain` (ScreeningRepository.java:3) |
| `domain` | Entidad `Screening` y enum `Decision` | Solo JPA y tipos de la JDK (Screening.java:3-10) |
| `client` | `CustomerClient` y record `CustomerProfile` | `RestClient` de Spring y `HttpClient` de JDK (CustomerClient.java:3-9) |

## 4) Convenciones de nombres y organización

- Ficheros: un tipo público por fichero, con el mismo nombre que el tipo en PascalCase (por ejemplo `ScreeningService.java`).
- Paquetes: minúsculas por capa técnica (`api`, `service`, `repository`, `domain`, `client`). La organización es por capa, no por funcionalidad.
- Alias de importación: no aplica en Java. Las importaciones observadas son explícitas, sin comodines.
- Tests: mismo paquete base que el código, con sufijo `Test` (`ScreeningPolicyTest.java`).

## 5) Evidencia

- pom.xml
- src/main/java/com/example/bank/risk/RiskApplication.java
- src/main/java/com/example/bank/risk/api/ScreeningController.java
- src/main/java/com/example/bank/risk/service/ScreeningService.java
- src/main/resources/application.properties
- .gitattributes
