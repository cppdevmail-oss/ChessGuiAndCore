# ChessGuiAndCore

[Русский](README_rus.md) | [English](README_en.md)

Две библиотеки с общим Git-репозиторием и собственным Gradle Wrapper:

| Библиотека | Назначение | Выпуск |
|---|---|---|
| [chesscore](chesscore/Readme.md) | Шахматные модели, интерфейсы позиции и текстовые парсеры | Kotlin/JVM JAR |
| [chessboardui](chessboardui/Readme.md) | Отрисовка доски на Android Compose и геометрия анимации | Android release AAR |

Обе имеют самостоятельные Gradle-сборки. Корневой `settings.gradle.kts` объединяет их через
`includeBuild` для работы в одном окне IDE. `chessboardui` использует опубликованный
`chesscore:0.1.0`; автоматическая подмена этой зависимости исходниками отключена в её
`configurations.configureEach`. Библиотеки не зависят от исходников, каталогов или сборки
какого-либо приложения-потребителя.

Далее описаны два сценария:

- [Сборка библиотек из исходников](#сборка-библиотек-из-исходников) — для тех, кто скачал этот
  репозиторий и хочет получить готовые выпуски или изменить библиотеки.
- [Передача и подключение готового выпуска](#передача-выпуска-потребителю) — для тех, кто хочет
  использовать библиотеки в своём проекте.

## Требования

- В репозитории есть Gradle Wrapper, настроенный на запуск Gradle 9.6.0. Устанавливать Gradle
  отдельно не требуется; при первом запуске Wrapper загрузит нужную версию, если её ещё нет
  в локальном кеше. Для загрузки нужен Интернет; последующие запуски используют загруженный Gradle.
- JDK для запуска Gradle; JVM target обеих библиотек — 17.
- Kotlin и Compose compiler plugin 2.2.10.
- Для `chessboardui`: AGP 9.4.1, Android SDK 36, минимальный Android API 24.

Для сборки Android-библиотеки задайте `ANDROID_HOME` в окружении Gradle и IDE либо создайте
локальный `chessboardui/local.properties` с `sdk.dir=/absolute/path/to/Android/Sdk`.
SDK-пути исключены из Git. Самостоятельная сборка `chesscore` через `-p chesscore` Android SDK
не требует. Для полного набора визуальных Android-тестов нужен эмулятор или устройство с API 26+.

JDK и Android SDK настраиваются отдельно от Wrapper. Эти требования относятся к сборке исходников
библиотек. Потребитель готовых JAR/AAR использует Gradle Wrapper своего проекта.

## Сборка библиотек из исходников

Все команды выполняются из корня этого репозитория — каталога с `gradlew`.

1. Настройте JDK. Для сборки `chessboardui` также настройте Android SDK, как описано выше.
2. Соберите и проверьте ядро:

   ```shell
   ./gradlew -p chesscore build
   ```

   Эта команда запускает unit-тесты ядра и создаёт JAR и архив исходников в `chesscore/build/libs/`.

3. Подготовьте локальную Maven-публикацию ядра:

   ```shell
   ./gradlew -p chesscore publishMavenJavaPublicationToLocalRepository
   ```

   Команда создаёт каталог `build/maven-repository/com/example/chessboard/chesscore/0.1.0/`
   с JAR, POM, Gradle Module Metadata (`.module`), архивом исходников и контрольными суммами.
   Здесь «публикация» означает создание файлов на вашем компьютере. Для этого используется
   [Maven Publish Plugin](https://docs.gradle.org/current/userguide/publishing_maven.html).

4. После публикации ядра соберите и проверьте библиотеку отрисовки:

   ```shell
   ./gradlew -p chessboardui testReleaseUnitTest assembleRelease
   ```

5. Подготовьте её Maven-публикацию:

   ```shell
   ./gradlew -p chessboardui publishReleasePublicationToLocalRepository
   ```

   В `build/maven-repository/com/example/chessboard/chessboardui/0.1.0/` появятся release AAR,
   POM, `.module`, архив исходников и контрольные суммы.

Если нужен только `chesscore`, достаточно шагов 1–3; Android SDK для них не требуется.

### Почему ядро публикуется перед сборкой chessboardui

В `chessboardui/build.gradle.kts` объявлена зависимость:

```kotlin
api("com.example.chessboard:chesscore:0.1.0")
```

До компиляции `chessboardui` Gradle должен найти указанный выпуск ядра, прочитать его метаданные
и получить необходимые файлы. Это и называется «разрешить зависимости». Такая подготовка может
потребоваться уже при синхронизации IDE.

В текущей конфигурации `chessboardui` ищет ядро в `build/maven-repository/` этого репозитория.
Обе библиотеки имеют самостоятельные сборки, а автоматическая подмена зависимости исходниками
отключена. Поэтому наличие исходников ядра рядом с UI-библиотекой само по себе не предоставляет
ей готовую зависимость. Обычный `build` создаёт JAR в `chesscore/build/libs/`, а отдельная команда
публикации размещает JAR и метаданные в Maven-структуре, которую использует потребитель.

После клонирования или удаления `build/maven-repository/` повторите публикацию ядра перед
синхронизацией или сборкой `chessboardui`. Этот выходной каталог исключён из Git.

### Дополнительные тесты библиотеки отрисовки

Команды публикации сами не запускают тесты. После подготовки ядра можно отдельно выполнить:

```shell
./gradlew -p chessboardui testDebugUnitTest
./gradlew -p chessboardui connectedDebugAndroidTest
```

## Работа в IDE

После настройки Android SDK и первоначальной публикации ядра откройте корень этого репозитория
и синхронизируйте Gradle. Исходники и тесты обеих библиотек доступны в одной рабочей области.
В корне нет приложения и общей задачи `build`; выбирайте задачи конкретной библиотеки:

```shell
./gradlew :chesscore:test
./gradlew :chessboardui:testDebugUnitTest :chessboardui:testReleaseUnitTest
```

Самостоятельные команды через `-p` также доступны. При проверке опубликованной зависимости:

```shell
./gradlew -p chessboardui dependencyInsight --configuration releaseRuntimeClasspath --dependency com.example.chessboard:chesscore
```

Должен выбираться Maven-модуль `com.example.chessboard:chesscore:0.1.0`.

## Передача выпуска потребителю

Этот раздел описывает подключение готовых библиотек к другому проекту. Если у вас уже есть
комплект Maven-публикаций, клонировать исходники и выполнять предыдущие команды не требуется.
Ниже приведён пример для Android-приложения с модулем `app` и настроенным Compose.

1. Получите готовый Maven-комплект от автора библиотек либо создайте его по разделу
   [сборки из исходников](#сборка-библиотек-из-исходников). В текущей схеме комплект — это содержимое
   `build/maven-repository/` проекта библиотек. Отдельный удалённый Maven-сервис здесь не настроен.
2. Создайте `local-maven/` в корне своего проекта и скопируйте туда содержимое комплекта,
   сохранив Maven-структуру каталогов. Для подключения обеих библиотек должны присутствовать
   выпуски и `chesscore`, и `chessboardui`:

   ```text
   MyApplication/
   ├── app/
   ├── local-maven/
   │   └── com/example/chessboard/
   │       ├── chesscore/0.1.0/…
   │       └── chessboardui/0.1.0/…
   └── settings.gradle.kts
   ```

   Копируйте весь комплект: артефакты JAR/AAR, POM, `.module`, архивы исходников и контрольные
   суммы. Репозиторные `maven-metadata.xml` и их контрольные суммы также сохраняются.

3. В `settings.gradle.kts` своего проекта укажите локальный каталог среди репозиториев:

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

   Путь `local-maven` задаётся относительно `settings.gradle.kts` потребителя. Зависимости
   Kotlin и Compose разрешаются через настроенные Maven Central и Google.

4. В `app/build.gradle.kts` добавьте нужные зависимости:

   ```kotlin
   dependencies {
       implementation("com.example.chessboard:chesscore:0.1.0")
       implementation("com.example.chessboard:chessboardui:0.1.0")
   }
   ```

   Сама `chessboardui` также объявляет зависимость от ядра: Gradle учитывает её через метаданные
   публикации. Указывать ядро явно полезно, когда код приложения непосредственно использует его API.

5. Синхронизируйте Gradle и соберите свой проект обычными командами. Для приложения из примера:

   ```shell
   ./gradlew :app:assembleDebug
   ```

Для `chessboardui` учитывайте совместимость Android SDK, JVM и Compose; параметры и пример
отрисовки приведены в [её руководстве](chessboardui/Readme.md#требования-и-зависимости).
Если нужен только `chesscore`, переносите только выпуск ядра и добавляйте только его зависимость.
Android SDK и Compose для ядра не требуются; `google()` также можно опустить в Kotlin/JVM-проекте.

Готовый `local-maven/` можно хранить в Git проекта-потребителя вместе с настройками зависимостей.
Тогда после клонирования этого проекта его разработчикам не нужно собирать библиотеки или
повторять их публикацию. Остальные зависимости разрешаются через настроенные репозитории.

### Обновление подключённого выпуска

Изменения оформляются новой версией. Если новая версия `chessboardui` требует обновлённое ядро,
сначала опубликуйте ядро, обновите зависимость в UI-библиотеке, затем собирайте её выпуск.
Перенесите новые публикации потребителю, обновите версии в его зависимостях и проверьте сборку.
При обновлении репозиторных метаданных сохраняйте сведения о ранее выпущенных версиях и
обновляйте соответствующие контрольные суммы.
Файлы ранее выпущенных версий сохраняются неизменными. Сборка и публикация в этом проекте
не обновляют файлы приложений-потребителей автоматически.

## Структура проекта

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
