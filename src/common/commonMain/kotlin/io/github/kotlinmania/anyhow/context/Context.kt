// port-lint: source context.rs
package io.github.kotlinmania.anyhow.context

import io.github.kotlinmania.anyhow.Error
import io.github.kotlinmania.anyhow.backtrace.Backtrace
import io.github.kotlinmania.anyhow.error.ContextError
import io.github.kotlinmania.anyhow.error.ErrorImpl
import io.github.kotlinmania.anyhow.error.constructFromDisplay
import io.github.kotlinmania.anyhow.error.context
import io.github.kotlinmania.anyhow.error.provide
import io.github.kotlinmania.rustlang.core.error.Request
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.fmt.writeFmt
import io.github.kotlinmania.rustlang.core.result.Result

public interface StdError {
    public fun <C> extContext(context: C): Error
}

public fun <C> Error.extContext(context: C): Error = this.context(context)

public fun <T, E, C> Result<T, E>.context(context: C): Result<T, Error> where E : StdError {
    // Not using mapErr to save 2 useless frames off the captured backtrace
    // in extContext.
    return when (this) { is Result.Ok -> {
        val ok = this.okValue()
        Result.Ok<T, Error>(ok)
    }; is Result.Err -> {
        val error = this.errValue()
        Result.Err<T, Error>(error.extContext(context))
    } }
}

public fun <T, E, C> Result<T, E>.withContext(context: () -> C): Result<T, Error> where E : StdError =
    when (this) { is Result.Ok -> {
        val ok = this.okValue()
        Result.Ok<T, Error>(ok)
    }; is Result.Err -> {
        val error = this.errValue()
        Result.Err<T, Error>(error.extContext(context()))
    } }

/**
 * ```kotlin
 * import anyhow.Context
 * import anyhow.Result
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 *
 * public typealias T = Unit
 *
 * internal fun maybeGet(): T? {
 *     val IGNORE: String = ""
 *     return Unit
 * }
 *
 * internal fun demo(): Result<Unit> {
 *     val IGNORE: String = ""
 *     val t = when (val tryResult = maybeGet().context("there is no T")) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err(tryResult.errValue()) }
 *     return RustResult.Ok(Unit)
 * }
 * ```
 */
public fun <T, C> T?.context(context: C): Result<T, Error> {
    // Not using okOrElse to save 2 useless frames off the captured
    // backtrace.
    return when (this) {
        null -> Result.Err<T, Error>(Error.constructFromDisplay(context, Backtrace.capture()))
        else -> {
            val ok = this!!
            Result.Ok<T, Error>(ok)
        }
    }
}

public fun <T, C> T?.withContext(context: () -> C): Result<T, Error> =
    when (this) {
        null -> Result.Err<T, Error>(Error.constructFromDisplay(context(), Backtrace.capture()))
        else -> {
            val ok = this!!
            Result.Ok<T, Error>(ok)
        }
    }

public fun <C, E> ContextError<C, E>.fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { DebugStruct(f, "Error").field("context", Quoted(this.context)).field("source", this.error).finish(); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

public fun <C, E> ContextError<C, E>.source(): StdError? where E : StdError = this.error

public fun <C, E> ContextError<C, E>.provide(request: Request) where E : StdError {
    io.github.kotlinmania.anyhow.nightly.provide(this.error, request)
}

@kotlin.jvm.JvmName("ContextErrorSourceOverload2") public fun <C> ContextError<C, Error>.source(): StdError? = ErrorImpl.error(this.error.inner.byRef())

@kotlin.jvm.JvmName("ContextErrorProvideOverload2") public fun <C> ContextError<C, Error>.provide(request: Request) {
    this.error.provide(request)
}

public open class Quoted<C>(
    public var value: C,
) {
    public var field0: C
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> {
        formatter.append('"')
        when (val tryResult = Quoted(formatter).writeFmt("${this.value}")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(tryResult.errValue()) }
        formatter.append('"')
        return Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
    }

    public companion object
}

public fun Quoted<StringBuilder>.writeStr(s: String): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { this.value.append((s.escapeDebug()).toString()); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
