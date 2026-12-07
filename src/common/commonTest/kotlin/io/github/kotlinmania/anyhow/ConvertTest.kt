// port-lint: tests tests/test_convert.rs
package io.github.kotlinmania.anyhow

import kotlin.test.Test
import kotlin.test.assertEquals

// Rust Send/Sync trait-bound erasure on Box<dyn StdError> and automatic Drop have no Kotlin runtime equivalent.
class ConvertTest {
    @Test
    fun testConvert() {
        val error = Error.new(TestIoError("oh no!"))
        val boxed: StdError = error.intoBoxedDynError()
        assertEquals("oh no!", boxed.toString())
    }

    @Test
    fun testConvertSend() {
        val error = Error.new(TestIoError("oh no!"))
        val boxed: StdError = error.intoBoxedDynError()
        assertEquals("oh no!", boxed.toString())
    }

    @Test
    fun testConvertSendSync() {
        val error = Error.new(TestIoError("oh no!"))
        val boxed: StdError = error.intoBoxedDynError()
        assertEquals("oh no!", boxed.toString())
    }

    @Test
    fun testQuestionMark() {
        val f = { Ok(Unit) }
        val result = f()
        assertEquals(Unit, result.getOrNull())
    }
}
