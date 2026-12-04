package com.example.braille

interface BrailleTextSink {
    fun setComposingText(text: String)
    fun commitText(text: String)
    fun finishComposingText()
    fun deleteSurrounding(beforeLength: Int)
    fun performEnter()
}

object BrailleTables {
    // --- Korean Braille (한국 점자 규정) ---
    val koreanInitials: Map<Int, Char> = mapOf(
        BrailleMask.of(4) to 'ㄱ',
        BrailleMask.of(1, 4) to 'ㄴ',
        BrailleMask.of(2, 4) to 'ㄷ',
        BrailleMask.of(5) to 'ㄹ',
        BrailleMask.of(1, 5) to 'ㅁ',
        BrailleMask.of(4, 5) to 'ㅂ',
        BrailleMask.of(6) to 'ㅅ',
        BrailleMask.of(4, 6) to 'ㅈ',
        BrailleMask.of(5, 6) to 'ㅊ',
        BrailleMask.of(1, 2, 4) to 'ㅋ',
        BrailleMask.of(1, 2, 5) to 'ㅌ',
        BrailleMask.of(1, 4, 5) to 'ㅍ',
        BrailleMask.of(2, 4, 5) to 'ㅎ',
    )

    val koreanFortisMap: Map<Char, Char> = mapOf(
        'ㄱ' to 'ㄲ',
        'ㄷ' to 'ㄸ',
        'ㅂ' to 'ㅃ',
        'ㅅ' to 'ㅆ',
        'ㅈ' to 'ㅉ',
    )

    val koreanVowels: Map<Int, Char> = mapOf(
        BrailleMask.of(1, 2, 6) to 'ㅏ',
        BrailleMask.of(3, 4, 5) to 'ㅑ',
        BrailleMask.of(2, 3, 4) to 'ㅓ',
        BrailleMask.of(1, 5, 6) to 'ㅕ',
        BrailleMask.of(1, 3, 6) to 'ㅗ',
        BrailleMask.of(3, 4, 6) to 'ㅛ',
        BrailleMask.of(1, 3, 4) to 'ㅜ',
        BrailleMask.of(1, 4, 6) to 'ㅠ',
        BrailleMask.of(2, 4, 6) to 'ㅡ',
        BrailleMask.of(1, 3, 5) to 'ㅣ',
        BrailleMask.of(1, 2, 3, 5) to 'ㅐ',
        BrailleMask.of(1, 3, 4, 5) to 'ㅔ',
        BrailleMask.of(1, 3, 4, 5, 6) to 'ㅚ',
        BrailleMask.of(1, 2, 3, 6) to 'ㅘ',
        BrailleMask.of(1, 2, 3, 4) to 'ㅝ',
        BrailleMask.of(2, 4, 5, 6) to 'ㅢ',
        BrailleMask.of(3, 4) to 'ㅖ',
    )

    val koreanFinals: Map<Int, Char> = mapOf(
        BrailleMask.of(1) to 'ㄱ',
        BrailleMask.of(2, 5) to 'ㄴ',
        BrailleMask.of(3, 5) to 'ㄷ',
        BrailleMask.of(2) to 'ㄹ',
        BrailleMask.of(2, 6) to 'ㅁ',
        BrailleMask.of(1, 2) to 'ㅂ',
        BrailleMask.of(3) to 'ㅅ',
        BrailleMask.of(2, 3, 5, 6) to 'ㅇ',
        BrailleMask.of(1, 3) to 'ㅈ',
        BrailleMask.of(2, 3) to 'ㅊ',
        BrailleMask.of(2, 3, 5) to 'ㅋ',
        BrailleMask.of(2, 3, 6) to 'ㅌ',
        BrailleMask.of(2, 5, 6) to 'ㅍ',
        BrailleMask.of(3, 5, 6) to 'ㅎ',
        BrailleMask.of(3, 4) to 'ㅆ',
    )

    val koreanSyllableAbbrev: Map<Int, Pair<Char, Char>> = mapOf(
        BrailleMask.of(1, 2, 4, 6) to ('ㄱ' to 'ㅏ'), // 가
        BrailleMask.of(1, 2, 3) to ('ㅅ' to 'ㅏ'),    // 사
    )

    val koreanVowelFinalAbbrev: Map<Int, Pair<Char, Char>> = mapOf(
        BrailleMask.of(1, 4, 5, 6) to ('ㅓ' to 'ㄱ'),       // 억
        BrailleMask.of(2, 3, 4, 5, 6) to ('ㅓ' to 'ㄴ'),    // 언
        BrailleMask.of(2, 3, 4, 5) to ('ㅓ' to 'ㄹ'),       // 얼
        BrailleMask.of(1, 6) to ('ㅕ' to 'ㄴ'),             // 연
        BrailleMask.of(1, 2, 5, 6) to ('ㅕ' to 'ㄹ'),       // 열
        BrailleMask.of(1, 2, 4, 5, 6) to ('ㅕ' to 'ㅇ'),    // 영
        BrailleMask.of(1, 3, 4, 6) to ('ㅗ' to 'ㄱ'),       // 옥
        BrailleMask.of(1, 2, 3, 5, 6) to ('ㅗ' to 'ㄴ'),    // 온
        BrailleMask.of(1, 2, 3, 4, 5, 6) to ('ㅗ' to 'ㅇ'), // 옹
        BrailleMask.of(1, 2, 4, 5) to ('ㅜ' to 'ㄴ'),       // 운
        BrailleMask.of(1, 2, 3, 4, 6) to ('ㅜ' to 'ㄹ'),    // 울
        BrailleMask.of(1, 3, 5, 6) to ('ㅡ' to 'ㄴ'),       // 은
        BrailleMask.of(2, 3, 4, 6) to ('ㅡ' to 'ㄹ'),       // 을
        BrailleMask.of(1, 2, 3, 4, 5) to ('ㅣ' to 'ㄴ'),    // 인
    )

