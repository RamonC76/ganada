package com.ganada.hangeul.hangul

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HangulTest {
    private fun c(keys: String) = Hangul.compose(keys.toList())

    @Test fun simpleSyllables() {
        assertEquals("가", c("ㄱㅏ"))
        assertEquals("간", c("ㄱㅏㄴ"))
        assertEquals("한국어", c("ㅎㅏㄴㄱㅜㄱㅇㅓ"))
    }

    @Test fun finalMovesToNextSyllable() {
        assertEquals("가나", c("ㄱㅏㄴㅏ"))
        assertEquals("사과", c("ㅅㅏㄱㅗㅏ"))
    }

    @Test fun compoundVowelsAndFinals() {
        assertEquals("왜", c("ㅇㅗㅐ"))
        assertEquals("의자", c("ㅇㅡㅣㅈㅏ"))
        assertEquals("닭", c("ㄷㅏㄹㄱ"))
        assertEquals("닭이", c("ㄷㅏㄹㄱㅇㅣ"))
        assertEquals("달기", c("ㄷㅏㄹㄱㅣ"))
        assertEquals("없어요", c("ㅇㅓㅂㅅㅇㅓㅇㅛ"))
    }

    @Test fun loneJamoAndSpaces() {
        assertEquals("ㄱ", c("ㄱ"))
        assertEquals("ㅏ", c("ㅏ"))
        assertEquals("ㄱㄴ", c("ㄱㄴ"))
        assertEquals("안녕 하세요", c("ㅇㅏㄴㄴㅕㅇ ㅎㅏㅅㅔㅇㅛ"))
        // ㄸ no puede ser 받침: empieza sílaba nueva.
        assertEquals("가ㄸ", c("ㄱㅏㄸ"))
    }

    @Test fun backspaceIsRemovingLastKey() {
        val keys = "ㄱㅏㄴ".toMutableList()
        keys.removeAt(keys.lastIndex)
        assertEquals("가", Hangul.compose(keys))
    }

    @Test fun decomposeAndSimilarity() {
        assertEquals("ㅇㅗㅐ".toList(), Hangul.decompose("왜"))
        assertEquals(1.0, Hangul.similarity("사과", "사과!"), 0.0)
        assertTrue(Hangul.similarity("사과", "사가") in 0.7..0.9)
        assertTrue(Hangul.sameText("ᄀ", "ㄱ"))
    }
}
