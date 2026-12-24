# Estructura del código

Código analizado: `d226035b9bfaae3d2c8a6c6a25d15f5a3f88e8e2`.

## 1) Mapa de primer nivel

| Ruta | Propósito | Evidencia |
|------|-----------|-----------|
| `pom.xml` | Descriptor Maven: parent Spring Boot, dependencias y plugin | `pom.xml` |
| `src/main/java/com/example/bank/risk/` | Código de producción (paquete base `com.example.bank.risk`) | árbol de `src/` |
| `src/main/resources/` | Contiene `application.properties` con la configuración de la aplicación: nombre, puerto, datasource H2, `ddl-auto=update` y `bank.services.customer-url` | `src/main/resources/application.properties:1-6` |
| `src/test/java/com/example/bank/risk/` | Único test: `ScreeningPolicyTest.java` | árbol de `src/` |
| `.github/workflows/` | Generación de esta documentación (`generate-codebase-knowledge.md` y su `.lock.yml` generado) y publicación en Azure Blob (`publish-codebase-docs.yml`) | `git ls-files .github` |
| `.github/aw/actions-lock.json` | Fichero de bloqueo de acciones del workflow. Contenido no inspeccionado | `git ls-files .github` |
| `.github/skills/` | Skills `acquire-codebase-knowledge` y `map-repository-relationships` usados por el workflow. No están versionados en el commit analizado (`git status` muestra `??`) | `.github/workflows/generate-codebase-knowledge.md:12, 14`; `git status` |
| `.gitattributes` | Marca `.github/workflows/*.lock.yml` como generados | `.gitattributes:1` |
| `docs/codebase/` | Siete documentos de conocimiento del código | `docs/codebase/` |
| `docs/graph/` | `RELATIONSHIPS.md` | `docs/graph/RELATIONSHIPS.md` |

No hay `README`, PRD, TRD, ROADMAP, SPEC ni DESIGN en el repositorio. Las preguntas de intención quedan marcadas en `CONCERNS.md`.

## 2) Puntos de entrada

- Entrada principal: `src/main/java/com/example/bank/risk/RiskApplication.java:6-8` (`@SpringBootApplication` y `main`).
- Entradas secundarias (workers, CLI, jobs): ninguna. Búsquedas de `@Scheduled` y `@Async` en `src/` sin resultados.
- Selección de entrada: solo hay una clase con `main`. El `pom.xml` no declara `mainClass` ni `start-class`.
- Endpoints HTTP:
  - `POST /api/v1/screenings` (`ScreeningController.java:28-31`)
  - `GET /api/v1/screenings/{id}` (`ScreeningController.java:32-33`)

## 3) Límites de módulo

Los paquetes son los observados en el árbol. No hay reglas de arquitectura documentadas: [TODO].

| Paquete | Contenido observado | Dependencias observadas |
|---------|---------------------|-------------------------|
| `api` | `ScreeningController`, record `ScreeningRequest` | `domain`, `service` (`ScreeningController.java:3-4`) |
| `service` | `ScreeningService`, `ScreeningPolicy` | `client`, `domain`, `repository` (`ScreeningService.java:3-5`) |
| `repository` | `ScreeningRepository` (interfaz Spring Data JPA) | `domain` (`ScreeningRepository.java:3`) |
| `domain` | Entidad `Screening` y enum `Decision` | Solo JPA y tipos de la JDK (`Screening.java:3-10`) |
| `client` | `CustomerClient` y record `CustomerProfile` | `RestClient` de Spring y `HttpClient` de JDK (`CustomerClient.java:3-9`) |

## 4) Convenciones de nombres y organización

- Ficheros: un tipo público por fichero, con el mismo nombre que el tipo (por ejemplo `ScreeningService.java`).
- Paquetes: minúsculas por capa técnica (`api`, `service`, `repository`, `domain`, `client`). La organización es por capa, no por funcionalidad.
- Imports: explícitos, sin comodines en `src/`.
- Tests: mismo paquete base que el código, con sufijo `Test` (`ScreeningPolicyTest.java`).

## 5) Evidencia

- `pom.xml`
- `src/main/java/com/example/bank/risk/RiskApplication.java`
- `src/main/java/com/example/bank/risk/api/ScreeningController.java`
- `src/main/java/com/example/bank/risk/service/ScreeningService.java`
- `src/main/resources/application.properties`
- `.gitattributes`