    val compoundFinals: Map<Pair<Char, Char>, Char> = mapOf(
        ('ㄱ' to 'ㄱ') to 'ㄲ',
        ('ㄱ' to 'ㅅ') to 'ㄳ',
        ('ㄴ' to 'ㅈ') to 'ㄵ',
        ('ㄴ' to 'ㅎ') to 'ㄶ',
        ('ㄹ' to 'ㄱ') to 'ㄺ',
        ('ㄹ' to 'ㅁ') to 'ㄻ',
        ('ㄹ' to 'ㅂ') to 'ㄼ',
        ('ㄹ' to 'ㅅ') to 'ㄽ',
        ('ㄹ' to 'ㅌ') to 'ㄾ',
        ('ㄹ' to 'ㅍ') to 'ㄿ',
        ('ㄹ' to 'ㅎ') to 'ㅀ',
        ('ㅂ' to 'ㅅ') to 'ㅄ',
    )

    val splitCompoundFinals: Map<Char, Char> = mapOf(
        'ㄲ' to 'ㄱ',
        'ㄳ' to 'ㄱ',
        'ㄵ' to 'ㄴ',
        'ㄶ' to 'ㄴ',
        'ㄺ' to 'ㄹ',
        'ㄻ' to 'ㄹ',
        'ㄼ' to 'ㄹ',
        'ㄽ' to 'ㄹ',
        'ㄾ' to 'ㄹ',
        'ㄿ' to 'ㄹ',
        'ㅀ' to 'ㄹ',
        'ㅄ' to 'ㅂ',
    )

    val NUMBER_PREFIX_MASK = BrailleMask.of(3, 4, 5, 6)
    val GEOT_PREFIX_MASK = BrailleMask.of(4, 5, 6)
    val HYPHEN_MASK = BrailleMask.of(3, 6)
    val ENGLISH_CAP_MASK = BrailleMask.of(6)
    val KOREAN_AE_MASK = BrailleMask.of(1, 2, 3, 5)

    // --- English Braille (UEB Grade 1) ---
    val englishLetters: Map<Int, Char> = mapOf(
        BrailleMask.of(1) to 'a',
        BrailleMask.of(1, 2) to 'b',
        BrailleMask.of(1, 4) to 'c',
        BrailleMask.of(1, 4, 5) to 'd',
        BrailleMask.of(1, 5) to 'e',
        BrailleMask.of(1, 2, 4) to 'f',
        BrailleMask.of(1, 2, 4, 5) to 'g',
        BrailleMask.of(1, 2, 5) to 'h',
        BrailleMask.of(2, 4) to 'i',
        BrailleMask.of(2, 4, 5) to 'j',
        BrailleMask.of(1, 3) to 'k',
        BrailleMask.of(1, 2, 3) to 'l',
        BrailleMask.of(1, 3, 4) to 'm',
        BrailleMask.of(1, 3, 4, 5) to 'n',
        BrailleMask.of(1, 3, 5) to 'o',
        BrailleMask.of(1, 2, 3, 4) to 'p',
        BrailleMask.of(1, 2, 3, 4, 5) to 'q',
        BrailleMask.of(1, 2, 3, 5) to 'r',
        BrailleMask.of(2, 3, 4) to 's',
        BrailleMask.of(2, 3, 4, 5) to 't',
        BrailleMask.of(1, 3, 6) to 'u',
        BrailleMask.of(1, 2, 3, 6) to 'v',
        BrailleMask.of(2, 4, 5, 6) to 'w',
        BrailleMask.of(1, 3, 4, 6) to 'x',
        BrailleMask.of(1, 3, 4, 5, 6) to 'y',
        BrailleMask.of(1, 3, 5, 6) to 'z',
    )

    val englishPunctuation: Map<Int, String> = mapOf(
        BrailleMask.of(2) to ",",
        BrailleMask.of(2, 3) to ";",
        BrailleMask.of(2, 5) to ":",
        BrailleMask.of(2, 5, 6) to ".",
        BrailleMask.of(2, 3, 6) to "?",
        BrailleMask.of(2, 3, 5) to "!",
        BrailleMask.of(3) to "'",
        BrailleMask.of(3, 6) to "-",
        BrailleMask.of(3, 4) to "/",
        BrailleMask.of(2, 3, 5, 6) to "\"",
    )

