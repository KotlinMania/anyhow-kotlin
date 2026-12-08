// port-lint: source error.rs
package io.github.kotlinmania.anyhow.error

import io.github.kotlinmania.anyhow.Error
import io.github.kotlinmania.anyhow.StdError
import io.github.kotlinmania.anyhow.backtrace.Backtrace
import io.github.kotlinmania.anyhow.backtrace.backtrace
import io.github.kotlinmania.anyhow.chain.Chain
import io.github.kotlinmania.anyhow.fmt.debug
import io.github.kotlinmania.anyhow.fmt.display
import io.github.kotlinmania.anyhow.nightly.provideRefBacktrace
import io.github.kotlinmania.anyhow.nightly.requestRefBacktrace
import io.github.kotlinmania.anyhow.ok
import io.github.kotlinmania.anyhow.ptr.Mut
import io.github.kotlinmania.anyhow.ptr.Own
import io.github.kotlinmania.anyhow.ptr.Ref
import io.github.kotlinmania.anyhow.wrapper.BoxedError
import io.github.kotlinmania.anyhow.wrapper.DisplayError
import io.github.kotlinmania.anyhow.wrapper.MessageError
import io.github.kotlinmania.rustlang.core.RustTypeId
import io.github.kotlinmania.rustlang.core.error.Request
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.addrOf
import io.github.kotlinmania.rustlang.core.mem.alignUpBytes
import io.github.kotlinmania.rustlang.core.mem.drop
import io.github.kotlinmania.rustlang.core.mem.manuallydrop.ManuallyDrop
import io.github.kotlinmania.rustlang.core.mem.rustDerefPtr
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.constptr.castMut
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.ptr.nonnull.NonNull
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asPtr

public fun interface FnCallback {
    public operator fun invoke(arg0: Own<ErrorImpl<Unit>>)
}

public fun interface FnCallback1 {
    public operator fun invoke(arg0: Ref<ErrorImpl<Unit>>): Ref<StdError>
}

public fun interface FnCallback2 {
    public operator fun invoke(arg0: Own<ErrorImpl<Unit>>): StdError
}

public fun interface FnCallback3 {
    public operator fun invoke(arg0: Ref<ErrorImpl<Unit>>, arg1: RustTypeId): Ref<Unit>?
}

public fun interface FnCallback4 {
    public operator fun invoke(arg0: Own<ErrorImpl<Unit>>, arg1: RustTypeId)
}

public fun interface FnCallback5 {
    public operator fun invoke(arg0: Ref<ErrorImpl<Unit>>): Backtrace?
}

/**
 * Create a new error object from any error type.
 *
 * The error type must be threadsafe and `static`, so that the `Error`
 * will be as well.
 *
 * If the error type does not provide a backtrace, a backtrace will be
 * created here to ensure that a backtrace exists.
 */
public fun <E> Error.Companion.new(error: E): Error where E : StdError {
    val backtrace =
        when (requestRefBacktrace(((error as Any?) as io.github.kotlinmania.rustlang.core.error.Error))) {
            null -> Backtrace.capture()
            else -> null
        }
    return Error.constructFromStd(error, backtrace)
}

/**
 * Create a new error object from a printable error message.
 *
 * If the argument implements std.error.Error, prefer `Error.new`
 * instead which preserves the underlying error's cause chain and
 * backtrace. If the argument may or may not implement std.error.Error
 * now or in the future, use `anyhow(err)` which handles either way
 * correctly.
 *
 * `Error.msg("...")` is equivalent to `anyhow("...")` but occasionally
 * convenient in places where a function is preferable over a macro, such
 * as iterator or stream combinators:
 *
 * ```kotlin
 * import anyhow.Error
 * import anyhow.Result
 * import ffi.doSomeWork
 * import futures.stream.Stream
 * import futures.stream.StreamExt
 * import futures.stream.TryStreamExt
 *
 * fun <S> demo(stream: S): Result<Vec<Output, Global>> where S : Stream<Input> {
 *     return stream.then(doSomeWork).mapErr(Error.msg).tryCollect()
 * }
 * ```
 */
public fun <M> Error.Companion.msg(message: M): Error = Error.constructFromAdhoc(message, Backtrace.capture())

