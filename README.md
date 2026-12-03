# ChessLibraries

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

## Требования

- Gradle Wrapper 9.6.0, поставляемый в этом репозитории.
- JDK для запуска Gradle; JVM target обеих библиотек — 17.
- Kotlin и Compose compiler plugin 2.2.10.
- Для `chessboardui`: AGP 9.4.1, Android SDK 36, минимальный Android API 24.

Для сборки Android-библиотеки задайте `ANDROID_HOME` в окружении Gradle и IDE либо создайте
локальный `chessboardui/local.properties` с `sdk.dir=/absolute/path/to/Android/Sdk`.
SDK-пути исключены из Git. Самостоятельная сборка `chesscore` через `-p chesscore` Android SDK
не требует. Для полного набора визуальных Android-тестов нужен эмулятор или устройство с API 26+.

## Первая сборка и публикация

Все команды выполняются из корня ChessLibraries. Сначала создайте публикацию ядра:

```shell
./gradlew -p chesscore build
./gradlew -p chesscore publishMavenJavaPublicationToLocalRepository
```

После этого можно собирать и публиковать библиотеку отрисовки:

```shell
./gradlew -p chessboardui testReleaseUnitTest assembleRelease
./gradlew -p chessboardui publishReleasePublicationToLocalRepository
```

Публикация сама не запускает тесты. Дополнительные проверки Android-библиотеки:

```shell
./gradlew -p chessboardui testDebugUnitTest
./gradlew -p chessboardui connectedDebugAndroidTest
```

Обе публикации формируются в `build/maven-repository/` этого проекта. Каталог исключён из Git.
После клонирования или его удаления публикацию ядра нужно сформировать до разрешения
зависимостей `chessboardui`. Простое создание JAR в `chesscore/build/libs/` её не заменяет:
нужны Maven-структура и метаданные публикации.

## Работа в IDE

После настройки Android SDK и первоначальной публикации ядра откройте корень ChessLibraries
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

Потребитель использует собственный Maven-каталог или Maven-сервис. Проверенные выпуски
переносятся туда из `build/maven-repository/` вместе с артефактами, архивами исходников, POM,
`.module` и контрольными суммами. Репозиторные метаданные обновляются согласованно с сохранением
сведений о ранее выпущенных версиях.

Изменения оформляются новой версией. Если новая версия `chessboardui` требует обновлённое ядро,
сначала опубликуйте ядро, обновите зависимость в UI-библиотеке, затем собирайте её выпуск.
Файлы ранее выпущенных версий сохраняются неизменными. Сборка и публикация в этом проекте
не обновляют файлы приложений-потребителей автоматически.

## Структура проекта

```text
ChessLibraries/
├── README.md
├── .gitignore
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
