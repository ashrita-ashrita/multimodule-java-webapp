# Multi-Module Spring Boot Application

A 5-module Maven/Spring Boot project (plus the parent POM = 6 modules total) implementing a simple Product CRUD API, structured for a Jenkins CI pipeline.

## Module Layout

```
multi-module-app/            <- parent (pom packaging, dependency management)
├── common-util/             <- DTOs (ProductDto, ApiResponse) + custom exceptions
├── entity-module/            <- JPA entity (Product)
├── repository-module/       <- Spring Data JPA repository
├── service-module/          <- business logic (ProductService / Impl)
├── api-module/               <- REST controllers + @SpringBootApplication (executable jar)
├── Jenkinsfile
├── .gitignore
└── pom.xml                  <- parent POM
```

Dependency direction: `api-module → service-module → repository-module → entity-module`, with `common-util` used by `service-module` and `api-module`.

Only `api-module` has the `spring-boot-maven-plugin` repackage execution, so only its jar is directly runnable with `java -jar`. The other 5 are plain library jars consumed via Maven's reactor.

## Prerequisites

- JDK 17+
- Maven 3.8+
- Git

## Build Locally

```bash
git clone <your-repo-url>
cd multi-module-app
mvn clean install
```

This compiles and tests all 5 modules in dependency order and produces:

```
api-module/target/api-module.jar
```

## Run

```bash
java -jar api-module/target/api-module.jar
```

App starts on `http://localhost:8080`. It uses an in-memory H2 database, so there's nothing to configure to try it out. H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:productdb`, user `sa`, blank password).

## Try the API

```bash
# Create
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","description":"15-inch","price":999.99,"quantity":10}'

# List all
curl http://localhost:8080/api/v1/products

# Get by id
curl http://localhost:8080/api/v1/products/1

# Update
curl -X PUT http://localhost:8080/api/v1/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop Pro","description":"16-inch","price":1299.99,"quantity":5}'

# Delete
curl -X DELETE http://localhost:8080/api/v1/products/1

# Search
curl "http://localhost:8080/api/v1/products/search?name=lap"
```

## Pushing to GitHub

```bash
cd multi-module-app
git init
git add .
git commit -m "Initial commit: multi-module Spring Boot app"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

## Jenkins Pipeline Setup

The included `Jenkinsfile` defines a declarative pipeline with stages: Checkout → Build → Test → Package → Archive.

1. **Install plugins** (if not already present): Pipeline, Git, Maven Integration, JUnit.
2. **Configure tools** under *Manage Jenkins → Tools*:
   - Add a JDK installation named exactly `JDK17`.
   - Add a Maven installation named exactly `Maven3`.
   (Names must match the `tools {}` block in the Jenkinsfile — change either side if you prefer different names.)
3. **Create the job**:
   - New Item → Pipeline (or Multibranch Pipeline if you want PR/branch builds automatically).
   - Under *Pipeline*, choose "Pipeline script from SCM", SCM = Git, point it at your GitHub repo URL and branch, script path = `Jenkinsfile`.
4. **Credentials**: if the repo is private, add GitHub credentials in Jenkins and select them in the job's SCM config.
5. **Run the build**. On success, the jar is archived and visible on the build page under "Build Artifacts" (`api-module/target/api-module.jar`), and JUnit results are visible under "Test Result".

### Webhook (optional, for auto-trigger on push)

In your GitHub repo: Settings → Webhooks → Add webhook → Payload URL `https://<your-jenkins-host>/github-webhook/`, content type `application/json`, event: "Just the push event". In the Jenkins job, enable "GitHub hook trigger for GITScm polling" under Build Triggers.

## Notes / Customizing for Production

- Swap H2 for MySQL/PostgreSQL: add the driver dependency to `api-module/pom.xml` and update `spring.datasource.*` in `application.properties`.
- Add more modules the same way: create a folder, give it a `pom.xml` with `<parent>` pointing at the root POM, add `<module>your-module</module>` to the root `pom.xml`'s `<modules>` list, and add it as a `<dependency>` wherever it's needed.