    // --- Numbers (a..j masks) ---
    val digits: Map<Int, Char> = mapOf(
        BrailleMask.of(1) to '1',
        BrailleMask.of(1, 2) to '2',
        BrailleMask.of(1, 4) to '3',
        BrailleMask.of(1, 4, 5) to '4',
        BrailleMask.of(1, 5) to '5',
        BrailleMask.of(1, 2, 4) to '6',
        BrailleMask.of(1, 2, 4, 5) to '7',
        BrailleMask.of(1, 2, 5) to '8',
        BrailleMask.of(2, 4) to '9',
        BrailleMask.of(2, 4, 5) to '0',
    )

    // --- Symbols Mode (Collision-free numbers & punctuation/symbols) ---
    val symbolMap: Map<Int, String> = mapOf(
        BrailleMask.of(1) to "1",
        BrailleMask.of(1, 2) to "2",
        BrailleMask.of(1, 4) to "3",
        BrailleMask.of(1, 4, 5) to "4",
        BrailleMask.of(1, 5) to "5",
        BrailleMask.of(1, 2, 4) to "6",
        BrailleMask.of(1, 2, 4, 5) to "7",
        BrailleMask.of(1, 2, 5) to "8",
        BrailleMask.of(2, 4) to "9",
        BrailleMask.of(2, 4, 5) to "0",
        BrailleMask.of(2, 5, 6) to ".",
        BrailleMask.of(2) to ",",
        BrailleMask.of(2, 3, 6) to "?",
        BrailleMask.of(2, 3, 5) to "!",
        BrailleMask.of(2, 5) to ":",
        BrailleMask.of(2, 3) to ";",
        BrailleMask.of(3) to "'",
        BrailleMask.of(2, 3, 5, 6) to "\"",
        BrailleMask.of(3, 6) to "-",
        BrailleMask.of(3, 5) to "~",
        BrailleMask.of(4, 5, 6) to "_",
        BrailleMask.of(1, 2, 6) to "(",
        BrailleMask.of(3, 4, 5) to ")",
        BrailleMask.of(1, 2, 3, 5, 6) to "[",
        BrailleMask.of(2, 3, 4, 5, 6) to "]",
        BrailleMask.of(3, 4) to "/",
        BrailleMask.of(1, 2, 5, 6) to "\\",
        BrailleMask.of(4) to "@",
        BrailleMask.of(3, 4, 5, 6) to "#",
        BrailleMask.of(1, 2, 4, 6) to "$",
        BrailleMask.of(1, 4, 6) to "%",
        BrailleMask.of(1, 2, 3, 4, 6) to "&",
        BrailleMask.of(1, 6) to "*",
        BrailleMask.of(3, 4, 6) to "+",
        BrailleMask.of(1, 2, 3, 4, 5, 6) to "=",
    )

    // --- Hangul Unicode Composition ---
    private const val CHOSUNG_LIST = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
    private const val JUNGSUNG_LIST = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ"
    private val JONGSUNG_LIST = listOf(
        '\u0000', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ',
        'ㄺ', 'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ',
    )

    fun composeHangul(initial: Char?, vowel: Char?, finalChar: Char?): String {
        if (initial == null && vowel == null && finalChar == null) return ""
        if (initial != null && vowel == null && finalChar == null) return initial.toString()
        val effectiveInitial = initial ?: 'ㅇ'
        if (vowel == null) return effectiveInitial.toString()
        val choIndex = CHOSUNG_LIST.indexOf(effectiveInitial)
        val jungIndex = JUNGSUNG_LIST.indexOf(vowel)
        val jongIndex = if (finalChar == null) 0 else JONGSUNG_LIST.indexOf(finalChar)
        if (choIndex < 0 || jungIndex < 0 || jongIndex < 0) {
            return buildString {
                if (initial != null) append(initial)
                append(vowel)
                if (finalChar != null) append(finalChar)
            }
        }
        val code = 0xAC00 + (choIndex * 21 * 28) + (jungIndex * 28) + jongIndex
        return code.toChar().toString()
    }

