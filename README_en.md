# ChessGuiAndCore

[Русский](README_rus.md) | [English](README_en.md)

Two libraries sharing a Git repository and a Gradle Wrapper:

| Library | Purpose | Artifact |
|---|---|---|
| [chesscore](chesscore/Readme.md) | Chess models, position interfaces, and text parsers | Kotlin/JVM JAR |
| [chessboardui](chessboardui/Readme.md) | Android Compose board rendering and animation geometry | Android release AAR |

Each library has an independent Gradle build. The root `settings.gradle.kts` combines them
through `includeBuild` so both can be worked on in one IDE window. `chessboardui` uses the
published `chesscore:0.1.0`; its `configurations.configureEach` block disables automatic
substitution of that dependency with local sources. The libraries do not depend on the
sources, directories, or build of any consuming application.

Two workflows are described below:

- [Building the libraries from source](#building-the-libraries-from-source) — for those who
  have downloaded this repository and want to produce releases or modify the libraries.
- [Delivering and using a ready-made release](#delivering-a-release-to-a-consumer) — for those
  who want to use the libraries in their own project.

## Requirements

- This repository includes a Gradle Wrapper configured to run Gradle 9.6.0. A separate Gradle
  installation is unnecessary; on the first run, the Wrapper downloads the required version
  if it is not already cached locally. Downloading requires Internet access; subsequent runs
  reuse the downloaded Gradle distribution.
- A JDK to run Gradle; both libraries target JVM 17.
- Kotlin and Compose compiler plugin 2.2.10.
- For `chessboardui`: AGP 9.4.1, Android SDK 36, minimum Android API 24.

To build the Android library, set `ANDROID_HOME` in the environment used by Gradle and the IDE,
or create a local `chessboardui/local.properties` with `sdk.dir=/absolute/path/to/Android/Sdk`.
SDK paths are excluded from Git. Building `chesscore` independently with `-p chesscore` does not
require the Android SDK. The complete visual Android test suite requires an emulator or device
running API 26 or higher.

The JDK and Android SDK are configured separately from the Wrapper. These requirements apply
to building the library sources. Consumers of ready-made JAR/AAR files use their own project's
Gradle Wrapper.

## Building the libraries from source

Run all commands from this repository's root — the directory containing `gradlew`.

1. Configure the JDK. To build `chessboardui`, also configure the Android SDK as described above.
2. Build and test the core library:

   ```shell
   ./gradlew -p chesscore build
   ```

   This command runs the core unit tests and creates the JAR and source archive in `chesscore/build/libs/`.

3. Prepare the core library's local Maven publication:

   ```shell
   ./gradlew -p chesscore publishMavenJavaPublicationToLocalRepository
   ```

   The command creates `build/maven-repository/com/example/chessboard/chesscore/0.1.0/`
   containing the JAR, POM, Gradle Module Metadata (`.module`), source archive, and checksums.
   Here, “publication” means creating files on your own computer. This uses the
   [Maven Publish Plugin](https://docs.gradle.org/current/userguide/publishing_maven.html).

4. After publishing the core, build and test the rendering library:

   ```shell
   ./gradlew -p chessboardui testReleaseUnitTest assembleRelease
   ```

5. Prepare its Maven publication:

   ```shell
   ./gradlew -p chessboardui publishReleasePublicationToLocalRepository
   ```

   The release AAR, POM, `.module`, source archive, and checksums will appear in
   `build/maven-repository/com/example/chessboard/chessboardui/0.1.0/`.

If you only need `chesscore`, steps 1–3 are sufficient; they do not require the Android SDK.

### Why the core is published before building chessboardui

`chessboardui/build.gradle.kts` declares this dependency:

```kotlin
api("com.example.chessboard:chesscore:0.1.0")
```

Before compiling `chessboardui`, Gradle must locate the specified core release, read its metadata,
and obtain the required files. This is called “resolving dependencies.” This preparation may
already be required during IDE synchronization.

In the current configuration, `chessboardui` looks for the core in this repository's
`build/maven-repository/`. The libraries have independent builds, and automatic dependency
substitution with sources is disabled. Having the core sources next to the UI library therefore
does not by itself supply the ready-made dependency. A regular `build` creates the JAR in
`chesscore/build/libs/`, while a separate publication command places the JAR and metadata into
the Maven directory structure used by the consumer.

After cloning the repository or deleting `build/maven-repository/`, publish the core again
before synchronizing or building `chessboardui`. This output directory is excluded from Git.

### Additional tests for the rendering library

Publication commands do not run tests themselves. Once the core is prepared, you can run:

```shell
./gradlew -p chessboardui testDebugUnitTest
./gradlew -p chessboardui connectedDebugAndroidTest
```

## Working in the IDE

After configuring the Android SDK and initially publishing the core, open this repository's
root and synchronize Gradle. Both libraries' sources and tests are available in one workspace.
There is no application or shared `build` task at the root; select tasks for a specific library:

```shell
./gradlew :chesscore:test
./gradlew :chessboardui:testDebugUnitTest :chessboardui:testReleaseUnitTest
```

Independent commands using `-p` are also available. To inspect the published dependency:

```shell
./gradlew -p chessboardui dependencyInsight --configuration releaseRuntimeClasspath --dependency com.example.chessboard:chesscore
```

The selected component should be the Maven module `com.example.chessboard:chesscore:0.1.0`.

## Delivering a release to a consumer

This section describes adding the ready-made libraries to another project. If you already have
a set of Maven publications, you do not need to clone the sources or run the preceding commands.
The example below assumes an Android application with an `app` module and Compose configured.

1. Obtain a ready-made Maven distribution from the library author, or create one by following
   [building from source](#building-the-libraries-from-source). In the current workflow, this
   distribution is the contents of the library project's `build/maven-repository/`. A separate
   remote Maven service is not configured here.
2. Create `local-maven/` at your own project's root and copy the distribution contents into it,
   preserving the Maven directory structure. To use both libraries, releases of both `chesscore`
   and `chessboardui` must be present:

   ```text
   MyApplication/
   ├── app/
   ├── local-maven/
   │   └── com/example/chessboard/
   │       ├── chesscore/0.1.0/…
   │       └── chessboardui/0.1.0/…
   └── settings.gradle.kts
   ```

   Copy the complete distribution: JAR/AAR artifacts, POMs, `.module` files, source archives,
   and checksums. Preserve the repository's `maven-metadata.xml` files and their checksums too.

3. Add the local directory to the repositories in your project's `settings.gradle.kts`:

   ```kotlin
   dependencyResolutionManagement {
       repositories {
           google()
           mavenCentral()
           maven {
               url = uri("local-maven")
           }
       }
   }
   ```

   The `local-maven` path is relative to the consumer's `settings.gradle.kts`. Kotlin and Compose
   dependencies are resolved through the configured Maven Central and Google repositories.

4. Add the required dependencies to `app/build.gradle.kts`:

   ```kotlin
   dependencies {
       implementation("com.example.chessboard:chesscore:0.1.0")
       implementation("com.example.chessboard:chessboardui:0.1.0")
   }
   ```

   `chessboardui` also declares its own dependency on the core; Gradle accounts for it through
   the publication metadata. Declaring the core explicitly is useful when application code
   directly uses its API.

5. Synchronize Gradle and build your project using its normal commands. For the example application:

   ```shell
   ./gradlew :app:assembleDebug
   ```

For `chessboardui`, ensure Android SDK, JVM, and Compose compatibility; the requirements and a
rendering example are provided in [its guide](chessboardui/Readme.md#требования-и-зависимости).
If you only need `chesscore`, transfer only the core release and add only its dependency.
The core does not require the Android SDK or Compose; `google()` can also be omitted in a Kotlin/JVM project.

You can track the ready-made `local-maven/` in the consuming project's Git repository alongside
its dependency settings. Developers cloning that project will then have no need to build the
libraries or repeat their publication. Other dependencies are resolved through the configured repositories.

### Updating a consumed release

Changes are released under a new version. If a new `chessboardui` version requires an updated
core, publish the core first, update the UI library's dependency, and then build its release.
Transfer the new publications to the consumer, update the versions in its dependencies, and
verify the build. When updating repository metadata, preserve information about previously
released versions and update the corresponding checksums.
Files belonging to previously released versions remain unchanged. Building and publishing
in this project does not automatically update files in consuming applications.

## Project structure

```text
ChessGuiAndCore/
├── README_rus.md
├── README_en.md
├── .gitignore
├── .codex-local/skills/
│   ├── ai-collaboration/SKILL.md
│   ├── feature-workflow/SKILL.md
│   └── kotlin-compose-style/SKILL.md
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   └── gradle-wrapper.properties
├── chesscore/
│   ├── settings.gradle.kts
│   ├── build.gradle.kts
│   ├── Readme.md
│   └── src/
└── chessboardui/
    ├── settings.gradle.kts
    ├── build.gradle.kts
    ├── gradle.properties
    ├── Readme.md
    └── src/
```
