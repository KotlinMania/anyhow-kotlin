// port-lint: source fmt.rs
package io.github.kotlinmania.anyhow.fmt

import io.github.kotlinmania.anyhow.backtrace.backtrace
import io.github.kotlinmania.anyhow.chain.Chain
import io.github.kotlinmania.anyhow.error.ErrorImpl
import io.github.kotlinmania.anyhow.error.source
import io.github.kotlinmania.anyhow.ptr.Ref
import io.github.kotlinmania.rustlang.alloc.string.ToString
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.io.write.Write
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.std.backtrace.BacktraceStatus

public fun ErrorImpl.Companion.display(thisRef: Ref<ErrorImpl>, f: StringBuilder): Result<Unit, Error> {
    f.append("${ErrorImpl.error(thisRef)}")
    if (f.alternate()) {
        val chain = ErrorImpl.chain(thisRef)
        for (cause in chain.skip(1)) {
            f.append(": $cause")
        }
    }
    return Result.Ok<Unit, Error>(Unit)
}

public fun ErrorImpl.Companion.debug(thisRef: Ref<ErrorImpl>, f: StringBuilder): Result<Unit, Error> {
    val error = ErrorImpl.error(thisRef)
    if (f.alternate()) {
        return run { f.append((error).toString()); Result.Ok<Unit, Error>(Unit) }
    }
    f.append("$error")
    when (val matchVal = error.source()) {
        null -> {}
        else -> {
            val cause = matchVal
            f.append("\n\nCaused by:")
            val multiple = cause.source() != null
            for ((n, error1) in Chain.new(cause).mapIndexed { index, item -> Pair(index, item) }) {
                f.appendLine()
                var indented =
                    Indented(inner = f, number = if (multiple) {
                        n
                    } else {
                        null
                    }, started = false)
                indented.append("$error1")
            }
        }
    }
    run {
        val backtrace = ErrorImpl.backtrace(thisRef)
        if (backtrace.status() == BacktraceStatus.Captured) {
            val backtrace1 = backtrace.toString()
            f.append("\n\n")
            if (backtrace1.startsWith("stack backtrace:")) {
                // Capitalize to match "Caused by:"
                backtrace1.replaceRange(0 until 1, "S")
            } else {
                // "stack backtrace:" prefix was removed in
                // https://github.com/rust-lang/backtrace-rs/pull/286
                f.appendLine("Stack backtrace:")
            }
            backtrace1.truncate(backtrace1.trimEnd().length)
            f.append("$backtrace1")
        }
    }
    return Result.Ok<Unit, Error>(Unit)
}

public open class Indented<D>(
    public var inner: D,
    public var number: Int?,
    public var started: Boolean,
) {
    public companion object
}

public fun <T> Indented<T>.writeStr(s: String): Result<Unit, Error> where T : Write<T> {
    for ((i, line) in s.split('\n').mapIndexed { index, item -> Pair(index, item) }) {
        if (!this.started) {
            this.started = true
            when (val matchVal = this.number) {
                null -> this.inner.writeStr("    ")
                else -> {
                    val number = matchVal
                    this.inner.append("$number: ")
                }
            }
        } else if (i > 0) {
            this.inner.writeChar('\n')
            if (this.number != null) {
                this.inner.writeStr("       ")
            } else {
                this.inner.writeStr("    ")
            }
        }
        this.inner.writeStr(line)
    }
    return Result.Ok<Unit, Error>(Unit)
}