    // --- Reference Data for Guide Screen ---
    val koreanReferenceItems: List<BrailleReferenceItem> = listOf(
        BrailleReferenceItem("ㄱ (초성)", BrailleMask.of(4), "초성 자음"),
        BrailleReferenceItem("ㄴ (초성)", BrailleMask.of(1, 4), "초성 자음"),
        BrailleReferenceItem("ㄷ (초성)", BrailleMask.of(2, 4), "초성 자음"),
        BrailleReferenceItem("ㄹ (초성)", BrailleMask.of(5), "초성 자음"),
        BrailleReferenceItem("ㅁ (초성)", BrailleMask.of(1, 5), "초성 자음"),
        BrailleReferenceItem("ㅂ (초성)", BrailleMask.of(4, 5), "초성 자음"),
        BrailleReferenceItem("ㅅ / 된소리표", BrailleMask.of(6), "초성 자음", "다음 초성에 ㄱㄷㅂㅅㅈ 오면 된소리"),
        BrailleReferenceItem("ㅈ (초성)", BrailleMask.of(4, 6), "초성 자음"),
        BrailleReferenceItem("ㅊ (초성)", BrailleMask.of(5, 6), "초성 자음"),
        BrailleReferenceItem("ㅋ (초성)", BrailleMask.of(1, 2, 4), "초성 자음"),
        BrailleReferenceItem("ㅌ (초성)", BrailleMask.of(1, 2, 5), "초성 자음"),
        BrailleReferenceItem("ㅍ (초성)", BrailleMask.of(1, 4, 5), "초성 자음"),
        BrailleReferenceItem("ㅎ (초성)", BrailleMask.of(2, 4, 5), "초성 자음"),

        BrailleReferenceItem("ㅏ", BrailleMask.of(1, 2, 6), "모음"),
        BrailleReferenceItem("ㅑ", BrailleMask.of(3, 4, 5), "모음"),
        BrailleReferenceItem("ㅓ", BrailleMask.of(2, 3, 4), "모음"),
        BrailleReferenceItem("ㅕ", BrailleMask.of(1, 5, 6), "모음"),
        BrailleReferenceItem("ㅗ", BrailleMask.of(1, 3, 6), "모음"),
        BrailleReferenceItem("ㅛ", BrailleMask.of(3, 4, 6), "모음"),
        BrailleReferenceItem("ㅜ", BrailleMask.of(1, 3, 4), "모음"),
        BrailleReferenceItem("ㅠ", BrailleMask.of(1, 4, 6), "모음"),
        BrailleReferenceItem("ㅡ", BrailleMask.of(2, 4, 6), "모음"),
        BrailleReferenceItem("ㅣ", BrailleMask.of(1, 3, 5), "모음"),
        BrailleReferenceItem("ㅐ", BrailleMask.of(1, 2, 3, 5), "모음"),
        BrailleReferenceItem("ㅔ", BrailleMask.of(1, 3, 4, 5), "모음"),
        BrailleReferenceItem("ㅚ", BrailleMask.of(1, 3, 4, 5, 6), "모음"),
        BrailleReferenceItem("ㅘ", BrailleMask.of(1, 2, 3, 6), "모음"),
        BrailleReferenceItem("ㅝ", BrailleMask.of(1, 2, 3, 4), "모음"),
        BrailleReferenceItem("ㅢ", BrailleMask.of(2, 4, 5, 6), "모음"),
        BrailleReferenceItem("ㅖ", BrailleMask.of(3, 4), "모음", "모음 뒤에서는 ㅆ 받침"),

        BrailleReferenceItem("ㄱ (받침)", BrailleMask.of(1), "종성 받침"),
        BrailleReferenceItem("ㄴ (받침)", BrailleMask.of(2, 5), "종성 받침"),
        BrailleReferenceItem("ㄷ (받침)", BrailleMask.of(3, 5), "종성 받침"),
        BrailleReferenceItem("ㄹ (받침)", BrailleMask.of(2), "종성 받침"),
        BrailleReferenceItem("ㅁ (받침)", BrailleMask.of(2, 6), "종성 받침"),
        BrailleReferenceItem("ㅂ (받침)", BrailleMask.of(1, 2), "종성 받침"),
        BrailleReferenceItem("ㅅ (받침)", BrailleMask.of(3), "종성 받침"),
        BrailleReferenceItem("ㅇ (받침)", BrailleMask.of(2, 3, 5, 6), "종성 받침"),
        BrailleReferenceItem("ㅈ (받침)", BrailleMask.of(1, 3), "종성 받침"),
        BrailleReferenceItem("ㅊ (받침)", BrailleMask.of(2, 3), "종성 받침"),
        BrailleReferenceItem("ㅋ (받침)", BrailleMask.of(2, 3, 5), "종성 받침"),
        BrailleReferenceItem("ㅌ (받침)", BrailleMask.of(2, 3, 6), "종성 받침"),
        BrailleReferenceItem("ㅍ (받침)", BrailleMask.of(2, 5, 6), "종성 받침"),
        BrailleReferenceItem("ㅎ (받침)", BrailleMask.of(3, 5, 6), "종성 받침"),
        BrailleReferenceItem("ㅆ (받침)", BrailleMask.of(3, 4), "종성 받침"),

        BrailleReferenceItem("가", BrailleMask.of(1, 2, 4, 6), "약자"),
        BrailleReferenceItem("사", BrailleMask.of(1, 2, 3), "약자"),
        BrailleReferenceItem("억", BrailleMask.of(1, 4, 5, 6), "약자"),
        BrailleReferenceItem("언", BrailleMask.of(2, 3, 4, 5, 6), "약자"),
        BrailleReferenceItem("얼", BrailleMask.of(2, 3, 4, 5), "약자"),
        BrailleReferenceItem("연", BrailleMask.of(1, 6), "약자"),
        BrailleReferenceItem("열", BrailleMask.of(1, 2, 5, 6), "약자"),
        BrailleReferenceItem("영", BrailleMask.of(1, 2, 4, 5, 6), "약자"),
        BrailleReferenceItem("옥", BrailleMask.of(1, 3, 4, 6), "약자"),
        BrailleReferenceItem("온", BrailleMask.of(1, 2, 3, 5, 6), "약자"),
        BrailleReferenceItem("옹", BrailleMask.of(1, 2, 3, 4, 5, 6), "약자"),
        BrailleReferenceItem("운", BrailleMask.of(1, 2, 4, 5), "약자"),
        BrailleReferenceItem("울", BrailleMask.of(1, 2, 3, 4, 6), "약자"),
        BrailleReferenceItem("은", BrailleMask.of(1, 3, 5, 6), "약자"),
        BrailleReferenceItem("을", BrailleMask.of(2, 3, 4, 6), "약자"),
        BrailleReferenceItem("인", BrailleMask.of(1, 2, 3, 4, 5), "약자"),
    )

