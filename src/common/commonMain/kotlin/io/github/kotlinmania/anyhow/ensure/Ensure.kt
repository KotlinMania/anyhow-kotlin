// port-lint: source ensure.rs
package io.github.kotlinmania.anyhow.ensure

import io.github.kotlinmania.anyhow.Error
import io.github.kotlinmania.anyhow.error.msg
import io.github.kotlinmania.anyhow.ok
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.fmt.write
import io.github.kotlinmania.rustlang.core.io.write.Write
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.mem.linearSliceView
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.copyNonoverlapping
import io.github.kotlinmania.rustlang.core.ptr.mutptr.add
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.rustlang.core.ptr.mutptr.replace
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.str.fromUtf8Unchecked

public interface BothDebug {
    public fun dispatchEnsure(msg: String): Error
}

public fun <A, B> Pair<A, B>.dispatchEnsure(msg: String): Error = render(msg, this.first, this.second)

public interface NotBothDebug {
    public fun dispatchEnsure(msg: String): Error
}

public open class Buf internal constructor(
    bytesCtorArg: MutableList<MaybeUninit<UByte>>,
    public var written: Int,
) : Write<Buf> {
    public var bytes: MutableList<MaybeUninit<UByte>> = bytesCtorArg
        internal set

    public open fun asStr(): String = fromUtf8Unchecked(linearSliceView(this.bytes.asPtr().cast(), this.written, PrimitiveLayouts.U8))

    public override fun writeStr(s: String): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> {
        if (ArrayDeque(s.encodeToByteArray().map { it.toUByte() }).any({ b -> b == 32u.toUByte() || b == 10u.toUByte() })) {
            return Result.Err<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(io.github.kotlinmania.rustlang.core.fmt.Error())
        }
        val remaining = this.bytes.size - this.written
        if (s.length > remaining) {
            return Result.Err<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(io.github.kotlinmania.rustlang.core.fmt.Error())
        }
        run {
            copyNonoverlapping<UByte>(s.encodeToByteArray().asPtr(), this.bytes.asMutPtr().add(this.written, UnresolvedTypeLayout<MaybeUninit<UByte>>()).cast(), s.length, typeLayoutT = PrimitiveLayouts.U8)
        }
        this.written += s.length
        return ok(Unit)
    }

    public companion object {
        public operator fun invoke(
            bytes: MutableList<MaybeUninit<UByte>>,
            written: Int,
        ): Buf = Buf(
            bytesCtorArg = bytes,
            written = written,
        )

        public fun new(): Buf = Buf(bytes = run { val repeatElem0 = MaybeUninit.uninit(PrimitiveLayouts.U8); MutableList(40) { repeatElem0 } }, written = 0)
    }
}

internal fun render(msg: String, lhs: Any, rhs: Any): Error {
    val lhsBuf = Buf.new()
    if (write(lhsBuf, "$lhs").isOk()) {
        val rhsBuf = Buf.new()
        if (write(rhsBuf, "$rhs").isOk()) {
            val lhsStr = lhsBuf.asStr()
            val rhsStr = rhsBuf.asStr()
            // "(msg) ((lhs) vs (rhs))"
            val len = msg.length + 2 + lhsStr.length + 4 + rhsStr.length + 1
            val string = RustAllocString.withCapacity(len)
            string.pushStr(msg)
            string.pushStr(" (")
            string.pushStr(lhsStr)
            string.pushStr(" vs ")
            string.pushStr(rhsStr)
            string.push(')')
            return Error.msg(string)
        }
    }
    return Error.msg(msg)
}

private const val PARSE_ENSURE_TEMPLATE: String = "fancyEnsure(\$(\$lhs) +, \$op, \$(\$rhs) +)"

