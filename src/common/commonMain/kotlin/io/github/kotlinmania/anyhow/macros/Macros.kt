// port-lint: source macros.rs
package io.github.kotlinmania.anyhow.macros

private const val BAIL_TEMPLATE: String = "ret Err(anyhow(\$msg))"

private const val BAIL_TEMPLATE_1: String = "ret Err(anyhow(\$err))"

private const val BAIL_TEMPLATE_2: String = "ret Err(anyhow(\$fmt, \$(\$arg) *))"

private const val ENSURE_TEMPLATE: String = "\$ensure"

private const val ANYHOW_TEMPLATE: String = "mustUse({ val error = formatErr(formatArgs(\$msg)); error })"

private const val ANYHOW_TEMPLATE_1: String = "mustUse({ import kind.*; val error = when \$err { error -> (error).anyhowKind().new(error), }; error })"

private const val ANYHOW_TEMPLATE_2: String = "Error.msg(format(\$fmt, \$(\$arg) *))"

private const val ANYHOW_TEMPLATE_ALT: String = "{ val error = formatErr(formatArgs(\$msg)); error }"

private const val ANYHOW_TEMPLATE_1_ALT: String = "{ import kind.*; val error = when \$err { error -> (error).anyhowKind().new(error), }; error }"

private const val ANYHOW_TEMPLATE_2_ALT: String = "Error.msg(format(\$fmt, \$(\$arg) *))"

/**
 * Return early with an error.
 *
 * This macro is equivalent to
 * <code>return Err([anyhow($args\...)][anyhow])</code>.
 *
 * The surrounding function's or closure's return value is required to be
 * <code>Result&lt;_, [anyhow.Error][Error]&gt;</code>.
 *
 * # Example
 *
 * ```kotlin
 * if (!hasPermission(user, resource)) {
 *     bail("permission denied for accessing {}", resource)
 * }
 * ```
 *
 * ```kotlin
 * import anyhow.Result
 * import anyhow.bail
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 * import thiserror.Error
 *
 * public val MAX_DEPTH: Int = 1
 *
 * public sealed class ScienceError(public val value: Int) {
 *     @error("recursion limit exceeded")
 *     public data object RecursionLimitExceeded : ScienceError(0)
 *     @error("...")
 *     public data object More : ScienceError(Pair("", 1).second)
 *
 *     public fun toByte(): Byte = value.toByte()
 *
 *     public fun toUByte(): UByte = value.toUByte()
 *
 *     public fun toShort(): Short = value.toShort()
 *
 *     public fun toUShort(): UShort = value.toUShort()
 *
 *     public fun toInt(): Int = value
 *
 *     public fun toUInt(): UInt = value.toUInt()
 *
 *     public fun toLong(): Long = value.toLong()
 *
 *     public fun toULong(): ULong = value.toULong()
 * }
 *
 * internal fun main(): Result<Unit> {
 *     val depth = 0
 *     if (depth > MAX_DEPTH) {
 *         bail(ScienceError.RecursionLimitExceeded)
 *     }
 *     return RustResult.Ok(Unit)
 * }
 * ```
 */

public fun bail(msg: String = "", err: String = "", fmt: String = "", arg: String = ""): String =
    when {
        fmt.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$fmt" to fmt, "\$arg" to arg).fold(BAIL_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        msg.isNotEmpty() -> BAIL_TEMPLATE.replace("\$msg", msg)
        err.isNotEmpty() -> BAIL_TEMPLATE_1.replace("\$err", err)
        else -> ""
    }

internal fun ensure(ensure: String = ""): String =
    ENSURE_TEMPLATE.replace("\$ensure", ensure)

/**
 * Construct an ad-hoc error from a string or existing non-`anyhow` error
 * value.
 *
 * This evaluates to an [`Error`][Error]. It can take either just a
 * string, or a format string with arguments. It also can take any custom type
 * which implements `Debug` and `Display`.
 *
 * If called with a single argument whose type implements `std.error.Error`
 * (in addition to `Debug` and `Display`, which are always required), then that
 * Error impl's `source` is preserved as the `source` of the resulting
 * `anyhow.Error`.
 *
 * # Example
 *
 * ```kotlin
 * import anyhow.Result
 * import anyhow.anyhow
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 *
 * fun lookup(key: String): Result<V> {
 *     return if (key.length != 16) {
 *         return RustResult.Err(anyhow("key length must be 16 characters, got {:?}", key))
 *     }
 *     // ...
 * }
 * ```
 */

public fun anyhow(msg: String = "", err: String = "", fmt: String = "", arg: String = ""): String =
    when {
        fmt.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$fmt" to fmt, "\$arg" to arg).fold(ANYHOW_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        msg.isNotEmpty() -> ANYHOW_TEMPLATE.replace("\$msg", msg)
        err.isNotEmpty() -> ANYHOW_TEMPLATE_1.replace("\$err", err)
        else -> ""
    }

public fun anyhowMacro(msg: String = "", err: String = "", fmt: String = "", arg: String = ""): String =
    when {
        fmt.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$fmt" to fmt, "\$arg" to arg).fold(ANYHOW_TEMPLATE_2_ALT) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        msg.isNotEmpty() -> ANYHOW_TEMPLATE_ALT.replace("\$msg", msg)
        err.isNotEmpty() -> ANYHOW_TEMPLATE_1_ALT.replace("\$err", err)
        else -> ""
    }
