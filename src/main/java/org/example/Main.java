//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {

        }
    }
}
/*
# Maven — Complete Notes (Beginner → Advanced)

> Organized topic-wise. Each section contains explanation, examples, commands, best practices and quick reference.

---

# Table of Contents

1. Introduction to Maven
2. Maven Installation & Setup
3. Maven Project Structure
4. POM.xml (Project Object Model) — Deep Dive
5. Maven Coordinates (GAV)
6. Common Maven Commands (with examples)
7. Maven Dependencies (including transitive/exclusions/scopes)
8. Maven Build Lifecycle (phases & goals)
9. Maven Plugins (popular plugins + examples)
10. Maven Repositories & settings.xml
11. Maven Profiles (env-based builds)
12. Multi-Module Maven Projects
13. Maven Build Optimization & Troubleshooting
14. Using Maven with IDEs
15. Advanced Topics (BOM, Wrapper, Enforcer, Publishing, Custom Plugins)
16. Quick Reference / Cheatsheet
17. Further Reading & Resources

---

# 1. Introduction to Maven

**What is Maven?**
Apache Maven is a build automation and project management tool for Java (and JVM) projects. It standardizes builds using a Project Object Model (POM) and convention-over-configuration.

**Why use Maven?**

* Standard lifecycle and conventions reduce configuration.
* Dependency management and transitive dependency resolution.
* Build reproducibility and easy integration with CI.
* Plugins extensible for compilation, testing, packaging, deployment.

**How Maven works (high-level)**

* A `pom.xml` describes the project, its dependencies, build plugins and configuration.
* Maven resolves dependencies from repositories (local, central, remote).
* The build lifecycle runs phases (compile, test, package, install, deploy) which invoke plugin goals.

---

# 2. Maven Installation & Setup

**Install (Linux / macOS)**

* Download Apache Maven binary from the official site.
* Extract and place in `/opt/maven` or `/usr/local/apache-maven-x.y.z`.
* Add to PATH and set `M2_HOME` / `MAVEN_HOME`.

Example (`~/.bashrc` or `~/.zshrc`):

```bash
export M2_HOME=/usr/local/apache-maven-3.8.8
export MAVEN_HOME=$M2_HOME
export PATH=$M2_HOME/bin:$PATH
```

**Install (Windows)**

* Extract zip, set `MAVEN_HOME` system variable and append `%MAVEN_HOME%\bin` to `Path`.

**Check version**

```bash
mvn -version
```

**Maven directory layout (installation)**

* `bin/` — mvn launcher
* `conf/` — global `settings.xml`
* `lib/` — core libraries

---

# 3. Maven Project Structure

**Standard directory layout (convention):**

```
my-app/
  pom.xml
  src/
    main/
      java/           (application sources)
      resources/      (application resources)
    test/
      java/           (test sources)
      resources/      (test resources)
  target/            (build output)
```

**Why follow it?**
Tools (plugins) expect this structure; it reduces configuration.

---

# 4. POM.xml (Project Object Model) — Deep Dive

A minimal `pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.example</groupId>
  <artifactId>my-app</artifactId>
  <version>1.0.0</version>
</project>
```

**Important POM elements**

* `<modelVersion>` — usually 4.0.0
* `<groupId>` — organization/package id
* `<artifactId>` — project name
* `<version>` — project version
* `<packaging>` — jar, war, pom, etc. (default: jar)

**Useful sections**

* `<properties>` — central place for reusable variables (e.g., `maven.compiler.source`).
* `<dependencies>` — list of external libraries.
* `<dependencyManagement>` — centralize versions for child modules.
* `<build>` — plugins and build configuration.
* `<profiles>` — conditional builds.
* `<repositories>` / `<pluginRepositories>` — remote locations.

**Properties example**

```xml
<properties>
  <maven.compiler.source>11</maven.compiler.source>
  <maven.compiler.target>11</maven.compiler.target>
  <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>
```

**Build + Plugin example**

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-compiler-plugin</artifactId>
      <version>3.11.0</version>
      <configuration>
        <source>${maven.compiler.source}</source>
        <target>${maven.compiler.target}</target>
      </configuration>
    </plugin>
  </plugins>
</build>
```

---

# 5. Maven Coordinates (GAV)

**GAV = GroupId : ArtifactId : Version**

* `groupId`: uniquely identifies organization (e.g., `org.springframework`)
* `artifactId`: module/library name (e.g., `spring-core`)
* `version`: `1.2.3`, `1.0.0-SNAPSHOT` etc.

**Packaging**

* `jar`, `war`, `ear`, `pom` (for aggregator/parent POM)

**Versioning best practices**

* Use semantic versioning if possible.
* Use `-SNAPSHOT` for in-development versions (not stable) — Maven treats snapshots specially.

---

# 6. Maven Commands (quick reference with examples)

* `mvn validate` — validate project is correct and POM is OK.
* `mvn compile` — compile source code.
* `mvn test` — run unit tests (Surefire).
* `mvn package` — package compiled code (jar/war).
* `mvn install` — install to local repository (`~/.m2/repository`).
* `mvn deploy` — deploy to remote repository (CI/server).
* `mvn clean` — remove `target/`.
* `mvn site` — generate site documentation.

**Run a single goal**

```bash
mvn org.apache.maven.plugins:maven-compiler-plugin:3.11.0:compile
```

**Skip tests**

```bash
mvn package -DskipTests
```

**Run with debug output**

```bash
mvn -X package
```

---

# 7. Maven Dependencies

**Basic dependency**

```xml
<dependency>
  <groupId>org.apache.commons</groupId>
  <artifactId>commons-lang3</artifactId>
  <version>3.12.0</version>
</dependency>
```

**Transitive dependencies**

* If A depends on B and B depends on C, Maven will also bring C into your classpath automatically.
* Use `mvn dependency:tree` to view graph.

**Excluding transitive dependencies**

```xml
<dependency>
 <groupId>org.springframework</groupId>
 <artifactId>spring-web</artifactId>
 <version>5.3.25</version>
 <exclusions>
   <exclusion>
     <groupId>commons-logging</groupId>
     <artifactId>commons-logging</artifactId>
   </exclusion>
 </exclusions>
</dependency>
```

**Dependency scopes**

* `compile` (default) — required for compilation and runtime, included in consumers.
* `provided` — required for compilation but provided at runtime by container (e.g., servlet API in Tomcat).
* `runtime` — not needed for compilation but needed at runtime.
* `test` — only for testing (JUnit, etc.).
* `system` — like provided but you specify jar path; discouraged.
* `import` — used with dependencyManagement for BOM import.

**Example: multiple scopes**

```xml
<dependency>
  <groupId>junit</groupId>
  <artifactId>junit</artifactId>
  <version>4.13.2</version>
  <scope>test</scope>
</dependency>
```

**Useful dependency commands**

* `mvn dependency:tree` — show dependency tree.
* `mvn dependency:analyze` — detect unused/undeclared dependencies.
* `mvn dependency:copy-dependencies` — copy deps to a folder.

---

# 8. Maven Build Lifecycle

Maven defines lifecycles. The most important: **default** lifecycle.

**Common phases (default lifecycle)**

1. `validate` — validate POM and project
2. `compile` — compile source
3. `test` — run unit tests
4. `package` — package compiled code
5. `verify` — run checks (integration tests)
6. `install` — install to local repo
7. `deploy` — copy to remote repo

**Clean lifecycle**

* `pre-clean`, `clean`, `post-clean`

**Site lifecycle**

* phases: `site`, `site-deploy` etc.

**Goals vs Phases**

* A *phase* is part of the lifecycle; a *goal* is a specific task provided by a plugin.
* Running `mvn package` executes all phases up to and including `package`, invoking plugin goals bound to those phases.

**Binding plugin goals**

* In `pom.xml`, plugins may have `<executions>` binding goals to phases.

---

# 9. Maven Plugins

**What are plugins?**
Plugins are the workhorses — they provide *goals* that get executed in lifecycle phases.

**Build plugin vs reporting plugin**

* Build plugin: executed during normal build lifecycle (compiler, jar, surefire).
* Reporting plugin: generate reports used by `mvn site`.

**Popular plugins (examples)**

* `maven-compiler-plugin` — compile Java sources.

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-compiler-plugin</artifactId>
  <version>3.11.0</version>
  <configuration>
    <source>11</source>
    <target>11</target>
  </configuration>
</plugin>
```

* `maven-surefire-plugin` — run unit tests.

```xml
<plugin>
  <artifactId>maven-surefire-plugin</artifactId>
  <version>3.0.0-M8</version>
</plugin>
```

* `maven-jar-plugin` — create jars; configure manifest, main class.

```xml
<plugin>
 <artifactId>maven-jar-plugin</artifactId>
 <configuration>
   <archive>
     <manifest>
       <mainClass>com.example.Main</mainClass>
     </manifest>
   </archive>
 </configuration>
</plugin>
```

* `maven-war-plugin` — build WARs.
* `maven-dependency-plugin` — analyze/copy dependencies.
* `maven-site-plugin` — generate site.
* `maven-enforcer-plugin` — enforce rules (java version, banned dependencies).

**Customizing plugin execution**
Use `<executions>` to bind goals to phases and configure.

---

# 10. Maven Repositories & settings.xml

**Repository types**

* Local repo: `~/.m2/repository` — where Maven caches artifacts.
* Central repo: `https://repo.maven.apache.org/maven2` — default remote.
* Remote/private repo: Nexus, Artifactory — used by enterprises.

**settings.xml (user-level: ~/.m2/settings.xml)**
Used for user-specific configuration: mirrors, servers (credentials), proxies, localRepository override.

Example: setting mirror (to use a local Nexus mirror)

```xml
<settings>
  <mirrors>
    <mirror>
      <id>nexus</id>
      <mirrorOf>*</mirrorOf>
      <url>http://nexus.mycompany.com/repository/maven-public/</url>
    </mirror>
  </mirrors>
</settings>
```

**Servers (credentials for deploy)**

```xml
<servers>
  <server>
    <id>my-repo</id>
    <username>deploy-user</username>
    <password>secret</password>
  </server>
</servers>
```

**Proxies**
If behind corporate proxy, configure `<proxies>` in `settings.xml`.

**Note:** `pom.xml` should not contain credentials — use `settings.xml`.

---

# 11. Maven Profiles

**What are profiles?**
Profiles allow conditional configuration in POMs to customize builds for different environments (dev/test/prod), operating systems, JDKs, or by property activation.

**Profile example**

```xml
<profiles>
  <profile>
    <id>dev</id>
    <properties>
      <env>dev</env>
    </properties>
  </profile>
  <profile>
    <id>prod</id>
    <properties>
      <env>prod</env>
    </properties>
  </profile>
</profiles>
```

Activate via command line:

```bash
mvn package -Pprod
```

**Activation methods**

* By property: `<activation><property><name>some.prop</name></property></activation>`
* By JDK: `<activation><jdk>1.8</jdk></activation>`
* By OS: `<activation><os><name>Windows 10</name></os></activation>`
* Automatically via `settings.xml` using `<activeProfiles>`

**Use cases**

* Different dependency versions, plugin config, resource filtering.

---

# 12. Multi-Module Maven Projects

**Use-case**
Large projects split into smaller modules — one parent POM and multiple child modules.

**Parent POM (aggregator + inheritance)**

* Parent POM often uses `<packaging>pom</packaging>` and lists `<modules>`.

Example parent `pom.xml` (top-level):

```xml
<project>...
  <packaging>pom</packaging>
  <modules>
    <module>module-a</module>
    <module>module-b</module>
  </modules>
  <dependencyManagement>
    <!-- centrally manage versions -->
  </dependencyManagement>
</project>
```

**Child module `pom.xml`**

```xml
<parent>
  <groupId>com.example</groupId>
  <artifactId>parent-project</artifactId>
  <version>1.0.0</version>
</parent>
<artifactId>module-a</artifactId>
```

**Aggregation vs Inheritance**

* Aggregation (modules listed in parent `<modules>`): a single multi-module build that builds all modules together.
* Inheritance (child `<parent>`): children inherit configuration/plugins/dependencyManagement from parent.

**Building multi-module**
From parent directory: `mvn clean install` — builds all modules in correct order (based on inter-module dependencies).

**Dependency management**
Use `<dependencyManagement>` in parent to centralize versions — children declare dependencies without versions.

---

# 13. Maven Build Optimization & Troubleshooting

**Speeding up builds**

* Use `-T` for parallel builds: `mvn -T 1C package` (1 thread per CPU core) or `-T 4`.
* Use incremental builds where possible; avoid `clean` if not needed.
* Use dependency caching and local mirrors (Nexus/Artifactory).
* Avoid SNAPSHOTs in large builds when stability needed.

**Skipping tests selectively**

* `-DskipTests=true` — skip test execution but compile tests.
* `-Dmaven.test.skip=true` — skip test compilation and execution.

**Common errors & fixes**

* `Could not transfer artifact` — network/repository issue; check `settings.xml` proxy/mirror credentials.
* `Dependency resolution errors` — check versions and exclusions; run `mvn dependency:tree`.
* `Plugin not found` — plugin repository problem; ensure pluginRepositories or mirrors are correct.

**Debugging**

* `mvn -X` for debug logs.
* Use `mvn dependency:tree -Dverbose` to find conflicting versions.

---

# 14. Using Maven with IDEs

**IntelliJ IDEA**

* File → New → Project from Existing Sources → choose `pom.xml` or simply open the project.
* Use Maven tool window to run goals, reimport, and manage profiles.

**Eclipse**

* Use M2E plugin (Maven integration for Eclipse). Import → Existing Maven Project.

**VS Code**

* Use Extensions: "Maven for Java" by Microsoft, and Java Extension Pack.

**Tips**

* Always reimport/update project when pom changes (dependencies/plugins).
* Let IDE manage classpath from Maven; avoid manual library additions.

---

# 15. Advanced Topics

## BOM (Bill of Materials)

A BOM is a `pom` used to centralize dependency versions. Example: Spring Boot provides a BOM to import versions.

Use case:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>2.7.11</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Children can then depend on spring modules without specifying versions.

## Maven Wrapper (mvnw)

* Ensures consistent Maven version across developers/CI.
* Add wrapper: `mvn -N io.takari:maven:wrapper` (or use `mvn -N io.takari:maven-wrapper:0.5.6:wrapper`).
* Commit `mvnw`, `mvnw.cmd` and `.mvn/wrapper/*` to repo.

## Enforcer Plugin

Use to enforce JDK version, banned dependencies, or Maven version.

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-enforcer-plugin</artifactId>
  <version>3.2.1</version>
  <executions>
    <execution>
      <id>enforce</id>
      <goals><goal>enforce</goal></goals>
      <configuration>
        <rules>
          <requireJavaVersion>
            <version>[11,)</version>
          </requireJavaVersion>
        </rules>
      </configuration>
    </execution>
  </executions>
</plugin>
```

## Publishing to Private Repositories (Nexus/Artifactory)

* Configure `distributionManagement` in POM for `snapshot` and `release` repositories.
* Add credentials via `settings.xml` under `<servers>` with matching `id`.

Example `distributionManagement`:

```xml
<distributionManagement>
  <snapshotRepository>
    <id>nexus-snapshots</id>
    <url>http://nexus.mycompany.com/repository/maven-snapshots/</url>
  </snapshotRepository>
  <repository>
    <id>nexus-releases</id>
    <url>http://nexus.mycompany.com/repository/maven-releases/</url>
  </repository>
</distributionManagement>
```

Deploy with `mvn deploy` (credentials from `settings.xml`).

## Creating Custom Plugins (overview)

* Maven plugins are normal Java projects using `maven-plugin` packaging.
* Implement Mojos (goals) by extending `org.apache.maven.plugin.AbstractMojo` and use annotations (`@Mojo`).
* Use `maven-plugin-plugin` to generate plugin descriptor.

Example skeleton (Java):

```java
@Mojo(name = "sayhi")
public class HelloMojo extends AbstractMojo {
  public void execute() throws MojoExecutionException {
    getLog().info("Hello from custom plugin!");
  }
}
```

---

# 16. Quick Reference / Cheatsheet

* Maven home: `~/.m2` (local repo)
* Common commands: `mvn clean install`, `mvn package -DskipTests`, `mvn -T 1C install`
* View dependency tree: `mvn dependency:tree`
* Run single test class: `mvn -Dtest=MyTest test`
* Reimport in IDE when pom changes.

---

# 17. Further Reading & Resources

* Official Apache Maven docs: [https://maven.apache.org/](https://maven.apache.org/)
* Maven: The Complete Reference (book)
* Tutorials: Baeldung, Vogella
* Nexus/Artifactory docs for repository management

---

# Closing notes & Best Practices

* Prefer convention over configuration — follow standard layout.
* Use dependencyManagement/BOM to centralize versions.
* Avoid `system` scope and hard-coded credentials.
* Keep `settings.xml` for machine-specific settings (mirrors, credentials, proxies).
* Use Maven Wrapper for reproducible Maven versions in CI.

 */