private const val PARSE_ENSURE_TEMPLATE_1: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_2: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_3: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_4: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_5: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_6: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$deref) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_7: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$not) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_8: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$neg) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_9: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$let) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_10: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$lifetime \$colon) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_11: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_12: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$raw \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_13: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$raw \$const) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_14: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_15: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$andand \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_16: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$andand \$raw \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_17: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$andand \$raw \$const) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_18: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$andand) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_19: String = "parseEnsure(0(cond \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$ifBranch) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_20: String = "parseEnsure(0(cond \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$match) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_21: String = "parseEnsure(0(cond \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$whileLoop) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_22: String = "parseEnsure(pat(cond \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$forLoop) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_23: String = "parseEnsure(cond \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$brace) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_24: String = "parseEnsure(0(cond \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$elseBranch \$ifBranch) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_25: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$elseBranch \$brace) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_26: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) \$parse \$dup \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_27: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$paren) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_28: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bracket) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_29: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$brace) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_30: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$loop \$block) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_31: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$async \$block) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_32: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$async \$move \$block) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_33: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$unsafe \$block) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_34: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$const \$block) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_35: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$literal) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_36: String = "parseEnsure(epath(atom \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_37: String = "parseEnsure(epath(atom \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_38: String = "parseEnsure(type(qpath(epath(atom \$stack))) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_39: String = "parseEnsure(generic(epath \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_40: String = "parseEnsure(type(qpath(tpath(arglist(epath \$stack)))) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_41: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_42: String = "parseEnsure(generic(epath \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$larrow) \$(\$parse) * }(\$(\$dup) *) \$(\$dup) *)"

private const val PARSE_ENSURE_TEMPLATE_43: String = "parseEnsure(epath \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_44: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bang \$args) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_45: String = "parseEnsure(\$pop(split \$stack) \$bail(\$(\$fuel) *) \$parse \$dup \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_46: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) \$parse \$dup \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_47: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$paren) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_48: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bracket) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_49: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$brace) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_50: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$question) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_51: String = "parseEnsure(generic(atom \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$dot \$ident \$colons \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_52: String = "parseEnsure(type(qpath(tpath(arglist(atom \$stack)))) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$dot \$ident \$colons \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_53: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_54: String = "parseEnsure(generic(atom \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$dot \$ident \$colons \$larrow) \$(\$parse) * }(\$(\$dup) *) \$(\$dup) *)"

private const val PARSE_ENSURE_TEMPLATE_55: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$dot \$field) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_56: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_57: String = "parseEnsure(atom \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$dot \$index) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_58: String = "parseEnsure(type(atom \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$asTarget) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_59: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bracket) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_60: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$paren) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_61: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$star \$const) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_62: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$star \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_63: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$lifetime \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_64: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_65: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$lifetime) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_66: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_67: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$lifetime \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_68: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_69: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and \$lifetime) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_70: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_71: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_72: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$unsafe) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_73: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_74: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$extern \$abi) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_75: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$extern) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_76: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$fn \$paren \$arrow) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_77: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$fn \$paren) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_78: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$impl) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_79: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$dyn) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_80: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$wild) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_81: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$never) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_82: String = "parseEnsure(generic(type \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$forLoop \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_83: String = "parseEnsure(tpath \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_84: String = "parseEnsure(tpath \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_85: String = "parseEnsure(type(qpath(tpath \$stack)) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_86: String = "parseEnsure(generic(tpath \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_87: String = "parseEnsure(type(qpath(tpath(arglist(tpath \$stack)))) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_88: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_89: String = "parseEnsure(generic(tpath \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$larrow) \$(\$parse) * }(\$(\$dup) *) \$(\$dup) *)"

private const val PARSE_ENSURE_TEMPLATE_90: String = "parseEnsure(generic(tpath \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_91: String = "parseEnsure(type(qpath(tpath(arglist(tpath \$stack)))) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_92: String = "parseEnsure(generic(tpath \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$larrow) \$(\$parse) * }(\$(\$dup) *) \$(\$dup) *)"

private const val PARSE_ENSURE_TEMPLATE_93: String = "parseEnsure(tpath \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_94: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$paren \$arrow) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_95: String = "parseEnsure(obj \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$paren) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_96: String = "parseEnsure(type \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$paren \$arrow) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_97: String = "parseEnsure(obj \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$paren) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_98: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bang \$args) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_99: String = "parseEnsure(obj \$stack \$bail(\$(\$fuel) *) \$parse \$dup \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_100: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$rangle \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_101: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$rangle \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_102: String = "parseEnsure(type(qpath \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$asTarget) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_103: String = "parseEnsure(tpath(arglist \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$plus \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_104: String = "parseEnsure(tpath(arglist \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$plus \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_105: String = "parseEnsure(\$pop(split \$stack) \$bail(\$(\$fuel) *) \$parse \$dup \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_106: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) \$parse \$dup \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_107: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$rangle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_108: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$rangle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_109: String = "parseEnsure(\$pop(split \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) *) \$(\$parse) * }(\$rangle \$(\$rest) *) \$rangle \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_110: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_111: String = "parseEnsure(generic \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$neg) \$(\$parse) * }(\$(\$dup) *) \$(\$dup) *)"

private const val PARSE_ENSURE_TEMPLATE_112: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_113: String = "parseEnsure(arglist \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$literal) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_114: String = "parseEnsure(arglist \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$brace) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_115: String = "parseEnsure(arglist \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$lifetime) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_116: String = "parseEnsure(type(arglist \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$assoc \$eq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_117: String = "parseEnsure(type(arglist \$stack) \$bail(\$(\$fuel) *) \$parse \$dup \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_118: String = "parseEnsure(generic \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$comma) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_119: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) *) \$rangle \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_120: String = "parseEnsure(\$pop \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$rangle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_121: String = "parseEnsure(\$pop(split \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) *) \$(\$parse) * }(\$rangle \$(\$rest) *) \$rangle \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_122: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$pipe) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_123: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$eq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_124: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$input) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_125: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$ref) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_126: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$mut) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_127: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$at) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_128: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_129: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$neg) \$(\$parse) * }(\$(\$dup) *) \$(\$dup) *)"

