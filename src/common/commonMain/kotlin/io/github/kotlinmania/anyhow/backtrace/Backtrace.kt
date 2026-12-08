// port-lint: source backtrace.rs
package io.github.kotlinmania.anyhow.backtrace

public open class Backtrace(
    public val handle: Long = -1L,
) {
    public val ptr: Long get() = handle
}

internal fun assertSendSync() {
    fun <T> assert() {}
    assert<Backtrace>()
}