/**
 * Construct an error object from a type-erased standard library error.
 *
 * This is mostly useful for interop with other error libraries.
 *
 * # Example
 *
 * Here is a skeleton of a library that provides its own error abstraction.
 * The pair of `From` impls provide bidirectional support for `?`
 * conversion between `Report` and `anyhow.Error`.
 *
 * ```kotlin
 * import anyhow.Error
 * import io.github.kotlinmania.rustlang.core.error.Error as StdError
 * import io.github.kotlinmania.rustlang.core.result.Result
 *
 * open class Report {
 *     public open fun intoBoxed(): StdError {
 *         return error("unsupported")
 *     }
 * }
 * fun reportFromBoxed(boxedError: StdError): Report {
 *     return error("unsupported")
 * }
 * fun fromReport(error: Error): Report {
 *     val anyhowError: Error = error
 *     val boxedError: StdError = anyhowError.into()
 *     return reportFromBoxed(boxedError)
 * }
 * fun fromError(report: Report): Error {
 *     val boxedError: StdError = report.intoBoxed()
 *     return Error.fromBoxed(boxedError)
 * }
 * // Example usage: can use `?` in both directions.
 * fun a(): anyhow.Result<Unit> {
 *     when (val tryResult = b()) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
 *     return Result.Ok<Unit, Error>(Unit)
 * }
 * fun b(): Result<Unit, Report> {
 *     when (val tryResult = a()) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Report>(tryResult.errValue()) }
 *     return Result.Ok<Unit, Report>(Unit)
 * }
 * return Result.Ok<Unit, Error>(Unit)
 * ```
 */
public fun Error.Companion.fromBoxed(boxedError: StdError): Error {
    val backtrace =
        when (requestRefBacktrace(((boxedError as Any?) as io.github.kotlinmania.rustlang.core.error.Error))) {
            null -> Backtrace.capture()
            else -> null
        }
    return Error.constructFromBoxed(boxedError, backtrace)
}

public fun <E> Error.Companion.constructFromStd(error: E, backtrace: Backtrace?): Error where E : StdError {
    val vtable = ErrorVTable(objectDrop = { arg0: Own<ErrorImpl<Unit>> -> objectDrop(arg0) }, objectRef = { arg0: Ref<ErrorImpl<Unit>> -> objectRef<E>(arg0) }, objectBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectBoxed<E>(arg0) }, objectReallocateBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectReallocateBoxed<E>(arg0) }, objectDowncast = { arg0: Ref<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDowncast<E>(arg0, arg1) }, objectDropRest = { arg0: Own<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDropFront(arg0, arg1) }, objectBacktrace = ::noBacktrace)
    // Safety: passing vtable that operates on the right type E.
    return Error.construct(error, vtable, backtrace)
}

public fun <M> Error.Companion.constructFromAdhoc(message: M, backtrace: Backtrace?): Error {
    val error: MessageError<M> = MessageError(message)
    val vtable = ErrorVTable(objectDrop = { arg0: Own<ErrorImpl<Unit>> -> objectDrop(arg0) }, objectRef = { arg0: Ref<ErrorImpl<Unit>> -> objectRef<MessageError<M>>(arg0) }, objectBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectBoxed<MessageError<M>>(arg0) }, objectReallocateBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectReallocateBoxed<MessageError<M>>(arg0) }, objectDowncast = { arg0: Ref<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDowncast<M>(arg0, arg1) }, objectDropRest = { arg0: Own<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDropFront(arg0, arg1) }, objectBacktrace = ::noBacktrace)
    // Safety: MessageError is repr(transparent) so it is okay for the
    // vtable to allow casting the MessageError<M> to M.
    return Error.construct(error, vtable, backtrace)
}

public fun <M> Error.Companion.constructFromDisplay(message: M, backtrace: Backtrace?): Error {
    val error: DisplayError<M> = DisplayError(message)
    val vtable = ErrorVTable(objectDrop = { arg0: Own<ErrorImpl<Unit>> -> objectDrop(arg0) }, objectRef = { arg0: Ref<ErrorImpl<Unit>> -> objectRef<DisplayError<M>>(arg0) }, objectBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectBoxed<DisplayError<M>>(arg0) }, objectReallocateBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectReallocateBoxed<DisplayError<M>>(arg0) }, objectDowncast = { arg0: Ref<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDowncast<M>(arg0, arg1) }, objectDropRest = { arg0: Own<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDropFront(arg0, arg1) }, objectBacktrace = ::noBacktrace)
    // Safety: DisplayError is repr(transparent) so it is okay for the
    // vtable to allow casting the DisplayError<M> to M.
    return Error.construct(error, vtable, backtrace)
}

