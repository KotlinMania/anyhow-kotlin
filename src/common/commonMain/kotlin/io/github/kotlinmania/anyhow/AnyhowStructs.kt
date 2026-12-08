package io.github.kotlinmania.anyhow

import io.github.kotlinmania.anyhow.chain.ChainState
import io.github.kotlinmania.anyhow.error.ErrorImpl
import io.github.kotlinmania.anyhow.ptr.Own

/**
 * The `Error` type, a wrapper around a dynamic error type.
 *
 * `Error` works a lot like `Holder<dynamic std.error.Error>`, but with these
 * differences:
 *
 * - `Error` requires that the error is `Send`, `Sync`, and `static`.
 * - `Error` guarantees that a backtrace is available, even if the underlying
 *   error type does not provide one.
 * - `Error` is represented as a narrow pointer &mdash; exactly one word in
 *   size instead of two.
 *
 * <br>
 *
 * # Display representations
 *
 * When you print an error object using "()" or toString(), only the outermost
 * underlying error or context is printed, not any of the lower level causes.
 * This is exactly as if you had called the Display impl of the error from
 * which you constructed your anyhow.Error.
 *
 * ```console
 * Failed to read instrs from ./path/to/instrs.json
 * ```
 *
 * To print causes as well using anyhow's default formatting of causes, use the
 * alternate selector "(:#)".
 *
 * ```console
 * Failed to read instrs from ./path/to/instrs.json: No such file or directory (os error 2)
 * ```
 *
 * The Debug format "(:?)" includes your backtrace if one was captured. Note
 * that this is the representation you get by default if you return an error
 * from `fun main` instead of printing it explicitly yourself.
 *
 * ```console
 * Error: Failed to read instrs from ./path/to/instrs.json
 *
 * Caused by:
 *     No such file or directory (os error 2)
 * ```
 *
 * and if there is a backtrace available:
 *
 * ```console
 * Error: Failed to read instrs from ./path/to/instrs.json
 *
 * Caused by:
 *     No such file or directory (os error 2)
 *
 * Stack backtrace:
 *    0: <E as anyhow.context.ext.StdError>::extContext
 *              at /git/anyhow/src/backtrace.rs:26
 *    1: core.result.Result<T,E>::mapErr
 *              at /git/rustc/src/libcore/result.rs:596
 *    2: anyhow.context::<impl anyhow.Context<T,E> for core.result.Result<T,E>>::withContext
 *              at /git/anyhow/src/context.rs:58
 *    3: testing.main
 *              at src/main.rs:5
 *    4: std.rt.langStart
 *              at /git/rustc/src/libstd/rt.rs:61
 *    5: main
 *    6: __libc_start_main
 *    7: _start
 * ```
 *
 * To see a conventional struct-style Debug representation, use "(:#?)".
 *
 * ```console
 * Error {
 *     context: "Failed to read instrs from ./path/to/instrs.json",
 *     source: Os {
 *         code: 2,
 *         kind: NotFound,
 *         message: "No such file or directory",
 *     },
 * }
 * ```
 *
 * If none of the built-in representations are appropriate and you would prefer
 * to render the error and its cause chain yourself, it can be done something
 * like this:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 * import io.github.kotlinmania.rustlang.core.result.Result.Err
 * import io.github.kotlinmania.rustlang.std.process.exit
 *
 * internal fun main() {
 *     when (val matchVal = tryMain()) {
 *         is RustResult.Err -> {
 *             val err = matchVal.errValue()
 *             println("ERROR: $err")
 *             err.chain().skip(1).forEach({ cause -> println("because: $cause") })
 *             exit(1)
 *         }
 *         else -> {}
 *     }
 * }
 *
 * internal fun tryMain(): Result<Unit, Error> {}
 * ```
 */
public open class Error internal constructor(
    innerCtorArg: Own<ErrorImpl<Unit>>,
) {
    public var inner: Own<ErrorImpl<Unit>> = innerCtorArg
        internal set

    public companion object {
        public operator fun invoke(
            inner: Own<ErrorImpl<Unit>>,
        ): Error = Error(
            innerCtorArg = inner,
        )
    }
}

/**
 * Iterator of a chain of source errors.
 *
 * This type is the iterator returned by [Error.chain].
 *
 * # Example
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.io.error.ErrorKind
 *
 * fun underlyingIoErrorKind(error: Error): ErrorKind? {
 *     for (cause in error.chain()) {
 *         when (val matchVal = cause.downcastRef<io.github.kotlinmania.rustlang.core.io.error.Error>()) {
 *             null -> {}
 *             else -> {
 *                 val ioError = matchVal
 *                 return ioError.kind()
 *             }
 *         }
 *     }
 *     return null
 * }
 * ```
 */
public open class Chain(
    public var state: ChainState,
) {
    public open fun clone(): Chain = Chain(state)

    public companion object
}