    val englishReferenceItems: List<BrailleReferenceItem> =
        englishLetters.entries.map { (mask, ch) ->
            BrailleReferenceItem(
                label = "${ch.uppercaseChar()} / $ch",
                mask = mask,
                category = "알파벳",
            )
        } + listOf(
            BrailleReferenceItem("대문자표", ENGLISH_CAP_MASK, "특수 표지", "1회: 다음 글자 대문자 / 2회: Caps Lock"),
            BrailleReferenceItem("수표 (#)", NUMBER_PREFIX_MASK, "특수 표지", "숫자 입력 시작"),
        )

    val symbolReferenceItems: List<BrailleReferenceItem> =
        symbolMap.entries.map { (mask, sym) ->
            val cat = if (sym.length == 1 && sym[0].isDigit()) "숫자" else "기호"
            BrailleReferenceItem(label = sym, mask = mask, category = cat)
        }
}

class BrailleInputSession {
    var mode: InputMode = InputMode.KOREAN
        private set
    var activeMask: Int = 0
        private set
    var isNumberSubMode: Boolean = false
        private set
    var isShiftActive: Boolean = false
        private set
    var isCapsLock: Boolean = false
        private set

    // Hangul composing state
    private var composingInitial: Char? = null
    private var composingVowel: Char? = null
    private var composingFinal: Char? = null
    private var autoInsertedOInitial: Boolean = false
    private var pendingFortisPrefix: Boolean = false
    private var pendingGeotPrefix: Boolean = false
    private var lastVowelBeforeCompound: Char? = null

    fun toggleDot(dot: Int): Int {
        activeMask = BrailleMask.toggleDot(activeMask, dot)
        return activeMask
    }

    fun clearActiveDots() {
        activeMask = 0
    }

    fun setMode(newMode: InputMode, sink: BrailleTextSink?) {
        if (mode != newMode) {
            flushComposing(sink)
            isNumberSubMode = false
            pendingGeotPrefix = false
            pendingFortisPrefix = false
            mode = newMode
        }
    }

    fun cycleMode(sink: BrailleTextSink?): InputMode {
        val next = when (mode) {
            InputMode.KOREAN -> InputMode.ENGLISH
            InputMode.ENGLISH -> InputMode.SYMBOLS
            InputMode.SYMBOLS -> InputMode.KOREAN
        }
        setMode(next, sink)
        return next
    }

    fun toggleShift() {
        if (isCapsLock) {
            isCapsLock = false
            isShiftActive = false
        } else if (isShiftActive) {
            isCapsLock = true
        } else {
            isShiftActive = true
        }
    }

    fun resetComposingStateOnly() {
        activeMask = 0
        isNumberSubMode = false
        composingInitial = null
        composingVowel = null
        composingFinal = null
        autoInsertedOInitial = false
        pendingFortisPrefix = false
        pendingGeotPrefix = false
        lastVowelBeforeCompound = null
    }

    fun flushComposing(sink: BrailleTextSink?) {
        if (hasHangulComposing()) {
            sink?.finishComposingText()
            clearHangulVars()
        }
        pendingGeotPrefix = false
    }

    private fun hasHangulComposing(): Boolean =
        composingInitial != null || composingVowel != null || composingFinal != null

    private fun clearHangulVars() {
        composingInitial = null
        composingVowel = null
        composingFinal = null
        autoInsertedOInitial = false
        pendingFortisPrefix = false
        lastVowelBeforeCompound = null
    }

    private fun currentHangulString(): String =
        BrailleTables.composeHangul(composingInitial, composingVowel, composingFinal)

    fun getCurrentComposingDisplay(): String {
        return when {
            pendingGeotPrefix -> "⠸(것)"
            hasHangulComposing() -> currentHangulString()
            else -> ""
        }
    }

    fun previewActiveMask(): BraillePreview {
        val unicode = BrailleMask.toUnicode(activeMask)
        val dotLabel = BrailleMask.toDotLabel(activeMask)
        if (activeMask == 0) {
            return BraillePreview(
                mask = 0,
                brailleUnicode = unicode,
                dotNumbers = "점 선택 대기",
                outputLabel = "",
                composedPreview = getCurrentComposingDisplay().ifEmpty { null },
                isValid = false,
            )
        }

        if (isNumberSubMode && mode != InputMode.SYMBOLS) {
            val digit = BrailleTables.digits[activeMask]
            if (digit != null) {
                return BraillePreview(
                    mask = activeMask,
                    brailleUnicode = unicode,
                    dotNumbers = dotLabel,
                    outputLabel = digit.toString(),
                    composedPreview = digit.toString(),
                    isValid = true,
                )
            }
        }

        return when (mode) {
            InputMode.KOREAN -> previewKorean(activeMask, unicode, dotLabel)
            InputMode.ENGLISH -> previewEnglish(activeMask, unicode, dotLabel)
            InputMode.SYMBOLS -> previewSymbol(activeMask, unicode, dotLabel)
        }
    }

