/*
 * File role: opens the two independent library builds in a shared Gradle workspace.
 * Keep consumer applications and their artifact repositories outside this workspace.
 * Validation date: 2026-12-03.
 */

rootProject.name = "ChessLibraries"
includeBuild("chesscore")
includeBuild("chessboardui")
