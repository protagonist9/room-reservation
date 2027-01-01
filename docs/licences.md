# Third-party licences

Release v1.0.0 uses 100 dependencies. 87 of them are packaged in the release file. The other 13 are Spring Boot starters, which only point to other libraries. The file also contains `spring-boot-jarmode-tools` (Apache 2.0), added by the build. Libraries used only for tests are not listed.

| Licence | Dependencies | Which |
|---|---|---|
| Apache 2.0 | 80 | Spring, Tomcat, Hibernate, Flyway, Jackson, HikariCP, Micrometer and others |
| EDL 1.0 | 7 | `istack-commons-runtime`, `jakarta.activation-api`, `jakarta.xml.bind-api`, `angus-activation`, `jaxb-core`, `jaxb-runtime`, `txw2` |
| MIT | 3 | `checker-qual`, `jul-to-slf4j`, `slf4j-api` |
| EPL 2.0 or LGPL 2.1 | 2 | `logback-classic`, `logback-core` |
| EPL 2.0 or GPL 2 with Classpath Exception | 2 | `jakarta.annotation-api`, `jakarta.transaction-api` |
| EPL 1.0 or MPL 2.0 | 1 | `h2` |
| EDL 1.0 or EPL 2.0 | 1 | `jakarta.persistence-api` |
| BSD 3-Clause | 1 | `antlr4-runtime` |
| EPL 2.0 | 1 | `aspectjweaver` |
| BSD 2-Clause or CC0 | 1 | `HdrHistogram` |
| BSD 2-Clause | 1 | `postgresql` |

"or" means the library offers a choice of licences.

## Container images

| Image | Used for |
|---|---|
| `eclipse-temurin:21` | Java, to build and run the application |
| `postgres:17` | Database |

Both are public images. They contain an operating system with its own packages and licences, which are not listed here.

## Our own code

The repository has no licence file, so nobody outside the team has permission to reuse the code. The team can add one if it wants to allow that.

## Update this list

Run this after changing a dependency in `pom.xml`. The result is in `target/generated-sources/license/THIRD-PARTY.txt`.

```
./mvnw org.codehaus.mojo:license-maven-plugin:2.4.0:add-third-party -Dlicense.excludedScopes=test
```