    private fun previewKorean(mask: Int, unicode: String, dotLabel: String): BraillePreview {
        if (mask == BrailleTables.NUMBER_PREFIX_MASK) {
            return BraillePreview(mask, unicode, dotLabel, "수표(123..)", "숫자 모드", true)
        }
        if (pendingGeotPrefix && mask == BrailleMask.of(2, 3, 4)) {
            return BraillePreview(mask, unicode, dotLabel, "것", "것", true)
        }
        if (mask == BrailleTables.GEOT_PREFIX_MASK) {
            return BraillePreview(mask, unicode, dotLabel, "것(선행표)", "⠸ + ㅓ = 것", true)
        }
        if (mask == BrailleTables.HYPHEN_MASK) {
            return BraillePreview(mask, unicode, dotLabel, "-", "-", true)
        }

        // Check fortis candidate (dot 6 followed by ㄱ,ㄷ,ㅂ,ㅅ,ㅈ)
        if (pendingFortisPrefix && composingVowel == null && composingFinal == null) {
            val init = BrailleTables.koreanInitials[mask]
            val fortis = if (init != null) BrailleTables.koreanFortisMap[init] else null
            if (fortis != null) {
                return BraillePreview(mask, unicode, dotLabel, fortis.toString(), fortis.toString(), true)
            }
        }

        // Check compound vowel (ㅑ,ㅘ,ㅝ,ㅜ + ㅐ)
        if (mask == BrailleTables.KOREAN_AE_MASK && composingFinal == null) {
            val combined = when (composingVowel) {
                'ㅑ' -> 'ㅒ'
                'ㅘ' -> 'ㅙ'
                'ㅝ' -> 'ㅞ'
                'ㅜ' -> 'ㅟ'
                else -> null
            }
            if (combined != null) {
                val preview = BrailleTables.composeHangul(composingInitial, combined, null)
                return BraillePreview(mask, unicode, dotLabel, combined.toString(), preview, true)
            }
        }

        // Check final consonant when vowel is already present (including ㅆ = dots 3,4!)
        if (composingVowel != null) {
            val finalCons = BrailleTables.koreanFinals[mask]
            if (finalCons != null) {
                if (composingFinal == null) {
                    val preview = BrailleTables.composeHangul(composingInitial, composingVowel, finalCons)
                    return BraillePreview(mask, unicode, dotLabel, "$finalCons(받침)", preview, true)
                } else {
                    val compound = BrailleTables.compoundFinals[composingFinal!! to finalCons]
                    if (compound != null) {
                        val preview = BrailleTables.composeHangul(composingInitial, composingVowel, compound)
                        return BraillePreview(mask, unicode, dotLabel, "$compound(겹받침)", preview, true)
                    }
                }
            }
        }

        // Check vowel
        val vowel = BrailleTables.koreanVowels[mask]
        if (vowel != null) {
            val preview = if (composingInitial != null && composingVowel == null) {
                BrailleTables.composeHangul(composingInitial, vowel, null)
            } else {
                BrailleTables.composeHangul('ㅇ', vowel, null)
            }
            return BraillePreview(mask, unicode, dotLabel, vowel.toString(), preview, true)
        }

        // Check initial consonant
        val initial = BrailleTables.koreanInitials[mask]
        if (initial != null) {
            return BraillePreview(mask, unicode, dotLabel, initial.toString(), initial.toString(), true)
        }

        // Check syllable abbreviations (가, 사)
        val syllAbbrev = BrailleTables.koreanSyllableAbbrev[mask]
        if (syllAbbrev != null) {
            val s = BrailleTables.composeHangul(syllAbbrev.first, syllAbbrev.second, null)
            return BraillePreview(mask, unicode, dotLabel, "$s(약자)", s, true)
        }

        // Check vowel+final abbreviations (억, 언, ...)
        val vfAbbrev = BrailleTables.koreanVowelFinalAbbrev[mask]
        if (vfAbbrev != null) {
            val init = if (composingInitial != null && composingVowel == null) composingInitial else 'ㅇ'
            val s = BrailleTables.composeHangul(init, vfAbbrev.first, vfAbbrev.second)
            val label = BrailleTables.composeHangul('ㅇ', vfAbbrev.first, vfAbbrev.second)
            return BraillePreview(mask, unicode, dotLabel, "$label(약자)", s, true)
        }

        // Standalone 받침 ㅇ (dots 2,3,5,6) when no vowel
        if (mask == BrailleMask.of(2, 3, 5, 6)) {
            return BraillePreview(mask, unicode, dotLabel, "ㅇ", "ㅇ", true)
        }

        // Check final consonant even without vowel (standalone jamo)
        val standaloneFinal = BrailleTables.koreanFinals[mask]
        if (standaloneFinal != null) {
            return BraillePreview(mask, unicode, dotLabel, standaloneFinal.toString(), standaloneFinal.toString(), true)
        }

        return BraillePreview(mask, unicode, dotLabel, "미등록", null, false)
    }