private const val PARSE_ENSURE_TEMPLATE_130: String = "fallbackEnsure(\$(\$bail) *)"

private const val PARSE_ENSURE_TEMPLATE_131: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$literal) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_132: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$range) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_133: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$range) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_134: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_135: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$andand) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_136: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$paren) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_137: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bracket) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_138: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$brace) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_139: String = "parseEnsure(pat \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$wild) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_140: String = "parseEnsure(epath(pat \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$colons \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_141: String = "parseEnsure(epath(pat \$stack) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$ident) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_142: String = "parseEnsure(type(qpath(epath(pat \$stack))) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$langle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_143: String = "parseEnsure(0() \$bail(\$(\$fuel) *) { () \$(\$parse) * (\$(\$buf) *) \$eq }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_144: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$eq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_145: String = "parseEnsure(0() \$bail(\$(\$fuel) *) { () \$(\$parse) * (\$(\$buf) *) \$le }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_146: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$le) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_147: String = "parseEnsure(0() \$bail(\$(\$fuel) *) { () \$(\$parse) * (\$(\$buf) *) \$lt }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_148: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$lt) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_149: String = "parseEnsure(0() \$bail(\$(\$fuel) *) { () \$(\$parse) * (\$(\$buf) *) \$ne }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_150: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$ne) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_151: String = "parseEnsure(0() \$bail(\$(\$fuel) *) { () \$(\$parse) * (\$(\$buf) *) \$ge }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_152: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$ge) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_153: String = "parseEnsure(0() \$bail(\$(\$fuel) *) { () \$(\$parse) * (\$(\$buf) * >)> }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_154: String = "parseEnsure(0() \$bail(\$(\$fuel) *) { () \$(\$parse) * (\$(\$buf) *) \$gt }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_155: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$rangle) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_156: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$gt) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_157: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$add) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_158: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$sub) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_159: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$mul) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_160: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$div) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_161: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$rem) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_162: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bitxor) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_163: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bitand) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_164: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bitor) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_165: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$shl) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_166: String = "parseEnsure(0 \$stack \$bail(\$(\$fuel) *) { (\$(\$buf) * \$shr) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_167: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$and) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_168: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$or) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_169: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$assign) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_170: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$addeq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_171: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$subeq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_172: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$muleq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_173: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$diveq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_174: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$remeq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_175: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bitxoreq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_176: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bitandeq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_177: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$bitoreq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_178: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$shleq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_179: String = "parseEnsure(0(\$(\$stack) *) \$bail(\$(\$fuel) *) { (\$(\$buf) * \$shreq) \$(\$parse) * }(\$(\$rest) *) \$(\$rest) *)"

private const val PARSE_ENSURE_TEMPLATE_180: String = "fallbackEnsure(\$(\$bail) *)"

private const val FANCY_ENSURE_TEMPLATE: String = "when (\$lhs, \$rhs) { (lhs, rhs) -> { ifBranch(lhs \$op rhs) { import { BothDebug, NotBothDebug }; ret Err((lhs, rhs).dispatchEnsure(concat(\"Condition failed: `\", stringify(\$lhs), \" \", stringify(\$op), \" \", stringify(\$rhs), \"`\",),)); } } }"

private const val FALLBACK_ENSURE_TEMPLATE: String = "ifBranch not(\$cond) { ret Err(Error.msg(concat(\"Condition failed: `\", stringify(\$cond), \"`\"))); }"

private const val FALLBACK_ENSURE_TEMPLATE_1: String = "ifBranch not(\$cond) { ret Err(anyhow(\$msg)); }"

private const val FALLBACK_ENSURE_TEMPLATE_2: String = "ifBranch not(\$cond) { ret Err(anyhow(\$err)); }"

private const val FALLBACK_ENSURE_TEMPLATE_3: String = "ifBranch not(\$cond) { ret Err(anyhow(\$fmt, \$(\$arg) *)); }"

public fun parseEnsure(bail: String = "", fuel: String = "", rhs: String = "", lhs: String = "", op: String = "", dup: String = "", stack: String = "", parse: String = "", rest: String = "", buf: String = "", deref: String = "", not: String = "", neg: String = "", let: String = "", lifetime: String = "", colon: String = "", label: String = "", and: String = "", mut: String = "", raw: String = "", const: String = "", andand: String = "", ifBranch: String = "", match: String = "", whileLoop: String = "", forLoop: String = "", brace: String = "", block: String = "", elseBranch: String = "", paren: String = "", content: String = "", bracket: String = "", array: String = "", loop: String = "", body: String = "", async: String = "", move: String = "", unsafe: String = "", literal: String = "", lit: String = "", colons: String = "", ident: String = "", i: String = "", langle: String = "", larrow: String = "", pop: String = "", bang: String = "", args: String = "", mac: String = "", call: String = "", index: String = "", init: String = "", question: String = "", dot: String = "", field: String = "", asTarget: String = "", star: String = "", l: String = "", abi: String = "", extern: String = "", fn: String = "", arrow: String = "", impl: String = "", dyn: String = "", wild: String = "", never: String = "", rangle: String = "", plus: String = "", assoc: String = "", eq: String = "", comma: String = "", pipe: String = "", input: String = "", ref: String = "", at: String = "", range: String = "", le: String = "", lt: String = "", ne: String = "", ge: String = "", gt: String = "", add: String = "", sub: String = "", mul: String = "", div: String = "", rem: String = "", bitxor: String = "", bitand: String = "", bitor: String = "", shl: String = "", shr: String = "", or: String = "", assign: String = "", addeq: String = "", subeq: String = "", muleq: String = "", diveq: String = "", remeq: String = "", bitxoreq: String = "", bitandeq: String = "", bitoreq: String = "", shleq: String = "", shreq: String = "", state: String = "", clause: String = ""): String =
    when {
        clause == "atom ~ . < -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dot.isNotEmpty() && ident.isNotEmpty() && colons.isNotEmpty() && larrow.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$dot" to dot, "\$ident" to ident, "\$colons" to colons, "\$larrow" to larrow, "\$dup" to dup, "\$i" to i).fold(PARSE_ENSURE_TEMPLATE_54) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ . <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dot.isNotEmpty() && ident.isNotEmpty() && colons.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$dot" to dot, "\$ident" to ident, "\$colons" to colons, "\$langle" to langle, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_51) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ . < <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dot.isNotEmpty() && ident.isNotEmpty() && colons.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$dot" to dot, "\$ident" to ident, "\$colons" to colons, "\$langle" to langle, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_52) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ & & var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && lifetime.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && l.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$lifetime" to lifetime, "\$mut" to mut, "\$l" to l, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_67) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "qpath split ~ > >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_100) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "qpath ~ >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_101) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ & var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && lifetime.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && l.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$lifetime" to lifetime, "\$mut" to mut, "\$l" to l, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_63) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ & & raw var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && andand.isNotEmpty() && raw.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$andand" to andand, "\$raw" to raw, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_16) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ & & raw const" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && andand.isNotEmpty() && raw.isNotEmpty() && const.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$andand" to andand, "\$raw" to raw, "\$const" to const, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_17) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ async move" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && async.isNotEmpty() && move.isNotEmpty() && block.isNotEmpty() && dup.isNotEmpty() && body.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$async" to async, "\$move" to move, "\$block" to block, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_32) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "epath ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bang.isNotEmpty() && args.isNotEmpty() && dup.isNotEmpty() && mac.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bang" to bang, "\$args" to args, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_44) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ & &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && lifetime.isNotEmpty() && dup.isNotEmpty() && l.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$lifetime" to lifetime, "\$l" to l, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_69) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ - >" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && fn.isNotEmpty() && paren.isNotEmpty() && arrow.isNotEmpty() && dup.isNotEmpty() && args.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$fn" to fn, "\$paren" to paren, "\$arrow" to arrow, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_76) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && fn.isNotEmpty() && paren.isNotEmpty() && dup.isNotEmpty() && args.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$fn" to fn, "\$paren" to paren, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_77) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ - >" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && paren.isNotEmpty() && arrow.isNotEmpty() && dup.isNotEmpty() && args.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$paren" to paren, "\$arrow" to arrow, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_96) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bang.isNotEmpty() && args.isNotEmpty() && dup.isNotEmpty() && mac.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bang" to bang, "\$args" to args, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_98) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "obj arglist ~ +" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && plus.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$plus" to plus, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_103) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ & raw var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && raw.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$raw" to raw, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_12) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ & raw const" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && raw.isNotEmpty() && const.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$raw" to raw, "\$const" to const, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_13) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && lifetime.isNotEmpty() && dup.isNotEmpty() && l.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$lifetime" to lifetime, "\$l" to l, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_65) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && lifetime.isNotEmpty() && colon.isNotEmpty() && dup.isNotEmpty() && label.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$lifetime" to lifetime, "\$colon" to colon, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_10) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ & & var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && andand.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$andand" to andand, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_15) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "cond ~ elseBranch" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && elseBranch.isNotEmpty() && brace.isNotEmpty() && dup.isNotEmpty() && block.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$elseBranch" to elseBranch, "\$brace" to brace, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_25) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ loop" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && loop.isNotEmpty() && block.isNotEmpty() && dup.isNotEmpty() && body.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$loop" to loop, "\$block" to block, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_30) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ async" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && async.isNotEmpty() && block.isNotEmpty() && dup.isNotEmpty() && body.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$async" to async, "\$block" to block, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_31) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ unsafe" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && unsafe.isNotEmpty() && block.isNotEmpty() && dup.isNotEmpty() && body.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$unsafe" to unsafe, "\$block" to block, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_33) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ const" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && const.isNotEmpty() && block.isNotEmpty() && dup.isNotEmpty() && body.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$const" to const, "\$block" to block, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_34) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_36) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "epath ~ < -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && larrow.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$larrow" to larrow, "\$dup" to dup).fold(PARSE_ENSURE_TEMPLATE_42) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "epath ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_43) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ ." && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dot.isNotEmpty() && field.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$dot" to dot, "\$field" to field, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_55) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ ." && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dot.isNotEmpty() && index.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$dot" to dot, "\$index" to index, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_57) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bracket.isNotEmpty() && dup.isNotEmpty() && content.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bracket" to bracket, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_59) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && paren.isNotEmpty() && dup.isNotEmpty() && content.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$paren" to paren, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_60) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ & & var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_68) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ extern" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && extern.isNotEmpty() && abi.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$extern" to extern, "\$abi" to abi, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_74) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_83) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ < -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && larrow.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$larrow" to larrow, "\$dup" to dup).fold(PARSE_ENSURE_TEMPLATE_92) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_93) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ - >" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && paren.isNotEmpty() && arrow.isNotEmpty() && dup.isNotEmpty() && args.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$paren" to paren, "\$arrow" to arrow, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_94) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && paren.isNotEmpty() && dup.isNotEmpty() && args.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$paren" to paren, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_97) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "obj arglist ~ +" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && plus.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$plus" to plus, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_104) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~ =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && assoc.isNotEmpty() && eq.isNotEmpty() && dup.isNotEmpty() && ident.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$assoc" to assoc, "\$eq" to eq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_116) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_140) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ & var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_11) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ & var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_64) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ & &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && andand.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$andand" to andand, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_18) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom cond ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && brace.isNotEmpty() && dup.isNotEmpty() && block.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$brace" to brace, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_23) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "cond ~ elseBranch ifBranch" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && elseBranch.isNotEmpty() && ifBranch.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$elseBranch" to elseBranch, "\$ifBranch" to ifBranch, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_24) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && paren.isNotEmpty() && dup.isNotEmpty() && content.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$paren" to paren, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_27) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bracket.isNotEmpty() && dup.isNotEmpty() && array.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bracket" to bracket, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_28) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && brace.isNotEmpty() && dup.isNotEmpty() && block.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$brace" to brace, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_29) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && literal.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$literal" to literal, "\$lit" to lit, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_35) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_37) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "epath ~ <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_39) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "epath ~ < <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_40) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && paren.isNotEmpty() && dup.isNotEmpty() && call.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$paren" to paren, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_47) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bracket.isNotEmpty() && dup.isNotEmpty() && index.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bracket" to bracket, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_48) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && brace.isNotEmpty() && dup.isNotEmpty() && init.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$brace" to brace, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_49) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ * const" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && star.isNotEmpty() && const.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$star" to star, "\$const" to const, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_61) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ * var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && star.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$star" to star, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_62) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ & &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_70) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ extern unsafe" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && unsafe.isNotEmpty() && abi.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$unsafe" to unsafe, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_72) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ unused" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && wild.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$wild" to wild, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_80) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && never.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$never" to never, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_81) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ forLoop <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && forLoop.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$forLoop" to forLoop, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_82) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_84) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ < -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && larrow.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$larrow" to larrow, "\$dup" to dup).fold(PARSE_ENSURE_TEMPLATE_89) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_90) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ < <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && colons.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$colons" to colons, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_91) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && paren.isNotEmpty() && dup.isNotEmpty() && args.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$paren" to paren, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_95) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic split ~ > >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_107) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~ >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_108) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~ > >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_109) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~ -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && neg.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$neg" to neg, "\$dup" to dup).fold(PARSE_ENSURE_TEMPLATE_111) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && literal.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$literal" to literal, "\$lit" to lit, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_113) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && brace.isNotEmpty() && dup.isNotEmpty() && block.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$brace" to brace, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_114) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && lifetime.isNotEmpty() && dup.isNotEmpty() && l.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$lifetime" to lifetime, "\$l" to l, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_115) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "arglist split ~ > >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_119) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "arglist ~ >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_120) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "arglist ~ > >" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_121) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && neg.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$neg" to neg, "\$dup" to dup).fold(PARSE_ENSURE_TEMPLATE_129) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && literal.isNotEmpty() && dup.isNotEmpty() && lit.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$literal" to literal, "\$lit" to lit, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_131) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ & &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && andand.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$andand" to andand, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_135) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && paren.isNotEmpty() && dup.isNotEmpty() && content.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$paren" to paren, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_136) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bracket.isNotEmpty() && dup.isNotEmpty() && content.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bracket" to bracket, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_137) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && brace.isNotEmpty() && dup.isNotEmpty() && content.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$brace" to brace, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_138) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ident.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ident" to ident, "\$i" to i, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_141) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ & &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_167) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_14) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_66) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && and.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$and" to and, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_134) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ &" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bitand.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bitand" to bitand, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_163) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ & =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bitandeq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bitandeq" to bitandeq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_176) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ *" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && deref.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$deref" to deref, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_6) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && not.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$not" to not, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_7) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && neg.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$neg" to neg, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_8) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && let.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$let" to let, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_9) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ ifBranch" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ifBranch.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ifBranch" to ifBranch, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_19) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ when" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && match.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$match" to match, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_20) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ whileLoop" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && whileLoop.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$whileLoop" to whileLoop, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_21) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ forLoop" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && forLoop.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$forLoop" to forLoop, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_22) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ~ <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_38) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ ?" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && question.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$question" to question, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_50) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ . < - -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && i.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_53.replace("\$bail", bail)
        clause == "atom ~ asTarget" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && asTarget.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$asTarget" to asTarget, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_58) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ extern" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && extern.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$extern" to extern, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_75) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ class" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && impl.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$impl" to impl, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_78) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ dyn" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dyn.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$dyn" to dyn, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_79) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "type ~ <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_85) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_86) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~ < <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_87) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "qpath ~ asTarget" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && asTarget.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$asTarget" to asTarget, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_102) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "arglist ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && comma.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$comma" to comma, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_118) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ |" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && pipe.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$pipe" to pipe, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_122) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && eq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$eq" to eq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_123) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ input" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && input.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$input" to input, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_124) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ ref" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ref.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ref" to ref, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_125) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ var" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && mut.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$mut" to mut, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_126) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ @" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && at.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$at" to at, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_127) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ . ." && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && range.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$range" to range, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_132) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ . . =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && range.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$range" to range, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_133) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ unused" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && wild.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$wild" to wild, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_139) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "pat ~ <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && langle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$langle" to langle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_142) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ = =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && eq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$eq" to eq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_144) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ < =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && le.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$le" to le, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_146) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && lt.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$lt" to lt, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_148) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ne.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ne" to ne, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_150) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ > =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ge.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ge" to ge, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_152) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom split ~ > >" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rangle.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rangle" to rangle, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_155) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ >" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && gt.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$gt" to gt, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_156) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ +" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && add.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$add" to add, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_157) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && sub.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$sub" to sub, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_158) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ *" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && mul.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$mul" to mul, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_159) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ /" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && div.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$div" to div, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_160) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ %" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && rem.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rem" to rem, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_161) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ ^" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bitxor.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bitxor" to bitxor, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_162) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ |" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bitor.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bitor" to bitor, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_164) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ < <" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && shl.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$shl" to shl, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_165) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ > >" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && shr.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$shr" to shr, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_166) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ | |" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && or.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$or" to or, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_168) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && assign.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$assign" to assign, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_169) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ + =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && addeq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$addeq" to addeq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_170) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ - =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && subeq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$subeq" to subeq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_171) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ * =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && muleq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$muleq" to muleq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_172) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ / =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && diveq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$diveq" to diveq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_173) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ % =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && remeq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$remeq" to remeq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_174) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ ^ =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bitxoreq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bitxoreq" to bitxoreq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_175) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ | =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && bitoreq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$bitoreq" to bitoreq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_177) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ < < =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && shleq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$shleq" to shleq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_178) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ > > =" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && shreq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$shreq" to shreq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_179) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "epath ~ < - -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_41.replace("\$bail", bail)
        clause == "epath split ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$parse" to parse, "\$dup" to dup, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_45) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "epath ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$parse" to parse, "\$dup" to dup, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_46) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ . -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_56.replace("\$bail", bail)
        clause == "type ~ unsafe extern -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_71.replace("\$bail", bail)
        clause == "type ~ extern -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_73.replace("\$bail", bail)
        clause == "tpath ~ < - -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_88.replace("\$bail", bail)
        clause == "obj split ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$parse" to parse, "\$dup" to dup, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_105) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "obj ~" && pop.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$pop" to pop, "\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$parse" to parse, "\$dup" to dup, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_106) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~ - -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_110.replace("\$bail", bail)
        clause == "generic ~ -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_112.replace("\$bail", bail)
        clause == "pat ~ - -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_128.replace("\$bail", bail)
        clause == "pat ~ -" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_130.replace("\$bail", bail)
        clause == "atom ~ = =" && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && eq.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$eq" to eq, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_143) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ < =" && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && le.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$le" to le, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_145) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ <" && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && lt.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$lt" to lt, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_147) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ =" && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ne.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ne" to ne, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_149) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ > =" && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && ge.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$ge" to ge, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_151) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom ~ >" && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && gt.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$gt" to gt, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_154) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom" && bail.isNotEmpty() && fuel.isNotEmpty() && rhs.isNotEmpty() && lhs.isNotEmpty() && op.isNotEmpty() && dup.isNotEmpty() -> arrayOf("\$rhs" to rhs, "\$lhs" to lhs, "\$op" to op).fold(PARSE_ENSURE_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "v0 ret" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_1.replace("\$bail", bail)
        clause == "v0 breakTarget" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_2.replace("\$bail", bail)
        clause == "v0 continueTarget" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_3.replace("\$bail", bail)
        clause == "v0 yield" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_4.replace("\$bail", bail)
        clause == "v0 move" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_5.replace("\$bail", bail)
        clause == "cond ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$parse" to parse, "\$dup" to dup, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_26) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "tpath ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$parse" to parse, "\$dup" to dup, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_99) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "generic ~" && stack.isNotEmpty() && bail.isNotEmpty() && fuel.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$stack" to stack, "\$bail" to bail, "\$fuel" to fuel, "\$parse" to parse, "\$dup" to dup, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_117) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "atom split ~ > >" && bail.isNotEmpty() && fuel.isNotEmpty() && buf.isNotEmpty() && parse.isNotEmpty() && dup.isNotEmpty() && rest.isNotEmpty() -> arrayOf("\$bail" to bail, "\$fuel" to fuel, "\$buf" to buf, "\$parse" to parse, "\$rest" to rest).fold(PARSE_ENSURE_TEMPLATE_153) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        state.isNotEmpty() && stack.isNotEmpty() && bail.isNotEmpty() && rest.isNotEmpty() -> PARSE_ENSURE_TEMPLATE_180.replace("\$bail", bail)
        else -> ""
    }

public fun fancyEnsure(lhs: String = "", op: String = "", rhs: String = ""): String =
    arrayOf("\$lhs" to lhs, "\$op" to op, "\$rhs" to rhs).fold(FANCY_ENSURE_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }

public fun fallbackEnsure(cond: String = "", msg: String = "", err: String = "", fmt: String = "", arg: String = ""): String =
    when {
        cond.isNotEmpty() && fmt.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$cond" to cond, "\$fmt" to fmt, "\$arg" to arg).fold(FALLBACK_ENSURE_TEMPLATE_3) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        cond.isNotEmpty() && msg.isNotEmpty() -> arrayOf("\$cond" to cond, "\$msg" to msg).fold(FALLBACK_ENSURE_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        cond.isNotEmpty() && err.isNotEmpty() -> arrayOf("\$cond" to cond, "\$err" to err).fold(FALLBACK_ENSURE_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        cond.isNotEmpty() -> FALLBACK_ENSURE_TEMPLATE.replace("\$cond", cond)
        else -> ""
    }