public fun <C, E> Error.Companion.constructFromContext(context: C, error: E, backtrace: Backtrace?): Error where E : StdError {
    val error1: ContextError<C, E> = ContextError(context = context, error = error)
    val vtable = ErrorVTable(objectDrop = { arg0: Own<ErrorImpl<Unit>> -> objectDrop(arg0) }, objectRef = { arg0: Ref<ErrorImpl<Unit>> -> objectRef<ContextError<C, E>>(arg0) }, objectBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectBoxed<ContextError<C, E>>(arg0) }, objectReallocateBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectReallocateBoxed<ContextError<C, E>>(arg0) }, objectDowncast = { arg0: Ref<ErrorImpl<Unit>>, arg1: RustTypeId -> contextDowncast<C, E>(arg0, arg1) }, objectDropRest = { arg0: Own<ErrorImpl<Unit>>, arg1: RustTypeId -> contextDropRest<C, E>(arg0, arg1) }, objectBacktrace = ::noBacktrace)
    // Safety: passing vtable that operates on the right type.
    return Error.construct(error1, vtable, backtrace)
}

public fun Error.Companion.constructFromBoxed(error: StdError, backtrace: Backtrace?): Error {
    val error1 = BoxedError(error)
    val vtable = ErrorVTable(objectDrop = { arg0: Own<ErrorImpl<Unit>> -> objectDrop(arg0) }, objectRef = { arg0: Ref<ErrorImpl<Unit>> -> objectRef<BoxedError>(arg0) }, objectBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectBoxed<BoxedError>(arg0) }, objectReallocateBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectReallocateBoxed<BoxedError>(arg0) }, objectDowncast = { arg0: Ref<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDowncast<StdError>(arg0, arg1) }, objectDropRest = { arg0: Own<ErrorImpl<Unit>>, arg1: RustTypeId -> objectDropFront(arg0, arg1) }, objectBacktrace = ::noBacktrace)
    // Safety: BoxedError is repr(transparent) so it is okay for the vtable
    // to allow casting to Holder<dynamic StdError + ThreadSafe>.
    return Error.construct(error1, vtable, backtrace)
}

// Takes backtrace as argument rather than capturing it here so that the
// user sees one fewer layer of wrapping noise in the backtrace.
//
// Unsafe because the given vtable must have sensible behavior on the error
// value of type E.
public fun <E> Error.Companion.construct(error: E, vtable: ErrorVTable, backtrace: Backtrace?): Error where E : StdError {
    val inner: ErrorImpl<E> = ErrorImpl(vtable = vtable, backtrace = backtrace, obj = error)
    // Erase the concrete type of E from the compile-time type system. This
    // is equivalent to the safe unsize coercion from Holder<ErrorImpl<E>> to
    // Holder<ErrorImpl<dynamic StdError + ThreadSafe + static>> except that the
    // result is a thin pointer. The necessary behavior for manipulating the
    // underlying ErrorImpl<E> is preserved in the vtable provided by the
    // caller rather than a builtin fat pointer vtable.
    val inner1 = Own.new(inner).cast()
    return Error(inner = inner1)
}

/**
 * Wrap the error value with additional context.
 *
 * For attaching context to a `Result` as it is propagated, the
 * [`Context`][Context] extension trait may be more convenient than
 * this function.
 *
 * The primary reason to use `error.context(...)` instead of
 * `result.context(...)` via the `Context` trait would be if the context
 * needs to depend on some data held by the underlying error:
 *
 * ```kotlin
 * import anyhow.Error
 * import anyhow.Result
 * import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 * import io.github.kotlinmania.rustlang.std.fs.File
 * import io.github.kotlinmania.rustlang.std.path.Path
 *
 * public open class ParseError(public var line: Int, public var column: Int)
 *
 * internal fun parseImpl(file: File): RustResult<T, ParseError> {}
 *
 * public fun parse(path: AsRef<Path>): Result<T> {
 *     val file = when (val tryResult = File.open(path)) { is RustResult.Ok -> tryResult.okValue(); is RustResult.Err -> return RustResult.Err(tryResult.errValue()) }
 *     return parseImpl(file).mapErr({ error ->
 *         val context = RustAllocString.from("only the first ${error.line} lines of ${path.asRef().display()} are valid")
 *         Error.new(error).context(context)
 *     })
 * }
 * ```
 */
