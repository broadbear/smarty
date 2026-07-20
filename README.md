# smarty

Fuzzy logic library and Micronaut microservice in Kotlin.

A Java 17 runtime and local Gradle 8.8 distribution are bundled so the project can run even if Java is not installed system-wide.

## Project Structure & Key Files

```plaintext
smarty/
├── build.gradle.kts                   # Gradle build configuration with Kotlin, KAPT, and Micronaut dependencies
├── settings.gradle.kts                # Project name and build settings
├── gradle.properties                  # JVM arguments and Micronaut version pinning
├── gradlew / gradlew.bat              # Gradle wrapper scripts (auto-detects bundled JDK if system Java is missing)
├── jdk-17.0.19+10/                    # Bundled local Java 17 runtime
├── .gradle-dist/                      # Bundled local Gradle 8.8 distribution
└── src/
    └── main/
        ├── kotlin/
        │   ├── Application.kt         # Microservice entry point launching the Micronaut server (`run(*args)`)
        │   ├── FuzzyController.kt     # Micronaut HTTP REST controller exposing fuzzy logic evaluation endpoints
        │   └── Main.kt                # Core fuzzy logic library functions, data classes, relations, and CLI demos
        └── resources/
            ├── application.yml        # Micronaut configuration (server port 8080, application name, Netty settings)
            └── logback.xml            # Logging configuration for ConsoleAppender
```

### Key Files Description

- **`src/main/kotlin/Application.kt`**: The application bootstrap for the Micronaut microservice. Configured as `mainClass` in `build.gradle.kts` to start the embedded Netty HTTP server.
- **`src/main/kotlin/FuzzyController.kt`**: The HTTP controller mapped to `/fuzzy`. Defines endpoints for Gaussian evaluations (`/gaussian`), Bell evaluations (`/bell`), and fuzzy relations (`/relation`). Uses `@Serdeable` data classes (`MembershipResponse`, `RelationResponse`) for JSON serialization.
- **`src/main/kotlin/Main.kt`**: The domain engine containing the foundational fuzzy logic implementations:
  - **Interfaces & Classes**: `MF` interface, `Gaussian` and `Bell` membership data classes.
  - **Fuzzy Operations & Modifiers**: Functions for concentration (`con`), dilation (`dil`), complement (`not`), intersection (`and`), and union (`or`).
  - **Relations & Composition**: Implication relations (`mRelation`, `pRelation`, `bpRelation`, `dpRelation`), `maxMinComposition`, and the extension principle (`extension`).
  - **Visualization Demos**: ASCII plotting functions (`printGraph`, `printGraphs`, `printGraph2d`, `printMembershipByPoints`).
- **`src/main/resources/application.yml`**: Configures the Micronaut runtime environment, setting the application name to `smarty` and listening on HTTP port `8080`.
- **`build.gradle.kts`**: Defines the Kotlin JVM toolchain (17), Micronaut 4 framework plugins (`io.micronaut.application`), annotation processing (`kapt`), and serialization (`micronaut-serde-jackson`).

## Run as a Microservice

Use the Gradle wrapper to launch the Micronaut Netty HTTP server on port 8080:

- `./gradlew run`

### API Endpoints

Once running, you can evaluate fuzzy logic membership functions via HTTP GET requests:

#### Gaussian Membership

```bash
curl "http://localhost:8080/fuzzy/gaussian?x=10.0&c=50.0&sigma=20.0"
# Response: {"x":10.0,"membership":0.13533528,"type":"Gaussian"}
```

#### Bell Membership

```bash
curl "http://localhost:8080/fuzzy/bell?x=15.0&a=20.0&b=4.0&c=50.0"
# Response: {"x":15.0,"membership":0.011240517,"type":"Bell"}
```

#### Fuzzy Relations

```bash
curl "http://localhost:8080/fuzzy/relation?x=10.0&y=10.0&type=p"
# Response: {"x":10.0,"y":10.0,"result":0.13533528,"relation":"pRelation"}
```

## Test

- `./gradlew test`
