// port-lint: source backtrace.rs
package io.github.kotlinmania.anyhow.backtrace.capture

import io.github.kotlinmania.anyhow.BacktraceFmt
import io.github.kotlinmania.anyhow.BytesOrWideString
import io.github.kotlinmania.anyhow.Frame
import io.github.kotlinmania.anyhow.PrintFmt
import io.github.kotlinmania.anyhow.SymbolName
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.cell.UnsafeCell
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.fmt.DebugList
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.rustDerefPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicUsize
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering
import io.github.kotlinmania.rustlang.core.sync.atomic.load
import io.github.kotlinmania.rustlang.core.sync.atomic.new
import io.github.kotlinmania.rustlang.core.sync.atomic.store
import io.github.kotlinmania.rustlang.std.env.currentDir
import io.github.kotlinmania.rustlang.std.env.varOs
import io.github.kotlinmania.rustlang.std.ffi.OsStr
import io.github.kotlinmania.rustlang.std.ffi.OsString
import io.github.kotlinmania.rustlang.std.path.MAIN_SEPARATOR
import io.github.kotlinmania.rustlang.std.path.Path
import io.github.kotlinmania.rustlang.std.path.PathBuf
import io.github.kotlinmania.rustlang.std.sync.once.Once

public open class Backtrace(
    public var inner: Inner,
) {
    public open fun fmt(fmt: StringBuilder): Result<Unit, Error> {
        val capture =
            when (val matchVal = this.inner) {
                Inner.Unsupported -> { return run { fmt.append("<unsupported>"); Result.Ok<Unit, Error>(Unit) } }
                Inner.Disabled -> { return run { fmt.append("<disabled>"); Result.Ok<Unit, Error>(Unit) } }
                is Inner.Captured -> {
                    val (c) = matchVal
                    c.force()
                }
            }
        val frames = ((capture.frames).asSlice().subList(capture.actualStart, (capture.frames).len()))
        fmt.append("Backtrace ")
        val dbg = DebugList(fmt)
        for (frame in frames) {
            if (frame.frame.ip().isNull()) {
                continue
            }
            dbg.entries(frame.symbols)
        }
        return run { dbg.finish(); Result.Ok<Unit, Error>(Unit) }
    }

    public open fun status(): BacktraceStatus =
        when (this.inner) {
            Inner.Unsupported -> BacktraceStatus.Unsupported
            Inner.Disabled -> BacktraceStatus.Disabled
            is Inner.Captured -> BacktraceStatus.Captured
        }

    public open fun fmtDisplay(fmt: StringBuilder): Result<Unit, Error> {
        val capture =
            when (val matchVal = this.inner) {
                Inner.Unsupported -> { return run { fmt.append("unsupported backtrace"); Result.Ok<Unit, Error>(Unit) } }
                Inner.Disabled -> { return run { fmt.append("disabled backtrace"); Result.Ok<Unit, Error>(Unit) } }
                is Inner.Captured -> {
                    val (c) = matchVal
                    c.force()
                }
            }
        val full = fmt.alternate()
        val (frames, style) =
            if (full) {
                Pair((capture.frames).asSlice(), PrintFmt.Full)
            } else {
                Pair(((capture.frames).asSlice().subList(capture.actualStart, (capture.frames).len())), PrintFmt.Short)
            }
        // When printing paths we try to strip the cwd if it exists,
        // otherwise we just print the path as-is. Note that we also only do
        // this for the short format, because if it's full we presumably
        // want to print everything.
        val cwd = currentDir()
        var printPath =
            { fmt1: StringBuilder, path: BytesOrWideString ->
                outputFilename(fmt1, path, style, cwd.asRef().ok())
            }
        val f = BacktraceFmt.new(fmt, style, printPath)
        when (val tryResult = f.addContext()) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
        for (frame in frames) {
            val f1 = f.frame()
            if (frame.symbols.isEmpty()) {
                when (val tryResult = f1.printRaw(frame.frame.ip(), null, null, null)) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
            } else {
                for (symbol in frame.symbols.iter()) {
                    when (val tryResult = f1.printRawWithColumn(frame.frame.ip(), symbol.name.asRef().map({ b -> SymbolName.new(b) }), symbol.filename.asRef().map({ b -> when (b) {
                        is BytesOrWide.Bytes -> {
                            val (w) = b
                            BytesOrWideString.Bytes(w)
                        }
                        is BytesOrWide.Wide -> {
                            val (w1) = b
                            BytesOrWideString.Wide(w1)
                        }
                    } }), symbol.lineno, symbol.colno)) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
                }
            }
        }
        when (val tryResult = f.finish()) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
        return Result.Ok<Unit, Error>(Unit)
    }

    public companion object {
        public fun enabled(): Boolean {
            val ENABLED: AtomicUsize = AtomicUsize.new(0)
            when (ENABLED.load(Ordering.Relaxed)) {
                0 -> {}
                1 -> { return false }
                else -> { return true }
            }
            val enabled =
                when (val matchVal = varOs(OsStr.new("RUST_LIB_BACKTRACE"))) {
                    null -> when (val matchVal1 = varOs(OsStr.new("RUST_BACKTRACE"))) {
                        null -> false
                        else -> {
                            val s = matchVal1
                            s != "0"
                        }
                    }
                    else -> {
                        val s1 = matchVal
                        s1 != "0"
                    }
                }
            ENABLED.store((if (enabled) 1 else 0) + 1, Ordering.Relaxed)
            return enabled
        }

        // want to make sure there's a frame here to remove
        public fun capture(): Backtrace =
            if (Backtrace.enabled()) {
                Backtrace.create((Backtrace::capture).toInt())
            } else {
                val inner = Inner.Disabled
                Backtrace(inner = inner)
            }

        // Capture a backtrace which starts just before the function addressed
        // by `ip`
        public fun create(ip: Int): Backtrace {
            val frames = Vec.new<BacktraceFrame>()
            var actualStart = null
            Backtrace.trace({ frame ->
                frames.push(BacktraceFrame(frame = frame.clone(), symbols = Vec.new()))
                if (frame.symbolAddress().toInt() == ip && actualStart == null) {
                    actualStart = frames.len() + 1
                }
                true
            })
            // If no frames came out, assume that this is an unsupported platform
            // since `backtrace` doesn't provide a way of learning this right
            // now, and this should be a good enough approximation.
            val inner =
                if (frames.isEmpty()) {
                    Inner.Unsupported
                } else {
                    Inner.Captured(LazilyResolvedCapture.new(Capture(actualStart = (actualStart ?: 0), frames = frames, resolved = false)))
                }
            return Backtrace(inner = inner)
        }
    }
}