public fun <C> Error.context(context: C): Error {
    val error: ContextError<C, Error> = ContextError(context = context, error = this)
    val vtable = ErrorVTable(objectDrop = { arg0: Own<ErrorImpl<Unit>> -> objectDrop(arg0) }, objectRef = { arg0: Ref<ErrorImpl<Unit>> -> objectRef<ContextError<C, Error>>(arg0) }, objectBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectBoxed<ContextError<C, Error>>(arg0) }, objectReallocateBoxed = { arg0: Own<ErrorImpl<Unit>> -> objectReallocateBoxed<ContextError<C, Error>>(arg0) }, objectDowncast = { arg0: Ref<ErrorImpl<Unit>>, arg1: RustTypeId -> contextChainDowncast<C>(arg0, arg1) }, objectDropRest = { arg0: Own<ErrorImpl<Unit>>, arg1: RustTypeId -> contextChainDropRest<C>(arg0, arg1) }, objectBacktrace = { arg0: Ref<ErrorImpl<Unit>> -> contextBacktrace(arg0) })
    // As the cause is anyhow.Error, we already have a backtrace for it.
    val backtrace = null
    // Safety: passing vtable that operates on the right type.
    return Error.construct(error, vtable, backtrace)
}

/**
 * Get the backtrace for this Error.
 *
 * In order for the backtrace to be meaningful, one of the two environment
 * variables `RUST_LIB_BACKTRACE = 1` or `RUST_BACKTRACE = 1` must be defined
 * and `RUST_LIB_BACKTRACE` must not be `0`. Backtraces are somewhat
 * expensive to capture in Rust, so we don't necessarily want to be
 * capturing them all over the place all the time.
 *
 * - If you want panics and errors to both have backtraces, set
 *   `RUST_BACKTRACE = 1`;
 * - If you want only errors to have backtraces, set
 *   `RUST_LIB_BACKTRACE = 1`;
 * - If you want only panics to have backtraces, set `RUST_BACKTRACE = 1` and
 *   `RUST_LIB_BACKTRACE = 0`.
 *
 * # Stability
 *
 * Standard library backtraces are only available when using Rust &ge;
 * 1.65. On older compilers, this function is only available if the crate's
 * "backtrace" feature is enabled, and will use the `backtrace` crate as
 * the underlying backtrace implementation. The return type of this
 * function on old compilers is `(implementation Debug + Display)`.
 *
 * ```toml
 * [dependencies]
 * anyhow = { version = "1.0", features = ["backtrace"] }
 * ```
 */
public fun Error.backtrace(): io.github.kotlinmania.rustlang.std.backtrace.Backtrace = ErrorImpl.backtrace(this.inner.byRef())

/**
 * An iterator of the chain of source errors contained by this Error.
 *
 * This iterator will visit every error in the cause chain of this error
 * object, beginning with the error that this error object was created
 * from.
 *
 * # Example
 *
 * ```kotlin
 * import anyhow.Error
 * import io.github.kotlinmania.rustlang.core.io.error.ErrorKind
 *
 * fun underlyingIoErrorKind(error: Error): ErrorKind? {
 *     for (cause in error.chain()) {
 *         when (val matchVal = cause.downcastRef<io.github.kotlinmania.rustlang.core.io.error.Error>()) {
 *             null -> {}
 *             else -> {
 *                 val ioError = matchVal
 *                 return ioError.kind()
 *             }
 *         }
 *     }
 *     return null
 * }
 * ```
 */
public fun Error.chain(): Chain = ErrorImpl.chain(this.inner.byRef())

/**
 * The lowest level cause of this error &mdash; this error's cause's
 * cause's cause etc.
 *
 * The root cause is the last error in the iterator produced by
 * [`chain`][Error.chain].
 */
public fun Error.rootCause(): StdError = this.chain().last()!!

/**
 * Returns true if `E` is the type held by this error object.
 *
 * For errors with context, this method returns true if `E` matches the
 * type of the context `C` **or** the type of the error on which the
 * context has been attached. For details about the interaction between
 * context and downcasting, [see here].
 */
public inline fun <reified E> Error.isMatch(): Boolean = this.downcastRef<E>() != null

/**
 * Attempt to downcast the error object to a concrete type.
 */
