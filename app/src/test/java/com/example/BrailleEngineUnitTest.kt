package com.example

import com.example.braille.BrailleInputSession
import com.example.braille.BrailleMask
import com.example.braille.BrailleTextSink
import com.example.braille.InputMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTextSink : BrailleTextSink {
    private val committed = StringBuilder()
    private var composing = ""

    val fullText: String
        get() = committed.toString() + composing

    override fun setComposingText(text: String) {
        composing = text
    }

    override fun commitText(text: String) {
        if (composing.isNotEmpty()) {
            committed.append(composing)
            composing = ""
        }
        committed.append(text)
    }

    override fun finishComposingText() {
        if (composing.isNotEmpty()) {
            committed.append(composing)
            composing = ""
        }
    }

    override fun deleteSurrounding(beforeLength: Int) {
        if (composing.isNotEmpty()) {
            composing = ""
        } else if (committed.isNotEmpty()) {
            val count = beforeLength.coerceAtMost(committed.length)
            committed.delete(committed.length - count, committed.length)
        }
    }

    override fun performEnter() {
        finishComposingText()
        committed.append('\n')
    }
}

class BrailleEngineUnitTest {

    @Test
    fun toggleDot_persistsUntilExplicitCommit_andTogglingAgainDeselects() {
        val session = BrailleInputSession()
        val sink = FakeTextSink()

        // Tap dot 4 (ㄱ initial) and dot 2 (mistap)
        session.toggleDot(4)
        session.toggleDot(2)
        assertEquals(BrailleMask.of(2, 4), session.activeMask)
        // Nothing committed until explicit commit button press
        assertEquals("", sink.fullText)

        // Tap dot 2 again to deselect the mistapped dot
        session.toggleDot(2)
        assertEquals(BrailleMask.of(4), session.activeMask)
        assertEquals("ㄱ", session.previewActiveMask().outputLabel)

        // Explicit commit
        assertTrue(session.commitActiveDots(sink))
        assertEquals("ㄱ", sink.fullText)
        assertEquals(0, session.activeMask)
    }

    @Test
    fun koreanComposition_hangulSyllablesAndAbbreviationsAndBackspace() {
        val session = BrailleInputSession()
        val sink = FakeTextSink()

        // "한" = ㅎ(2,4,5) + ㅏ(1,2,6) + ㄴ(2,5)
        listOf(2, 4, 5).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        listOf(1, 2, 6).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        listOf(2, 5).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        assertEquals("한", sink.fullText)

        // "글" = ㄱ(4) + ㅡ(2,4,6) + ㄹ(2)
        session.toggleDot(4)
        assertTrue(session.commitActiveDots(sink))
        listOf(2, 4, 6).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        session.toggleDot(2)
        assertTrue(session.commitActiveDots(sink))
        assertEquals("한글", sink.fullText)

        // Backspace removes ㄹ 받침 -> "한그"
        session.backspace(sink)
        assertEquals("한그", sink.fullText)

        // Abbreviation: 가(1,2,4,6) -> "한그가"
        listOf(1, 2, 4, 6).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        assertEquals("한그가", sink.fullText)
    }

    @Test
    fun koreanFortisAndCompoundVowelAndOmittedInitial() {
        val session = BrailleInputSession()
        val sink = FakeTextSink()

        // "꿈" = 된소리표(6) + ㄱ(4) + ㅜ(1,3,4) + ㅁ(2,6)
        session.toggleDot(6)
        assertTrue(session.commitActiveDots(sink))
        session.toggleDot(4)
        assertTrue(session.commitActiveDots(sink))
        listOf(1, 3, 4).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        listOf(2, 6).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        assertEquals("꿈", sink.fullText)

        // Omitted initial 'ㅇ' before vowel: "아" = ㅏ(1,2,6)
        listOf(1, 2, 6).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        assertEquals("꿈아", sink.fullText)
    }

    @Test
    fun englishMode_lettersCapitalAndNumbers() {
        val session = BrailleInputSession()
        val sink = FakeTextSink()
        session.setMode(InputMode.ENGLISH, sink)

        // Capital indicator (dot 6) + 'h'(1,2,5) + 'i'(2,4) -> "Hi"
        session.toggleDot(6)
        assertTrue(session.commitActiveDots(sink))
        listOf(1, 2, 5).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        listOf(2, 4).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        assertEquals("Hi", sink.fullText)

        // Unrecognized empty commit returns false
        assertFalse(session.commitActiveDots(sink))
    }

    @Test
    fun symbolMode_numbersAndPunctuation() {
        val session = BrailleInputSession()
        val sink = FakeTextSink()
        session.setMode(InputMode.SYMBOLS, sink)

        // "#1!" -> #(3,4,5,6), 1(1), !(2,3,5)
        listOf(3, 4, 5, 6).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        session.toggleDot(1)
        assertTrue(session.commitActiveDots(sink))
        listOf(2, 3, 5).forEach { session.toggleDot(it) }
        assertTrue(session.commitActiveDots(sink))
        assertEquals("#1!", sink.fullText)
    }
}
