# Stack tecnológico

Código analizado: `d226035b9bfaae3d2c8a6c6a25d15f5a3f88e8e2` (rama `main`). Skills configurados en `.github/workflows/generate-codebase-knowledge.md`: `acquire-codebase-knowledge` `0205208ddd355a41ddf4936838748f74047f08fa` (línea 12); `map-repository-relationships` `7f808993b0ff251abd0afcbaa300796fd08dff18` (línea 14).

## 1) Resumen de runtime

| Área | Valor | Evidencia |
|------|-------|-----------|
| Lenguaje principal | Java 17 (`java.version`) | `pom.xml:5` |
| Runtime + versión | Java 17 declarado. JDK instalado en CI o despliegue: [TODO] no verificado | `pom.xml:5` |
| Framework base | Spring Boot 3.4.3 (vía `spring-boot-starter-parent`) | `pom.xml:3` |
| Gestor de paquetes / build | Maven. No hay wrapper `mvnw` ni `mvnw.cmd` en la raíz | `pom.xml`; ausencia de `mvnw` |
| Plugin de build | `spring-boot-maven-plugin` | `pom.xml:13` |

## 2) Dependencias de producción

Las versiones no están fijadas en el POM; las gestiona el parent 3.4.3. Las versiones resueltas son [TODO] porque Maven no se ejecutó en este análisis.

| Dependencia | Versión | Rol en el sistema | Evidencia |
|-------------|---------|-------------------|-----------|
| `spring-boot-starter-web` | gestionada por parent | API REST (Spring MVC) y `RestClient` saliente | `pom.xml:7` |
| `spring-boot-starter-data-jpa` | gestionada por parent | Persistencia JPA/Hibernate | `pom.xml:8` |
| `spring-boot-starter-validation` | gestionada por parent | Bean Validation en el DTO de entrada | `pom.xml:9` |
| `h2` (scope `runtime`) | gestionada por parent | Base de datos embebida | `pom.xml:10` |

## 3) Herramientas de desarrollo

| Herramienta | Propósito | Evidencia |
|-------------|-----------|-----------|
| `spring-boot-starter-test` (scope `test`) | JUnit 5 y AssertJ | `pom.xml:11`; `src/test/java/com/example/bank/risk/ScreeningPolicyTest.java:3` |
| Linter / formateador | No hay configuración en el repositorio | Scan: "No linting or formatting config files found in project root" |
| Cobertura | No configurada (sin JaCoCo en `pom.xml`) | `pom.xml` |
| GitHub Actions (CI, fuera del runtime) | Generación y publicación de documentación | `.github/workflows/generate-codebase-knowledge.md`; `.github/workflows/publish-codebase-docs.yml` |

## 4) Comandos clave

No se ejecutó Maven en este análisis (la ejecución de comandos fue denegada por el entorno); los comandos son estándar y quedan sin verificar.

```bash
mvn test                  # [TODO] no ejecutado: verificar
mvn spring-boot:run       # [TODO] no ejecutado: verificar (plugin en pom.xml:13)
mvn package               # [TODO] no ejecutado: verificar
```

Lint y formato: no hay configuración en el repositorio.

## 5) Entorno y configuración

- Fuentes de configuración: `src/main/resources/application.properties` (líneas 1-6). Claves verificadas: `spring.application.name=risk-screening`, `server.port=8103`, `spring.datasource.url=jdbc:h2:file:./data/risk-screening`, `spring.jpa.hibernate.ddl-auto=update`, `spring.jpa.open-in-view=false` y `bank.services.customer-url`. El fichero no define claves de credenciales.
- Propiedad de configuración requerida: `bank.services.customer-url`, inyectada con `@Value` (`src/main/java/com/example/bank/risk/client/CustomerClient.java:16`). Está definida en `application.properties:6` con un valor local; el código no define valor por defecto.
- Variables de entorno leídas por el código: ninguna. Búsqueda de `getenv` y `System.getProperty` en `src/` sin resultados.
- Mecanismo de sobrescritura por entorno: [TODO] no verificado. El valor de despliegue de `bank.services.customer-url` no está en el repositorio.
- `.env.example` o equivalentes: no existen.

## 6) Evidencia

- `pom.xml`
- `src/main/java/com/example/bank/risk/client/CustomerClient.java`
- `src/main/resources/application.properties` (claves verificadas en la sección 5)
- `.github/workflows/generate-codebase-knowledge.md` (skills en las líneas 12 y 14)
- `.github/workflows/publish-codebase-docs.yml`