    private fun previewEnglish(mask: Int, unicode: String, dotLabel: String): BraillePreview {
        if (mask == BrailleTables.NUMBER_PREFIX_MASK) {
            return BraillePreview(mask, unicode, dotLabel, "수표(#)", "숫자 모드", true)
        }
        if (mask == BrailleTables.ENGLISH_CAP_MASK) {
            return BraillePreview(mask, unicode, dotLabel, "대문자표(⇧)", "다음 글자 대문자", true)
        }
        val letter = BrailleTables.englishLetters[mask]
        if (letter != null) {
            val out = if (isShiftActive || isCapsLock) letter.uppercaseChar() else letter
            return BraillePreview(mask, unicode, dotLabel, out.toString(), out.toString(), true)
        }
        val punct = BrailleTables.englishPunctuation[mask]
        if (punct != null) {
            return BraillePreview(mask, unicode, dotLabel, punct, punct, true)
        }
        return BraillePreview(mask, unicode, dotLabel, "미등록", null, false)
    }

    private fun previewSymbol(mask: Int, unicode: String, dotLabel: String): BraillePreview {
        val sym = BrailleTables.symbolMap[mask]
        return if (sym != null) {
            BraillePreview(mask, unicode, dotLabel, sym, sym, true)
        } else {
            BraillePreview(mask, unicode, dotLabel, "미등록", null, false)
        }
    }

    /**
     * Explicitly commits the currently toggled dots when the user presses "입력".
     * Returns true if the pattern was recognized and handled, false if empty or unrecognized.
     */
    fun commitActiveDots(sink: BrailleTextSink): Boolean {
        val mask = activeMask
        if (mask == 0) return false

        val handled = when {
            isNumberSubMode && mode != InputMode.SYMBOLS -> {
                val digit = BrailleTables.digits[mask]
                if (digit != null) {
                    flushComposing(sink)
                    sink.commitText(digit.toString())
                    true
                } else {
                    isNumberSubMode = false
                    commitInCurrentMode(mask, sink)
                }
            }
            else -> commitInCurrentMode(mask, sink)
        }

        if (handled) {
            activeMask = 0
        }
        return handled
    }

    private fun commitInCurrentMode(mask: Int, sink: BrailleTextSink): Boolean {
        return when (mode) {
            InputMode.KOREAN -> commitKorean(mask, sink)
            InputMode.ENGLISH -> commitEnglish(mask, sink)
            InputMode.SYMBOLS -> commitSymbol(mask, sink)
        }
    }

