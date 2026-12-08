// port-lint: source ptr.rs
package io.github.kotlinmania.anyhow.ptr

import io.github.kotlinmania.rustlang.alloc.boxed.Box
import io.github.kotlinmania.rustlang.alloc.boxed.fromRaw
import io.github.kotlinmania.rustlang.alloc.boxed.intoRaw
import io.github.kotlinmania.rustlang.alloc.boxed.new
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.rustDerefPtr
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.rustlang.core.ptr.mutptr.castConst
import io.github.kotlinmania.rustlang.core.ptr.mutptr.read
import io.github.kotlinmania.rustlang.core.ptr.nonnull.NonNull
import io.github.kotlinmania.rustlang.core.slice.asPtr

public open class Own<T> internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<NonNull> = UnresolvedTypeLayout(),
) {
    public var ptr: NonNull
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) { fieldLayout.writeNative(fieldStorage.rawAddress, value) }

    internal constructor(ptr: NonNull, fieldLayout: TypeLayout<NonNull> = UnresolvedTypeLayout()) : this(allocateNativeCell(ptr, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Own<T>> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Own<T>(ptr, layout) }, { it.ptr })

    public open fun clone(): Own<T> = Own(this.ptr)

    public open fun <Target> cast(): Own<Target> = Own<Target>(ptr = this.ptr.cast(), fieldLayout = this.fieldLayout)

    public open fun boxed(): T = Box.fromRaw<T>(this.ptr.asPtr()).deref()

    public open fun byRef(): Ref<T> = Ref<T>(ptr = this.ptr, lifetime = PhantomData())

    public open fun byMut(): Mut<T> = Mut<T>(ptr = this.ptr, lifetime = PhantomData())

    public companion object {
        public operator fun <T> invoke(ptr: NonNull, fieldLayout: TypeLayout<NonNull> = UnresolvedTypeLayout()): Own<T> = Own<T>(ptr, fieldLayout)

        public fun <T> fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<NonNull> = UnresolvedTypeLayout()): Own<T> = Own<T>(fieldStorage, fieldLayout)

        public fun <T> new(ptr: T, fieldLayout: TypeLayout<NonNull> = UnresolvedTypeLayout()): Own<T> = Own<T>(ptr = NonNull.newUnchecked(Box.intoRaw(Box.new(ptr))), fieldLayout = fieldLayout)
    }
}

public open class Ref<T>(
    public var ptr: NonNull,
    public var lifetime: PhantomData<T>,
) {
    public open fun clone(): Ref<T> = Ref(this.ptr, this.lifetime)

    public open fun <Target> cast(): Ref<Target> = Ref<Target>(ptr = (this).value.ptr.cast(), lifetime = PhantomData())

    public open fun byMut(): Mut<T> = Mut<T>(ptr = (this).value.ptr, lifetime = PhantomData())

    public open fun asPtr(): ConstPtr = (this).value.ptr.asPtr().castConst()

    public open fun deref(): T = rustDerefPtr<T>((this).value.ptr.asPtr())

    public companion object {
        public fun <T> new(ptr: T): Ref<T> = Ref<T>(ptr = NonNull.from(ptr), lifetime = PhantomData())

        public fun <T> fromRaw(ptr: NonNull): Ref<T> = Ref<T>(ptr = ptr, lifetime = PhantomData())
    }
}

public open class Mut<T>(
    public var ptr: NonNull,
    public var lifetime: PhantomData<T>,
) {
    public open fun clone(): Mut<T> = Mut(this.ptr, this.lifetime)

    public open fun <Target> cast(): Mut<Target> = Mut<Target>(ptr = this.ptr.cast(), lifetime = PhantomData())

    public open fun byRef(): Ref<T> = Ref<T>(ptr = this.ptr, lifetime = PhantomData())

    public open fun extend(): Mut<T> = Mut<T>(ptr = this.ptr, lifetime = PhantomData())

    public open fun derefMut(): T = rustDerefPtr<T>(this.ptr.asPtr())

    public open fun read(): T = this.ptr.asPtr().read()

    public companion object
}

// Force turbofish on all calls of `.cast<U>()`.
public interface CastTo<out Target>
