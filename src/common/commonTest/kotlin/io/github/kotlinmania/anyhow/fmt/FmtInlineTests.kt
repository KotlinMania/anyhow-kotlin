// port-lint: tests fmt.rs
package io.github.kotlinmania.anyhow.fmt

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString

public class FmtInlineTests {
    @kotlin.test.Test
    public fun oneDigit() {
        val input = "verify\nthis"
        val expected = "    2: verify\n       this"
        val output = RustAllocString.new()
        Indented(inner = output, number = 2, started = false).writeStr(input.asStr())
        check(expected == output)
    }

    @kotlin.test.Test
    public fun twoDigits() {
        val input = "verify\nthis"
        val expected = "   12: verify\n       this"
        val output = RustAllocString.new()
        Indented(inner = output, number = 12, started = false).writeStr(input.asStr())
        check(expected == output)
    }

    @kotlin.test.Test
    public fun noDigits() {
        val input = "verify\nthis"
        val expected = "    verify\n    this"
        val output = RustAllocString.new()
        Indented(inner = output, number = null, started = false).writeStr(input.asStr())
        check(expected == output)
    }
}