    private fun commitKorean(mask: Int, sink: BrailleTextSink): Boolean {
        if (mask == BrailleTables.NUMBER_PREFIX_MASK) {
            flushComposing(sink)
            isNumberSubMode = true
            return true
        }

        if (pendingGeotPrefix) {
            pendingGeotPrefix = false
            if (mask == BrailleMask.of(2, 3, 4)) {
                sink.commitText("것")
                return true
            }
        }

        if (mask == BrailleTables.GEOT_PREFIX_MASK) {
            flushComposing(sink)
            pendingGeotPrefix = true
            return true
        }

        if (mask == BrailleTables.HYPHEN_MASK) {
            flushComposing(sink)
            sink.commitText("-")
            return true
        }

        // 1. Fortis combination (dot 6 followed by ㄱ,ㄷ,ㅂ,ㅅ,ㅈ)
        if (pendingFortisPrefix && composingVowel == null && composingFinal == null) {
            val init = BrailleTables.koreanInitials[mask]
            val fortis = if (init != null) BrailleTables.koreanFortisMap[init] else null
            if (fortis != null) {
                composingInitial = fortis
                pendingFortisPrefix = false
                sink.setComposingText(currentHangulString())
                return true
            }
        }

        // 2. Two-cell compound vowel (ㅑ/ㅘ/ㅝ/ㅜ + ㅐ)
        if (mask == BrailleTables.KOREAN_AE_MASK && composingFinal == null) {
            val combined = when (composingVowel) {
                'ㅑ' -> 'ㅒ'
                'ㅘ' -> 'ㅙ'
                'ㅝ' -> 'ㅞ'
                'ㅜ' -> 'ㅟ'
                else -> null
            }
            if (combined != null) {
                lastVowelBeforeCompound = composingVowel
                composingVowel = combined
                sink.setComposingText(currentHangulString())
                return true
            }
        }

        // 3. Final consonant when a vowel is active
        if (composingVowel != null) {
            val finalCons = BrailleTables.koreanFinals[mask]
            if (finalCons != null) {
                if (composingFinal == null) {
                    composingFinal = finalCons
                    sink.setComposingText(currentHangulString())
                    return true
                } else {
                    val compound = BrailleTables.compoundFinals[composingFinal!! to finalCons]
                    if (compound != null) {
                        composingFinal = compound
                        sink.setComposingText(currentHangulString())
                        return true
                    }
                }
            }
        }

        // 4. Vowel
        val vowel = BrailleTables.koreanVowels[mask]
        if (vowel != null) {
            if (composingInitial != null && composingVowel == null) {
                pendingFortisPrefix = false
                composingVowel = vowel
                autoInsertedOInitial = false
                lastVowelBeforeCompound = null
                sink.setComposingText(currentHangulString())
            } else {
                flushComposing(sink)
                composingInitial = 'ㅇ'
                composingVowel = vowel
                autoInsertedOInitial = true
                lastVowelBeforeCompound = null
                sink.setComposingText(currentHangulString())
            }
            return true
        }

        // 5. Initial consonant
        val initial = BrailleTables.koreanInitials[mask]
        if (initial != null) {
            flushComposing(sink)
            composingInitial = initial
            autoInsertedOInitial = false
            pendingFortisPrefix = (mask == BrailleMask.of(6))
            sink.setComposingText(currentHangulString())
            return true
        }

        // 6. Syllable abbreviations (가, 사)
        val syllAbbrev = BrailleTables.koreanSyllableAbbrev[mask]
        if (syllAbbrev != null) {
            flushComposing(sink)
            composingInitial = syllAbbrev.first
            composingVowel = syllAbbrev.second
            autoInsertedOInitial = false
            sink.setComposingText(currentHangulString())
            return true
        }

        // 7. Vowel + Final abbreviations (억, 언, 얼, 연, 열, 영, 옥, 온, 옹, 운, 울, 은, 을, 인)
        val vfAbbrev = BrailleTables.koreanVowelFinalAbbrev[mask]
        if (vfAbbrev != null) {
            if (composingInitial != null && composingVowel == null) {
                pendingFortisPrefix = false
                composingVowel = vfAbbrev.first
                composingFinal = vfAbbrev.second
                autoInsertedOInitial = false
                sink.setComposingText(currentHangulString())
            } else {
                flushComposing(sink)
                composingInitial = 'ㅇ'
                composingVowel = vfAbbrev.first
                composingFinal = vfAbbrev.second
                autoInsertedOInitial = true
                sink.setComposingText(currentHangulString())
            }
            return true
        }

        // 8. Standalone final / ㅇ
        val standalone = BrailleTables.koreanFinals[mask]
        if (standalone != null) {
            flushComposing(sink)
            sink.commitText(standalone.toString())
            return true
        }

        return false
    }

    private fun commitEnglish(mask: Int, sink: BrailleTextSink): Boolean {
        if (mask == BrailleTables.NUMBER_PREFIX_MASK) {
            isNumberSubMode = true
            return true
        }
        if (mask == BrailleTables.ENGLISH_CAP_MASK) {
            toggleShift()
            return true
        }
        val letter = BrailleTables.englishLetters[mask]
        if (letter != null) {
            val out = if (isShiftActive || isCapsLock) letter.uppercaseChar() else letter
            sink.commitText(out.toString())
            if (isShiftActive && !isCapsLock) {
                isShiftActive = false
            }
            return true
        }
        val punct = BrailleTables.englishPunctuation[mask]
        if (punct != null) {
            sink.commitText(punct)
            return true
        }
        return false
    }

    private fun commitSymbol(mask: Int, sink: BrailleTextSink): Boolean {
        val sym = BrailleTables.symbolMap[mask] ?: return false
        sink.commitText(sym)
        return true
    }

    fun commitDirectText(text: String, sink: BrailleTextSink) {
        flushComposing(sink)
        isNumberSubMode = false
        sink.commitText(text)
    }

    fun commitSpace(sink: BrailleTextSink) {
        flushComposing(sink)
        isNumberSubMode = false
        sink.commitText(" ")
    }

    fun commitEnter(sink: BrailleTextSink) {
        flushComposing(sink)
        isNumberSubMode = false
        sink.performEnter()
    }

    fun backspace(sink: BrailleTextSink) {
        if (pendingGeotPrefix) {
            pendingGeotPrefix = false
            return
        }
        if (hasHangulComposing()) {
            when {
                composingFinal != null -> {
                    val splitFirst = BrailleTables.splitCompoundFinals[composingFinal]
                    composingFinal = splitFirst
                }
                composingVowel != null -> {
                    if (lastVowelBeforeCompound != null) {
                        composingVowel = lastVowelBeforeCompound
                        lastVowelBeforeCompound = null
                    } else {
                        composingVowel = null
                        if (autoInsertedOInitial) {
                            composingInitial = null
                            autoInsertedOInitial = false
                        }
                    }
                }
                composingInitial != null -> {
                    composingInitial = null
                    pendingFortisPrefix = false
                    autoInsertedOInitial = false
                }
            }
            val updated = currentHangulString()
            if (updated.isEmpty()) {
                sink.setComposingText("")
            } else {
                sink.setComposingText(updated)
            }
            return
        }

        isNumberSubMode = false
        sink.deleteSurrounding(1)
    }
}
