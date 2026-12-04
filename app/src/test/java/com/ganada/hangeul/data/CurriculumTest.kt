package com.ganada.hangeul.data

import com.ganada.hangeul.hangul.Hangul
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CurriculumTest {
    private val curriculum = CurriculumLoader.parse(File("src/main/assets/curriculum.json").readText())
    private val allLessons = curriculum.levels.flatMap { it.units }.flatMap { it.lessons + listOfNotNull(it.test) }

    @Test fun parsesAndIdsAreUnique() {
        val ids = curriculum.levels.flatMap { it.units }.map { it.id } + allLessons.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(allLessons.size > 30)
    }

    @Test fun everyGradedItemHasAnAnswer() {
        for (l in allLessons) for (item in l.items) {
            when (item.type) {
                ItemType.SPEAK -> assertTrue("${l.id}: speak sin texto", item.text.isNotBlank())
                ItemType.BUILD -> assertEquals(
                    "${l.id}: las piezas no forman ${item.text}",
                    item.text, Hangul.compose(item.parts.joinToString("").toList()),
                )
                else -> if (item.type.isGraded) assertTrue("${l.id}: ${item.type} sin respuesta", item.answer.isNotBlank())
            }
            if (item.type == ItemType.SENTENCE_CHOOSE || item.type == ItemType.SENTENCE_TYPE) {
                assertTrue("${l.id}: frase sin hueco", "___" in item.prompt)
            }
        }
    }

    /** Ninguna letra latina en el contenido: ni romanización ni traducción. */
    @Test fun noLatinLetters() {
        val latin = Regex("[A-Za-z]")
        for (l in allLessons) for (item in l.items) {
            val texts = listOf(item.text, item.speak, item.answer, item.prompt, item.example) + item.options + item.lines
            texts.forEach { assertTrue("${l.id}: '$it'", !latin.containsMatchIn(it)) }
        }
    }

    @Test fun everyTestMixesWritingListeningAndSpeaking() {
        val writing = setOf(ItemType.LISTEN_WRITE, ItemType.LOOK_WRITE, ItemType.PICTURE_WRITE,
            ItemType.PICTURE_TYPE, ItemType.LISTEN_TYPE, ItemType.SENTENCE_TYPE)
        val listening = setOf(ItemType.LISTEN_CHOOSE, ItemType.LISTEN_WRITE, ItemType.LISTEN_TYPE)
        for (u in curriculum.levels.flatMap { it.units }) {
            val test = u.test ?: continue
            val types = test.items.map { it.type }.toSet()
            assertTrue("${u.id}: sin escritura", types.any { it in writing })
            assertTrue("${u.id}: sin audio", types.any { it in listening })
            assertTrue("${u.id}: sin grabación", ItemType.SPEAK in types)
        }
    }
}
