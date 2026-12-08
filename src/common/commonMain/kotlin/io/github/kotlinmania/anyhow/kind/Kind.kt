// port-lint: source kind.rs
package io.github.kotlinmania.anyhow.kind

import io.github.kotlinmania.anyhow.Error
import io.github.kotlinmania.anyhow.StdError
import io.github.kotlinmania.anyhow.backtrace.Backtrace
import io.github.kotlinmania.anyhow.error.constructFromAdhoc
import io.github.kotlinmania.anyhow.error.constructFromBoxed
import io.github.kotlinmania.anyhow.nightly.requestRefBacktrace

public open class Adhoc {
    public open fun <M> new(message: M): Error = Error.constructFromAdhoc(message, Backtrace.capture())

    public companion object
}

public interface AdhocKind {
    public fun anyhowKind(): Adhoc = Adhoc()
}

public open class Trait {
    public open fun new(error: Error): Error = error

    public companion object
}

public interface TraitKind {
    public fun anyhowKind(): Trait = Trait()
}

public open class Boxed {
    public open fun new(error: StdError): Error {
        val backtrace =
            when (requestRefBacktrace(((error as Any?) as io.github.kotlinmania.rustlang.core.error.Error))) {
                null -> Backtrace.capture()
                else -> null
            }
        return Error.constructFromBoxed(error, backtrace)
    }

    public companion object
}

public interface BoxedKind {
    public fun anyhowKind(): Boxed = Boxed()
}

public fun StdError.anyhowKind(): Boxed = Boxed()
