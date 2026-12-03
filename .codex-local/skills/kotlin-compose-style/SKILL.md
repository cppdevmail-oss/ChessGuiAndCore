---
name: kotlin-compose-style
description: Apply the user's Kotlin and Jetpack Compose conventions when writing or refactoring code. Prefer early returns, keep helper scope narrow, order declarations by visibility, require explicit event callbacks, and document public API contracts with KDoc.
---

# Kotlin and Compose Style

Follow these style rules for Kotlin and Compose code. Keep changes within the agreed scope and respect existing public API contracts.

## Early Return First

- Prefer early return over `if / else`.
- If that makes inline code noisy, extract a small local helper function and use early return there.
- Prefer the shape:

```kotlin
private fun resolveTitle(value: String?): String {
    if (value.isNullOrBlank()) {
        return "Untitled"
    }

    return value
}
```

- Avoid branching like:

```kotlin
if (value.isNullOrBlank()) {
    return "Untitled"
} else {
    return value
}
```

- Prefer a regular function body with early return over expression-bodied `= if (...)` helpers when the branch is non-trivial.
- Prefer initializing a mutable local with the default value and then overriding it in one `if` over a split inline `if/else` assignment.

Examples:

Prefer this:

```kotlin
private fun resolveOpacity(isEnabled: Boolean): Float {
    if (isEnabled) {
        return 1f
    }

    return 0.5f
}
```

Instead of:

```kotlin
private fun resolveOpacity(isEnabled: Boolean) = if (isEnabled) {
    1f
} else {
    0.5f
}
```

Prefer this:

```kotlin
var limit = 10
if (requestedLimit != null) {
    limit = requestedLimit
}
```

Instead of:

```kotlin
val limit = if (requestedLimit == null) {
    10
} else {
    requestedLimit
}
```

## Keep Scope Narrow

- If a function is only needed inside another function, define it inside that function.
- If a data class or other structure is only needed inside another function, define it inside that function.
- Prefer the narrowest reasonable scope so local helpers do not leak into file-level API.
- If indentation grows beyond 5 levels because of nesting, stop narrowing scope and move functions or structures out to file scope as `private`.
- Readability is more important than keeping everything local.

## Practical Rule

- File-level declarations are for things reused across multiple functions or needed as stable module-level entry points and helpers.
- Nested declarations are preferred when the logic is tightly bound to one function, one component, or one local operation.

## Declaration Visibility Order

- File-level Kotlin declarations should be ordered by decreasing visibility:
  1. public declarations
  2. internal declarations
  3. private declarations
- Apply this to functions and structural declarations such as classes, data classes, interfaces, enums, sealed types, and objects.
- Public declarations are the first thing a reader should see because they define the package/module contract.
- Internal declarations should follow public API when they are part of cross-file implementation inside the module.
- Private declarations should come after the public/internal entry points that use them.
- Constants and simple file-level values may be placed before the declarations that use them when that improves readability or avoids scattering small configuration values.
- Within the same visibility group, prefer ordering declarations from higher-level workflow to lower-level helpers.
- This rule applies to file-level declarations. Local helper functions, local data classes, and nested declarations should stay inside the function or type that owns them when they are not reused elsewhere.

## Event Callback Defaults

- Require callers to pass callbacks that handle user events, navigation, data changes, operation completion, results, or errors. Do not give these callbacks default values.
- Do not use no-op defaults such as `= {}` or `{ _ -> }` for event callbacks.
- If a callback is truly optional, allow a nullable callback with a `null` default only when its absence is a designed state. Handle that absence explicitly by hiding or disabling the action, or by intentionally skipping an optional follow-up action.
- Do not make a callback nullable merely to avoid requiring it at the call site.
- This rule does not apply to `@Composable` parameters that provide optional UI content, such as `actions: @Composable () -> Unit = {}`. These are UI slots, not event handlers.
- Report existing no-op event callback defaults as cleanup candidates. Change them only within the agreed scope and compatibility requirements of the existing public API.

## Lazy Compose Containers

- Do not use `LazyColumn`, `LazyRow`, lazy grids, or other lazy containers by default merely because content must scroll.
- For bounded or paginated UI content, prefer a regular layout such as `Column` with `verticalScroll`.
- Be especially conservative with lazy containers as the top-level content container of a component.
- Keep one clear scroll owner for each axis. Avoid nesting scroll containers that use the same axis unless the interaction has been explicitly designed and tested.
- Before introducing a top-level lazy container, verify that virtualization is materially needed because the collection is large, unbounded, or cannot reasonably be paginated.
- Consider lazy-item lifecycle behavior: items may leave composition and be recreated. Do not keep important screen or item state only inside a lazy item unless it has a stable key and an appropriate external or saveable owner.
- For UI containing canvases, expandable sections, gesture-sensitive content, or nested scrolling components, prefer a regular scrolling container unless a lazy layout has a clear demonstrated benefit.
- If a lazy container is selected, explain the reason in the implementation plan and include tests for the relevant scrolling and state-preservation behavior.

## Compose UI Test Assertion Imports

- Call `assertExists()` and `assertDoesNotExist()` directly on `SemanticsNodeInteraction` when provided as member functions by the Compose test API in use.
- Do not add extension imports for member assertions. In particular, do not add `import androidx.compose.ui.test.assertExists` or `import androidx.compose.ui.test.assertDoesNotExist` when using those assertion members.

## Public API KDoc

- Public Kotlin declarations that form a package or module interaction contract must have KDoc before they are added or materially changed.
- Treat public top-level functions, public interfaces, public data classes, public exceptions, and public adapter/service entry points as API contracts when they are called from another package, module, or architectural layer.
- The KDoc should explain:
  - what the function or declaration does
  - each input parameter
  - examples for non-obvious parameter formats
  - the returned value
  - which domain, validation, or parsing exceptions can be thrown
- If a function intentionally lets collaborator exceptions pass through, document that explicitly instead of implying that only local exceptions are possible.
- Do not add noisy KDoc to private helpers or obvious local implementation details.
- Prefer precise contract comments over broad descriptions such as "parses data" or "handles input".

Example:

```kotlin
/** Converts textual item counts to validated integer values. */
interface CountParser {
    /**
     * Parses a non-negative decimal item count.
     *
     * @param token decimal digits without a sign or whitespace, for example `"42"`.
     * @return the parsed count, including zero.
     * @throws IllegalArgumentException when the token is invalid or the value exceeds [Int.MAX_VALUE].
     */
    fun parseItemCount(token: String): Int
}
```

## New File Header

- Every newly created source file must start with a file-level comment immediately after the `package` line.
- The header comment is a local contract for the file and must stay concise, specific, and useful during future edits.
- The header comment must explain:
  - why the file exists
  - what kinds of code belong in the file
  - what kinds of code should not be added to the file
- Include a validation date in the header comment.
- Apply this rule to all new project files created during implementation unless the user says otherwise.
