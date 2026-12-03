/*
 * File role: configures the Android board library and chesscore from this workspace's publication output.
 * Keep application modules and application-specific repositories outside this build.
 * Validation date: 2026-12-03.
 */

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository {
                maven {
                    name = "localChesscore"
                    url = uri("../build/maven-repository")
                }
            }
            filter {
                includeModule("com.example.chessboard", "chesscore")
            }
        }
    }
}

rootProject.name = "chessboardui"
