package io.github.kotlinmania.anyhow

import io.github.kotlinmania.anyhow.error.msg
import io.github.kotlinmania.rustlang.core.fmt.Arguments
import io.github.kotlinmania.rustlang.core.fmt.format
import io.github.kotlinmania.rustlang.core.error.Error as StdError

public interface StdError {
    public fun source(): StdError? = null
}

/**
 * `Result<T, Error>`
 *
 * This is a reasonable return type to use throughout your application but also
 * for `fun main`; if you do, failures will be printed along with any
 * [context][Context] and a backtrace if one was captured.
 *
 * `anyhow.Result` may be used with one *or* two type parameters.
 *
 * ```kotlin
 * internal fun demo1(): Result<T, Error> {}
 *
 * // ^ equivalent to std.result.Result<T, anyhow.Error>
 * internal fun demo2(): Result<T, OtherError> {}
 *
 * // ^ equivalent to std.result.Result<T, OtherError>
 * ```
 *
 * # Example
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 * import io.github.kotlinmania.rustlang.core.result.Result.Err
 * import io.github.kotlinmania.rustlang.std.fs.readToString
 * import serdejson.fromStr
 *
 * fun main(): Result<Unit, Error> {
 *     val config = when (val tryResult = readToString("cluster.json")) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err<Unit, Error>(tryResult.errValue()) }
 *     val map: ClusterMap = when (val tryResult = fromStr(config)) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err<Unit, Error>(tryResult.errValue()) }
 *     println("cluster info: $map")
 *     return RustResult.Ok<Unit, Error>(Unit)
 * }
 * return RustResult.Ok<Unit, Error>(Unit)
 * ```
 */
public typealias Result<T, E> = io.github.kotlinmania.rustlang.core.result.Result<T, E>

/**
 * Provides the `context` method for `Result`.
 *
 * This trait is sealed and cannot be implemented for types outside of
 * `anyhow`.
 *
 * <br>
 *
 * # Example
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 * import io.github.kotlinmania.rustlang.core.result.Result.Err
 * import io.github.kotlinmania.rustlang.std.fs.read
 * import io.github.kotlinmania.rustlang.std.path.PathBuf
 *
 * public open class ImportantThing(public var path: PathBuf) {
 *     public open fun detach(): Result<Unit, Error> {}
 * }
 *
 * public fun doIt(it: ImportantThing): Result<Vec<UByte, Global>, Error> {
 *     when (val tryResult = it.detach().context("Failed to detach the important thing")) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err<Vec<UByte, Global>, Error>(tryResult.errValue()) }
 *     val path = it.path
 *     val content = when (val tryResult = read(path).withContext({ RustAllocString.from("Failed to read instrs from ${path.display()}") })) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err<Vec<UByte, Global>, Error>(tryResult.errValue()) }
 *     return RustResult.Ok<Vec<UByte, Global>, Error>(content)
 * }
 * ```
 *
 * When printed, the outermost context would be printed first and the lower
 * level underlying causes would be enumerated below.
 *
 * ```console
 * Error: Failed to read instrs from ./path/to/instrs.json
 *
 * Caused by:
 *     No such file or directory (os error 2)
 * ```
 *
 * Refer to the [Display representations] documentation for other forms in
 * which this context chain can be rendered.
 *
 * [Display representations]: Error#display-representations
 *
 * <br>
 *
 * # Effect on downcasting
 *
 * After attaching context of type `C` onto an error of type `E`, the resulting
 * `anyhow.Error` may be downcast to `C` **or** to `E`.
 *
 * That is, in codebases that rely on downcasting, Anyhow's context supports
 * both of the following use cases:
 *
 *   - **Attaching context whose type is insignificant onto errors whose type
 *     is used in downcasts.**
 *
 *     In other error libraries whose context is not designed this way, it can
 *     be risky to introduce context to existing code because new context might
 *     break existing working downcasts. In Anyhow, any downcast that worked
 *     before adding context will continue to work after you add a context, so
 *     you should freely add human-readable context to errors wherever it would
 *     be helpful.
 *
 *     ```kotlin
 *     import anyhow.bail
 *     import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 *     import io.github.kotlinmania.rustlang.core.result.Result.Err
 *
 *     @error("???")
 *     public open class SuspiciousError
 *
 *     internal fun helper(): Result<Unit, Error> {
 *         bail(SuspiciousError())
 *     }
 *
 *     internal fun doIt(): Result<Unit, Error> {
 *         val IGNORE: String = ""
 *         when (val tryResult = helper().context("Failed to complete the work")) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err<Unit, Error>(tryResult.errValue()) }
 *         return error("unreachable")
 *     }
 *
 *     internal fun main() {
 *         val err = doIt().unwrapErr()
 *         when (val matchVal = err.downcastRef<SuspiciousError>()) {
 *             null -> {}
 *             else -> {
 *                 // If helper() returned SuspiciousError, this downcast will
 *                 // correctly succeed even with the context in between.
 *                 return
 *             }
 *         }
 *         error("expected downcast to succeed")
 *     }
 *     ```
 *
 *   - **Attaching context whose type is used in downcasts onto errors whose
 *     type is insignificant.**
 *
 *     Some codebases prefer to use machine-readable context to categorize
 *     lower level errors in a way that will be actionable to higher levels of
 *     the application.
 *
 *     ```kotlin
 *     import anyhow.bail
 *     import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 *     import io.github.kotlinmania.rustlang.core.result.Result.Err
 *
 *     @error("???")
 *     public open class HelperFailed
 *
 *     internal fun helper(): Result<Unit, Error> {
 *         bail("no such file or directory")
 *     }
 *
 *     internal fun doIt(): Result<Unit, Error> {
 *         val IGNORE: String = ""
 *         when (val tryResult = helper().context(HelperFailed())) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err<Unit, Error>(tryResult.errValue()) }
 *         return error("unreachable")
 *     }
 *
 *     internal fun main() {
 *         val err = doIt().unwrapErr()
 *         when (val matchVal = err.downcastRef<HelperFailed>()) {
 *             null -> {}
 *             else -> {
 *                 // If helper failed, this downcast will succeed because
 *                 // HelperFailed is the context that has been attached to
 *                 // that error.
 *                 return
 *             }
 *         }
 *         error("expected downcast to succeed")
 *     }
 *     ```
 */
public interface Context<T, E> {
    /**
     * Wrap the error value with additional context.
     */
    public fun <C> context(context: C): Result<T, Error>

    /**
     * Wrap the error value with additional context that is evaluated lazily
     * only once an error does occur.
     */
    public fun <C> withContext(f: () -> C): Result<T, Error>
}

public fun formatErr(args: Arguments): Error =
    when (val matchVal = args.asStr()) {
        null -> {
            // anyhow("interpolate (var)"), can downcast to String
            Error.msg(format(args))
        }
        else -> {
            val message = matchVal
            // anyhow("literal"), can downcast to &static str
            Error.msg(message)
        }
    }

public fun mustUse(error: Error): Error = error

public fun not(cond: Bool): Boolean = cond.not()

public interface Bool {
    public operator fun not(): Boolean
}

public fun Boolean.not(): Boolean = !this