public inline fun <reified E> Error.downcast(): Result<E, Error> {
    val target = RustTypeId.of<E>()
    val inner = this.inner.byMut()
    return run {
        // Use vtable to find NonNull<()> which points to a value of type E
        // somewhere inside the data structure.
        val addr1 =
            when (val matchVal = (vtable(inner.ptr).objectDowncast)(inner.byRef(), target)) {
                null -> { return Result.Err<E, Error>(this) }
                else -> {
                    val addr = matchVal
                    addr.byMut().extend()
                }
            }
        // Prepare to read E out of the data structure. We'll drop the rest
        // of the data structure separately so that E is not dropped.
        val outer = ManuallyDrop.new(this)
        // Read E from where the vtable found it.
        val error = addr1.cast().read()
        // Drop rest of the data structure outside of E.
        (vtable((outer).deref().inner.ptr).objectDropRest)((outer).deref().inner, target)
        ok(error)
    }
}

/**
 * Downcast this error object by reference.
 *
 * # Example
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result
 *
 * // If the error was caused by redaction, then return a tombstone instead
 * // of the content.
 * when (rootCause.downcastRef<DataStoreError>()) {
 *     is DataStoreError.Censored -> Result.Ok(Poll.Ready(REDACTED_CONTENT))
 *     null -> Result.Err(error)
 * }
 * ```
 */
public inline fun <reified E> Error.downcastRef(): E? {
    val target = RustTypeId.of<E>()
    return run {
        // Use vtable to find NonNull<()> which points to a value of type E
        // somewhere inside the data structure.
        val addr = ((vtable(this.inner.ptr).objectDowncast)(this.inner.byRef(), target) ?: return null)
        addr.cast().deref()
    }
}

/**
 * Downcast this error object by mutable reference.
 */
public inline fun <reified E> Error.downcastMut(): E? {
    val target = RustTypeId.of<E>()
    return run {
        // Use vtable to find NonNull<()> which points to a value of type E
        // somewhere inside the data structure.
        val addr = ((vtable(this.inner.ptr).objectDowncast)(this.inner.byRef(), target) ?: return null).byMut()
        addr.cast().derefMut()
    }
}

/**
 * Convert to a standard library error trait object.
 *
 * This is implemented as a cheap pointer cast that does not allocate or
 * deallocate memory. Like [anyhow.Error.fromBoxed], it's useful for
 * interop with other error libraries.
 *
 * The same conversion is also available as
 * <code style="display:inline;white-space:normal;">impl From&lt;anyhow.Error&gt;
 * for Holder&lt;dynamic Error + ThreadSafe + &apos;static&gt;</code>.
 *
 * If a backtrace was collected during construction of the `anyhow.Error`,
 * that backtrace remains accessible using the standard library `Error`
 * trait's provider API, but as a consequence, the resulting boxed error
 * can no longer be downcast to its original underlying type.
 *
 * ```kotlin
 * import anyhow.anyhow
 * import io.github.kotlinmania.rustlang.std.backtrace.Backtrace
 * import io.github.kotlinmania.rustlang.std.error.requestRef
 * import thiserror.Error
 *
 * @feature(errorGenericMemberAccess)
 * internal fun doctestEntry() {
 *     @error("...")
 *     open class MyError
 *     val anyhowError = anyhow(MyError())
 *     println("${anyhowError.backtrace()}")
 *     // has Backtrace
 *     check(anyhowError.downcastRef<MyError>() != null)
 *     // can downcast
 *     val boxedDynError = anyhowError.intoBoxedDynError()
 *     check(requestRef<Backtrace>(boxedDynError) != null)
 *     // has Backtrace
 *     check(boxedDynError.downcastRef<MyError>() == null)
 *     // can no longer downcast
 * }
 * ```
 *
 * [anyhow.Error.fromBoxed]: Self.fromBoxed
 */
public fun Error.intoBoxedDynError(): StdError {
    val outer = ManuallyDrop.new(this)
    return (vtable((outer).deref().inner.ptr).objectBoxed)((outer).deref().inner)
}

/**
 * Convert to a standard library error trait object.
 *
 * Unlike `self.intoBoxedDynError()`, this method relocates the
 * underlying error into a new allocation in order to make it downcastable
 * to `E` or `Holder<E>` for its original underlying error type. Any
 * backtrace collected during construction of the `anyhow.Error` is
 * discarded.
 *
 * ```kotlin
 * import anyhow.anyhow
 * import io.github.kotlinmania.rustlang.std.backtrace.Backtrace
 * import io.github.kotlinmania.rustlang.std.error.requestRef
 * import thiserror.Error
 *
 * @feature(errorGenericMemberAccess)
 * internal fun doctestEntry() {
 *     @error("...")
 *     open class MyError
 *     val anyhowError = anyhow(MyError())
 *     println("${anyhowError.backtrace()}")
 *     // has Backtrace
 *     check(anyhowError.downcastRef<MyError>() != null)
 *     // can downcast
 *     val boxedDynError = anyhowError.reallocateIntoBoxedDynErrorWithoutBacktrace()
 *     check(requestRef<Backtrace>(boxedDynError) == null)
 *     // Backtrace lost
 *     check(boxedDynError.downcastRef<MyError>() != null)
 *     // can downcast to &MyError
 *     check(boxedDynError.downcast<MyError>().isOk())
 *     // can downcast to Holder<MyError>
 * }
 * ```
 */
