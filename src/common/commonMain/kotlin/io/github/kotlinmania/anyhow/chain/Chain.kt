// port-lint: source chain.rs
package io.github.kotlinmania.anyhow.chain

import io.github.kotlinmania.anyhow.StdError
import io.github.kotlinmania.anyhow.chain.ChainState.*
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.alloc.vec.new
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public open class Chain(
    public var state: ChainState,
) : Iterable<StdError> {
    override fun iterator(): Iterator<StdError> = object : AbstractIterator<StdError>() {
        override fun computeNext() {
            when (val v = this@Chain.next()) {
                null -> done()
                else -> setNext(v)
            }
        }
    }

    public open fun next(): StdError? {
        return when (val matchVal = this.state) {
            is ChainState.Linked -> {
                var next = matchVal.next
                val error = (next ?: return null)
                next = error.source()
                error
            }
            is ChainState.Buffered -> {
                val rest = matchVal.rest
                rest.next()
            }
        }
    }

    public open fun sizeHint(): Pair<Int, Int?> {
        val len = this.len()
        return Pair(len, len)
    }

    public open fun nextBack(): StdError? =
        when (val matchVal = this.state) {
            is ChainState.Linked -> {
                var next = matchVal.next
                val rest = Vec.new()
                while (next != null) {
                    val cause = next
                    next = cause.source()
                    rest.push(cause)
                }
                var rest1 = ArrayDeque(rest.asSlice())
                val last = rest1.removeLastOrNull()
                this.state = Buffered(rest = rest1)
                last
            }
            is ChainState.Buffered -> {
                val rest2 = matchVal.rest
                rest2.nextBack()
            }
        }

    public open fun len(): Int =
        when (val matchVal = this.state) {
            is ChainState.Linked -> {
                var next = matchVal.next
                var len = 0
                while (next != null) {
                    val cause = next
                    next = cause.source()
                    len += 1
                }
                len
            }
            is ChainState.Buffered -> {
                val rest = matchVal.rest
                rest.len()
            }
        }

    public companion object {
        public fun new(head: StdError): Chain = Chain(state = ChainState.Linked(next = head))

        public fun default(): Chain = Chain(state = ChainState.Buffered(rest = ArrayDeque(Vec.new().asSlice())))
    }
}

public sealed class ChainState {
    public data class Linked(public var next: StdError?) : ChainState()
    public data class Buffered(public var rest: ArrayDeque<StdError>) : ChainState()
}
