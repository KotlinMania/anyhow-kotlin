// port-lint: source nightly.rs
package io.github.kotlinmania.anyhow.nightly

import io.github.kotlinmania.anyhow.error.provide
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.error.Request
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.std.backtrace.Backtrace

public open class MyError(
    public var value: Backtrace,
) : Error {
    public var field0: Backtrace
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> {
        error("unsupported")
    }

    public open fun fmtDisplay(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> {
        error("unsupported")
    }

    public override fun provide(request: Request) {
        provideRefBacktrace(request, this.value)
    }

    public companion object
}

public fun requestRefBacktrace(err: Error): Backtrace? = requestRef<Backtrace>(err)

internal inline fun <reified T> requestRef(err: Error): T? = io.github.kotlinmania.rustlang.core.error.requestRef<T>(err)

public fun provideRefBacktrace(request: Request, backtrace: Backtrace) {
    Request.provideRef(request, backtrace)
}

public fun provide(err: Error, request: Request) {
    err.provide(request)
}