public sealed class BacktraceStatus {
    public data object Unsupported : BacktraceStatus()
    public data object Disabled : BacktraceStatus()
    public data object Captured : BacktraceStatus()

    private fun kmDiscriminant(): Int =
        when (this) {
        Unsupported -> 0
        Disabled -> 1
        Captured -> 2
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()
}

public sealed class Inner {
    public data object Unsupported : Inner()
    public data object Disabled : Inner()
    public data class Captured(public var value: LazilyResolvedCapture) : Inner()
}

public open class Capture internal constructor(
    public var actualStart: Int,
    public var resolved: Boolean,
    framesCtorArg: Vec<BacktraceFrame, Global>,
) {
    public var frames: Vec<BacktraceFrame, Global> = framesCtorArg
        internal set

    public open fun resolve() {
        // If we're already resolved, nothing to do!
        if (this.resolved) {
            return
        }
        this.resolved = true
        for (frame in ArrayDeque(this.frames.asSlice())) {
            val symbols = frame.symbols
            val frame1 = frame.frame
            Backtrace.resolveFrame(frame1, { symbol ->
                symbols.push(BacktraceSymbol(name = symbol.name().map({ m -> Vec.from((m.encodeToByteArray().map { it.toUByte() })) }), filename = symbol.filenameRaw().map({ b -> when (b) {
                    is BytesOrWideString.Bytes -> {
                        val (b1) = b
                        BytesOrWide.Bytes(b1.toOwned())
                    }
                    is BytesOrWideString.Wide -> {
                        val (b2) = b
                        BytesOrWide.Wide(b2.toOwned())
                    }
                } }), lineno = symbol.lineno(), colno = symbol.colno()))
            })
        }
    }

    public companion object {
        public operator fun invoke(
            actualStart: Int,
            resolved: Boolean,
            frames: Vec<BacktraceFrame, Global>,
        ): Capture = Capture(
            actualStart = actualStart,
            resolved = resolved,
            framesCtorArg = frames,
        )
    }
}

public open class BacktraceFrame internal constructor(
    public var frame: Frame,
    symbolsCtorArg: Vec<BacktraceSymbol, Global>,
) {
    public var symbols: Vec<BacktraceSymbol, Global> = symbolsCtorArg
        internal set

    public open fun fmt(fmt: StringBuilder): Result<Unit, Error> {
        val dbg = DebugList(fmt)
        dbg.entries(this.symbols)
        return run { dbg.finish(); Result.Ok<Unit, Error>(Unit) }
    }

    public companion object {
        public operator fun invoke(
            frame: Frame,
            symbols: Vec<BacktraceSymbol, Global>,
        ): BacktraceFrame = BacktraceFrame(
            frame = frame,
            symbolsCtorArg = symbols,
        )
    }
}

public open class BacktraceSymbol internal constructor(
    nameCtorArg: Vec<UByte, Global>?,
    public var filename: BytesOrWide?,
    public var lineno: UInt?,
    public var colno: UInt?,
) {
    public var name: Vec<UByte, Global>? = nameCtorArg
        internal set

    public open fun fmt(fmt: StringBuilder): Result<Unit, Error> {
        fmt.append("{ ")
        when (val matchVal = this.name?.let({ b -> SymbolName.new(b) })) {
            null -> {
                fmt.append("fn: <unknown>")
            }
            else -> {
                val fnName = matchVal
                fmt.append("fn: \"$fnName\"")
            }
        }
        when (val matchVal1 = this.filename) {
            null -> {}
            else -> {
                val fname = matchVal1
                fmt.append(", file: \"$fname\"")
            }
        }
        when (val matchVal2 = this.lineno) {
            null -> {}
            else -> {
                val line = matchVal2
                fmt.append(", line: $line")
            }
        }
        return run { fmt.append(" }"); Result.Ok<Unit, Error>(Unit) }
    }

    public companion object {
        public operator fun invoke(
            name: Vec<UByte, Global>?,
            filename: BytesOrWide?,
            lineno: UInt?,
            colno: UInt?,
        ): BacktraceSymbol = BacktraceSymbol(
            nameCtorArg = name,
            filename = filename,
            lineno = lineno,
            colno = colno,
        )
    }
}

public sealed class BytesOrWide {
    public class Bytes internal constructor(valueCtorArg: Vec<UByte, Global>) : BytesOrWide() {
        public var value: Vec<UByte, Global> = valueCtorArg
            internal set

