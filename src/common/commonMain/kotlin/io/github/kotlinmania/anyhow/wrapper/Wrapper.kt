// port-lint: source wrapper.rs
package io.github.kotlinmania.anyhow.wrapper

import io.github.kotlinmania.anyhow.StdError
import io.github.kotlinmania.rustlang.core.error.Request
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result

public open class MessageError<M>(
    public var value: M,
) : StdError {
    public var field0: M
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = run { f.append((this.value).toString()); Result.Ok<Unit, Error>(Unit) }

    public open fun fmtDisplay(f: StringBuilder): Result<Unit, Error> = run { f.append((this.value).toString()); Result.Ok<Unit, Error>(Unit) }

    public companion object
}

public open class DisplayError<M>(
    public var value: M,
) : StdError {
    public var field0: M
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = run { f.append((this.value).toString()); Result.Ok<Unit, Error>(Unit) }

    public open fun fmtDisplay(f: StringBuilder): Result<Unit, Error> = run { f.append((this.value).toString()); Result.Ok<Unit, Error>(Unit) }

    public companion object
}

public open class BoxedError(
    public var value: StdError,
) : StdError {
    public var field0: StdError
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = run { f.append((this.value).toString()); Result.Ok<Unit, Error>(Unit) }

    public open fun fmtDisplay(f: StringBuilder): Result<Unit, Error> = run { f.append((this.value).toString()); Result.Ok<Unit, Error>(Unit) }

    public open fun source(): StdError? = this.value.source()

    public open fun provide(request: Request) {
        io.github.kotlinmania.anyhow.nightly.provide(this.value, request)
    }

    public companion object
}
