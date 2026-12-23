# Stack tecnológico

Código analizado: `4839209` (rama `main`). Skill configurado: `0205208ddd355a41ddf4936838748f74047f08fa`.

## 1) Resumen de runtime

| Área | Valor | Evidencia |
|------|-------|-----------|
| Lenguaje principal | Java 17 (`java.version`) | pom.xml:5 |
| Runtime + versión | Java 17 declarado. JDK instalado en CI o despliegue: [TODO] no verificado | pom.xml:5 |
| Framework base | Spring Boot 3.4.3 (vía `spring-boot-starter-parent`) | pom.xml:3 |
| Gestor de paquetes / build | Maven (`pom.xml`). No hay wrapper `mvnw` versionado | pom.xml; `git ls-files` sin `mvnw` |
| Plugin de build | `spring-boot-maven-plugin` | pom.xml:13 |

## 2) Dependencias de producción

Las versiones no están fijadas en el POM; las gestiona el parent 3.4.3. Las versiones resueltas son [TODO] porque Maven no se ejecutó en este análisis.

| Dependencia | Versión | Rol en el sistema | Evidencia |
|-------------|---------|-------------------|-----------|
| spring-boot-starter-web | gestionada por parent | API REST (Spring MVC) y `RestClient` saliente | pom.xml:7 |
| spring-boot-starter-data-jpa | gestionada por parent | Persistencia JPA/Hibernate | pom.xml:8 |
| spring-boot-starter-validation | gestionada por parent | Bean Validation en el DTO de entrada | pom.xml:9 |
| h2 (scope `runtime`) | gestionada por parent | Base de datos embebida en fichero | pom.xml:10 |

## 3) Herramientas de desarrollo

| Herramienta | Propósito | Evidencia |
|-------------|-----------|-----------|
| spring-boot-starter-test (scope `test`) | JUnit 5 y AssertJ | pom.xml:11; src/test/java/com/example/bank/risk/ScreeningPolicyTest.java:3,8 |
| Linter / formateador | Ninguno configurado | Scan: "No linting or formatting config files found" |
| Cobertura | Ninguna configurada (sin JaCoCo) | pom.xml:1-14 |

## 4) Comandos clave

Son comandos estándar de Maven. No se ejecutaron en este análisis, así que están sin verificar.

```bash
mvn test                  # [TODO] no ejecutado: verificar
mvn spring-boot:run       # [TODO] no ejecutado: verificar (plugin en pom.xml:13)
mvn package               # [TODO] no ejecutado: verificar
```

Lint y formato: [TODO] no hay configuración.

## 5) Entorno y configuración

- Fuentes de configuración: `src/main/resources/application.properties` (líneas 1-6).
- Puerto HTTP: 8103 (application.properties:2).
- Base de datos: H2 en fichero relativo `./data/risk-screening` (application.properties:3).
- Variables de entorno leídas por el código: ninguna directa. Una búsqueda de `getenv` y `System.getProperty` en `src/` no devolvió resultados.
- Propiedad de configuración requerida: `bank.services.customer-url`, inyectada con `@Value` (src/main/java/com/example/bank/risk/client/CustomerClient.java:16). Valor por defecto: `http://localhost:8101` (application.properties:6).
- Mecanismo de sobrescritura por entorno: [TODO] no definido en el repositorio.
- `.env.example` o equivalentes: no existen.

## 6) Evidencia

- pom.xml
- src/main/resources/application.properties
- src/main/java/com/example/bank/risk/client/CustomerClient.java
- .github/workflows/generate-codebase-knowledge.md (define el skill configurado en la línea 12)