        public operator fun component1(): Vec<UByte, Global> = this.value

        public fun copy(value: Vec<UByte, Global> = this.value): Bytes = Bytes(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Bytes) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Vec<UByte, Global>,
            ): Bytes = Bytes(
                valueCtorArg = value,
            )
        }
    }
    public class Wide internal constructor(valueCtorArg: Vec<UShort, Global>) : BytesOrWide() {
        public var value: Vec<UShort, Global> = valueCtorArg
            internal set

        public operator fun component1(): Vec<UShort, Global> = this.value

        public fun copy(value: Vec<UShort, Global> = this.value): Wide = Wide(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Wide) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Vec<UShort, Global>,
            ): Wide = Wide(
                valueCtorArg = value,
            )
        }
    }

    public open fun fmt(fmt: StringBuilder): Result<Unit, Error> =
        outputFilename(fmt, when (this) {
            is BytesOrWide.Bytes -> {
                val (w) = this
                BytesOrWideString.Bytes(w)
            }
            is BytesOrWide.Wide -> {
                val (w1) = this
                BytesOrWideString.Wide(w1)
            }
        }, PrintFmt.Short, currentDir().asRef().ok())
}

public open class LazilyResolvedCapture internal constructor(
    public var sync: Once,
    captureCtorArg: UnsafeCell<Capture>,
) {
    public var capture: UnsafeCell<Capture> = captureCtorArg
        internal set

    public open fun force(): Capture {
        this.sync.callOnce({
            // Safety: This exclusive reference can't overlap with any
            // others. `Once` guarantees callers will block until this
            // closure returns. `Once` also guarantees only a single caller
            // will enter this closure.
            rustDerefPtr<Capture>(this.capture.get()).resolve()
        })
        // Safety: This shared reference can't overlap with the exclusive
        // reference above.
        return rustDerefPtr<Capture>(this.capture.get())
    }

    // Safety: Access to the inner value is synchronized using a thread-safe
    // `Once`. So long as `Capture` is `Sync`, `LazilyResolvedCapture` is too

    public companion object {
        public operator fun invoke(
            sync: Once,
            capture: UnsafeCell<Capture>,
        ): LazilyResolvedCapture = LazilyResolvedCapture(
            sync = sync,
            captureCtorArg = capture,
        )

        public fun new(capture: Capture): LazilyResolvedCapture = LazilyResolvedCapture(sync = Once.new(), capture = UnsafeCell.new(capture))
    }
}

// Prints the filename of the backtrace frame.
internal fun outputFilename(fmt: StringBuilder, bows: BytesOrWideString, printFmt: PrintFmt, cwd: PathBuf?): Result<Unit, Error> {
    val file: Path =
        when (bows) {
            is BytesOrWideString.Bytes -> {
                val (bytes) = bows
                Path.new(OsStr.fromBytes(bytes)).into()
            }
            is BytesOrWideString.Wide -> {
                val (wide) = bows
                OsString.fromWide(wide).into()
            }
        }
    if (printFmt == PrintFmt.Short && file.isAbsolute()) {
        if (cwd != null) {
            val cwd1 = cwd
            when (val matchVal = file.stripPrefix(cwd1)) {
                is Result.Ok -> {
                    val stripped = matchVal.okValue()
                    when (val matchVal1 = stripped.toStr()) {
                        null -> {}
                        else -> {
                            val s = matchVal1
                            return run { fmt.append(".$MAIN_SEPARATOR$s"); Result.Ok<Unit, Error>(Unit) }
                        }
                    }
                }
                else -> {}
            }
        }
    }
    return run { fmt.append(file.display()); Result.Ok<Unit, Error>(Unit) }
}