public fun Error.reallocateIntoBoxedDynErrorWithoutBacktrace(): StdError {
    val outer = ManuallyDrop.new(this)
    return (vtable((outer).deref().inner.ptr).objectReallocateBoxed)((outer).deref().inner)
}

public fun Error.provide(request: Request) {
    ErrorImpl.provide(this.inner.byRef(), request)
}

// Called by thiserror when you have `@source anyhow.Error`. This provide
// implementation includes the anyhow.Error's Backtrace if any, unlike
// deref'ing to dynamic Error where the provide implementation would include
// only the original error's Backtrace from before it got wrapped into an
// anyhow.Error.
public fun Error.thiserrorProvide(request: Request) {
    this.provide(request)
}

public fun <E> fromError(error: E): Error where E : StdError {
    val backtrace =
        when (requestRefBacktrace(((error as Any?) as io.github.kotlinmania.rustlang.core.error.Error))) {
            null -> Backtrace.capture()
            else -> null
        }
    return Error.constructFromStd(error, backtrace)
}

public fun Error.deref(): StdError = ErrorImpl.error(this.inner.byRef())

public fun Error.derefMut(): StdError = ErrorImpl.errorMut(this.inner.byMut())

public fun Error.fmt(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = ErrorImpl.display(this.inner.byRef(), formatter)

public fun Error.drop() {
    run {
        // Invoke the vtable's drop behavior.
        (vtable(this.inner.ptr).objectDrop)(this.inner)
    }
}

public open class ErrorVTable(
    public var objectDrop: FnCallback,
    public var objectRef: FnCallback1,
    public var objectBoxed: FnCallback2,
    public var objectReallocateBoxed: FnCallback2,
    public var objectDowncast: FnCallback3,
    public var objectDropRest: FnCallback4,
    public var objectBacktrace: FnCallback5,
) {
    public companion object
}

// Safety: requires layout of *e to match ErrorImpl<E>.
internal fun objectDrop(e: Own<ErrorImpl<Unit>>) {
    // Cast back to ErrorImpl<E> so that the allocator receives the correct
    // Layout to deallocate the Holder's memory.
    val unerasedOwn = e.cast()
    drop(unerasedOwn.boxed())
}

// Safety: requires layout of *e to match ErrorImpl<E>.
internal fun objectDropFront(e: Own<ErrorImpl<Unit>>, target: RustTypeId) {
    // Drop the fields of ErrorImpl other than E as well as the Holder allocation,
    // without dropping E itself. This is used by downcast after doing a
    // ptr.read to take ownership of the E.
    val unerasedOwn = e.cast()
    drop(unerasedOwn.boxed())
}

// Safety: requires layout of *e to match ErrorImpl<E>.
internal fun <E> objectRef(e: Ref<ErrorImpl<Unit>>): Ref<StdError> where E : StdError {
    // Attach E's native StdError vtable onto a pointer to self._object.
    val unerasedRef = e.cast()
    return Ref.fromRaw<StdError>(NonNull.newUnchecked(addrOf(rustDerefPtr<ErrorImpl<E>>(unerasedRef.asPtr()).obj).castMut()))
}

// Safety: requires layout of *e to match ErrorImpl<E>.
internal fun <E> objectBoxed(e: Own<ErrorImpl<Unit>>): StdError where E : StdError {
    // Attach ErrorImpl<E>'s native StdError vtable. The StdError impl is below.
    val unerasedOwn = e.cast()
    return unerasedOwn.boxed()
}

// Safety: requires layout of *e to match ErrorImpl<E>.
internal fun <E> objectReallocateBoxed(e: Own<ErrorImpl<Unit>>): StdError where E : StdError {
    // Attach E's native StdError vtable.
    val unerasedOwn = e.cast()
    return unerasedOwn.boxed().obj
}

// Safety: requires layout of *e to match ErrorImpl<E>.
internal inline fun <reified E> objectDowncast(e: Ref<ErrorImpl<Unit>>, target: RustTypeId): Ref<Unit>? =
    if (RustTypeId.of<E>() == target) {
        // Caller is looking for an E pointer and e is ErrorImpl<E>, take a
        // pointer to its E field.
        val unerasedRef = e.cast()
        Ref.fromRaw<Unit>(NonNull.newUnchecked(addrOf(rustDerefPtr<ErrorImpl<E>>(unerasedRef.asPtr()).obj).castMut())).cast()
    } else {
        null
    }

internal fun noBacktrace(e: Ref<ErrorImpl<Unit>>): Backtrace? = null

// Safety: requires layout of *e to match ErrorImpl<ContextError<C, E>>.
internal inline fun <reified C, reified E> contextDowncast(e: Ref<ErrorImpl<Unit>>, target: RustTypeId): Ref<Unit>? =
    if (RustTypeId.of<C>() == target) {
        val unerasedRef = e.cast()
        val unerased = unerasedRef.deref()
        Ref.new(unerased.obj.context).cast()
    } else if (RustTypeId.of<E>() == target) {
        val unerasedRef1 = e.cast()
        val unerased1 = unerasedRef1.deref()
        Ref.new(unerased1.obj.error).cast()
    } else {
        null
    }

// Safety: requires layout of *e to match ErrorImpl<ContextError<C, E>>.
internal inline fun <reified C> contextDropRest(e: Own<ErrorImpl<Unit>>, target: RustTypeId) {
    // Called after downcasting by value to either the C or the E and doing a
    // ptr.read to take ownership of that value.
    if (RustTypeId.of<C>() == target) {
        val unerasedOwn = e.cast()
        drop(unerasedOwn.boxed())
    } else {
        val unerasedOwn1 = e.cast()
        drop(unerasedOwn1.boxed())
    }
}

// Safety: requires layout of *e to match ErrorImpl<ContextError<C, Error>>.
internal inline fun <reified C> contextChainDowncast(e: Ref<ErrorImpl<Unit>>, target: RustTypeId): Ref<Unit>? {
    val unerasedRef = e.cast()
    val unerased = unerasedRef.deref()
    return if (RustTypeId.of<C>() == target) {
        Ref.new(unerased.obj.context).cast()
    } else {
        // Recurse down the context chain per the inner error's vtable.
        val source = unerased.obj.error
        (vtable(source.inner.ptr).objectDowncast)(source.inner.byRef(), target)
    }
}

// Safety: requires layout of *e to match ErrorImpl<ContextError<C, Error>>.
internal inline fun <reified C> contextChainDropRest(e: Own<ErrorImpl<Unit>>, target: RustTypeId) {
    // Called after downcasting by value to either the C or one of the causes
    // and doing a ptr.read to take ownership of that value.
    if (RustTypeId.of<C>() == target) {
        val unerasedOwn = e.cast()
        // Drop the entire rest of the data structure rooted in the next Error.
        drop(unerasedOwn.boxed())
    } else {
        val unerasedOwn1 = e.cast()
        val unerased = unerasedOwn1.boxed()
        // Read the Own<ErrorImpl> from the next error.
        val inner = unerased.obj.error.inner
        drop(unerased)
        val vtable = vtable(inner.ptr)
        // Recursively drop the next error using the same target typeid.
        (vtable.objectDropRest)(inner, target)
    }
}

// Safety: requires layout of *e to match ErrorImpl<ContextError<C, Error>>.
internal fun contextBacktrace(e: Ref<ErrorImpl<Unit>>): Backtrace? {
    val unerasedRef = e.cast()
    val unerased = unerasedRef.deref()
    val backtrace = ErrorImpl.backtrace(unerased.obj.error.inner.byRef())
    return backtrace
}

// NOTE: If working with `ErrorImpl<Unit>`, references should be avoided in favor
// of raw pointers and `NonNull`.
// repr C to ensure that E remains in the final position.
public open class ErrorImpl<E>(
    public var vtable: ErrorVTable,
    public var backtrace: Backtrace?,
    // NOTE: Don't use directly. Use only through vtable. Erased type may have
    // different alignment.
    public var obj: E,
) {
    public open fun erase(): Ref<ErrorImpl<Unit>> {
        // Erase the concrete type of E but preserve the vtable in self.vtable
        // for manipulating the resulting thin pointer. This is analogous to an
        // unsize coercion.
        return Ref.new(this).cast()
    }

    public open fun fmt(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = ErrorImpl.debug(this.erase(), formatter)

    public open fun fmtDisplay(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = formatter.append((ErrorImpl.error(this.erase())).toString())

    public companion object {
        public fun error(thisRef: Ref<ErrorImpl<Unit>>): StdError {
            // Use vtable to attach E's native StdError vtable for the right
            // original type E.
            return (vtable((thisRef).value.ptr).objectRef)(thisRef).deref()
        }

        public fun errorMut(thisRef: Mut<ErrorImpl<Unit>>): StdError {
            // Use vtable to attach E's native StdError vtable for the right
            // original type E.
            return (vtable(thisRef.ptr).objectRef)(thisRef.byRef()).byMut().derefMut()
        }

        public fun backtrace(thisRef: Ref<ErrorImpl<Unit>>): Backtrace {
            // This unwrap can only panic if the underlying error's backtrace method
            // is nondeterministic, which would only happen in maliciously
            // constructed code.
            return ((thisRef.deref().backtrace ?: run closure@{
                return@closure requestRefBacktrace(ErrorImpl.error(thisRef))
                return@closure (vtable((thisRef).value.ptr).objectBacktrace)(thisRef)
            }) ?: error("backtrace capture failed"))
        }

        public fun provide(thisRef: Ref<ErrorImpl<Unit>>, request: Request) {
            when (val matchVal = thisRef.deref().backtrace) {
                null -> {}
                else -> {
                    val backtrace = matchVal
                    provideRefBacktrace(request, backtrace)
                }
            }
            io.github.kotlinmania.anyhow.nightly.provide(ErrorImpl.error(thisRef), request)
        }

        public fun chain(thisRef: Ref<ErrorImpl<Unit>>): Chain = Chain.new(ErrorImpl.error(thisRef))
    }
}

// Reads the vtable out of `p`. This is the same as `p.asRef().vtable`, but
// avoids converting `p` into a reference.
internal fun vtable(p: NonNull): ErrorVTable {
    // NOTE: This assumes that `ErrorVTable` is the first field of ErrorImpl.
    return rustDerefPtr<ErrorVTable>(((p.asPtr()).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }))
}

// repr C to ensure that ContextError<C, E> has the same layout as
// ContextError<ManuallyDrop<C>, E> and ContextError<C, ManuallyDrop<E>>.
public open class ContextError<C, E>(
    public var context: C,
    public var error: E,
) {
    public companion object {
        public fun <C, E> typeLayout(typeLayoutC: TypeLayout<C>, typeLayoutE: TypeLayout<E>): TypeLayout<ContextError<C, E>> =
            object : TypeLayout<ContextError<C, E>> {
                override val alignBytes: Long = listOf(1L, typeLayoutC.alignBytes, typeLayoutE.alignBytes).max()
                private val off1: Long = alignUpBytes(typeLayoutC.sizeBytes, typeLayoutE.alignBytes)
                override val sizeBytes: Long = alignUpBytes((off1 + typeLayoutE.sizeBytes), alignBytes)
                override fun readNative(addr: Long): ContextError<C, E> =
                    ContextError(
                        (typeLayoutC).readNative(addr),
                        (typeLayoutE).readNative(addr + off1),
                    )
                override fun writeNative(addr: Long, value: ContextError<C, E>) {
                    (typeLayoutC).writeNative(addr, value.context)
                    (typeLayoutE).writeNative(addr + off1, value.error)
                }
                override fun readBytes(buf: ByteArray, offset: Int): ContextError<C, E> =
                    ContextError(
                        (typeLayoutC).readBytes(buf, offset),
                        (typeLayoutE).readBytes(buf, offset + off1.toInt()),
                    )
                override fun writeBytes(buf: ByteArray, offset: Int, value: ContextError<C, E>) {
                    (typeLayoutC).writeBytes(buf, offset, value.context)
                    (typeLayoutE).writeBytes(buf, offset + off1.toInt(), value.error)
                }
            }
    }
}

public fun <E> ErrorImpl<E>.source(): StdError? where E : StdError = ErrorImpl.error(this.erase()).source()

public fun <E> ErrorImpl<E>.provide(request: Request) where E : StdError {
    ErrorImpl.provide(this.erase(), request)
}

public fun fromBoxStdError(error: Error): StdError = error.intoBoxedDynError()

public fun fromBoxStdErrorError(error: Error): StdError = error.intoBoxedDynError()

public fun Error.asRef(): StdError = this.deref()

public fun Error.asRefStdError(): StdError = this.deref()
