package com.example.braille

enum class InputMode(val labelKo: String, val shortBadge: String) {
    KOREAN("한글", "한"),
    ENGLISH("영문", "영"),
    SYMBOLS("기호", "기"),
}

object BrailleMask {
    fun of(vararg dots: Int): Int {
        var mask = 0
        for (dot in dots) {
            if (dot in 1..6) {
                mask = mask or (1 shl (dot - 1))
            }
        }
        return mask
    }

    fun hasDot(mask: Int, dot: Int): Boolean {
        if (dot !in 1..6) return false
        return (mask and (1 shl (dot - 1))) != 0
    }

    fun toggleDot(mask: Int, dot: Int): Int {
        if (dot !in 1..6) return mask
        return mask xor (1 shl (dot - 1))
    }

    fun toUnicode(mask: Int): String {
        val clamped = mask and 0x3F
        return ('\u2800'.code + clamped).toChar().toString()
    }

    fun toDotList(mask: Int): List<Int> =
        (1..6).filter { hasDot(mask, it) }

    fun toDotLabel(mask: Int): String {
        val list = toDotList(mask)
        return if (list.isEmpty()) "없음" else list.joinToString("·")
    }
}

data class BrailleReferenceItem(
    val label: String,
    val mask: Int,
    val category: String,
    val note: String = "",
) {
    val unicode: String get() = BrailleMask.toUnicode(mask)
    val dotNumbers: String get() = BrailleMask.toDotLabel(mask)
}

data class BraillePreview(
    val mask: Int,
    val brailleUnicode: String,
    val dotNumbers: String,
    val outputLabel: String,
    val composedPreview: String?,
    val isValid: Boolean,
)
