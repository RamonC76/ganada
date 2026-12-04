package com.ganada.hangeul.hangul

import java.text.Normalizer

/**
 * Utilidades de Hangul: composición de sílabas a partir de jamos (autómata 두벌식),
 * descomposición y similitud a nivel jamo para calificar respuestas.
 */
object Hangul {
    private const val BASE = 0xAC00
    private const val LAST = 0xD7A3

    const val CHO = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
    const val JUNG = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ"
    // Índice 0 = sin 받침.
    const val JONG = "\u0000ㄱㄲㄳㄴㄵㄶㄷㄹㄺㄻㄼㄽㄾㄿㅀㅁㅂㅄㅅㅆㅇㅈㅊㅋㅌㅍㅎ"

    private val VOWEL_PAIRS = mapOf(
        "ㅗㅏ" to 'ㅘ', "ㅗㅐ" to 'ㅙ', "ㅗㅣ" to 'ㅚ',
        "ㅜㅓ" to 'ㅝ', "ㅜㅔ" to 'ㅞ', "ㅜㅣ" to 'ㅟ',
        "ㅡㅣ" to 'ㅢ',
    )
    private val FINAL_PAIRS = mapOf(
        "ㄱㅅ" to 'ㄳ', "ㄴㅈ" to 'ㄵ', "ㄴㅎ" to 'ㄶ',
        "ㄹㄱ" to 'ㄺ', "ㄹㅁ" to 'ㄻ', "ㄹㅂ" to 'ㄼ', "ㄹㅅ" to 'ㄽ',
        "ㄹㅌ" to 'ㄾ', "ㄹㅍ" to 'ㄿ', "ㄹㅎ" to 'ㅀ', "ㅂㅅ" to 'ㅄ',
    )
    private val FINAL_SPLIT = FINAL_PAIRS.entries.associate { (k, v) -> v to (k[0] to k[1]) }
    private val VOWEL_SPLIT = VOWEL_PAIRS.entries.associate { (k, v) -> v to (k[0] to k[1]) }

    fun isConsonant(c: Char) = c in 'ㄱ'..'ㅎ'
    fun isVowel(c: Char) = c in 'ㅏ'..'ㅣ'
    fun isSyllable(c: Char) = c.code in BASE..LAST

    fun syllable(cho: Char, jung: Char, jong: Char? = null): Char {
        val ci = CHO.indexOf(cho)
        val ji = JUNG.indexOf(jung)
        val ti = if (jong == null) 0 else JONG.indexOf(jong)
        require(ci >= 0 && ji >= 0 && ti >= 0) { "jamo inválido: $cho $jung $jong" }
        return (BASE + (ci * 21 + ji) * 28 + ti).toChar()
    }

    /**
     * Arma texto a partir de la secuencia de teclas del teclado 두벌식.
     * Se recalcula siempre desde la secuencia completa, así que borrar
     * equivale a quitar la última tecla (comportamiento natural en coreano: 간 → 가 → ㄱ).
     */
    fun compose(keys: List<Char>): String {
        val out = StringBuilder()
        var cho: Char? = null
        var jung: Char? = null
        var jong: Char? = null

        fun flush() {
            when {
                cho != null && jung != null -> out.append(syllable(cho!!, jung!!, jong))
                cho != null -> out.append(cho)
                jung != null -> out.append(jung)
            }
            cho = null; jung = null; jong = null
        }

        for (k in keys) {
            when {
                isConsonant(k) -> when {
                    cho != null && jung != null && jong == null ->
                        if (JONG.indexOf(k) > 0) jong = k else { flush(); cho = k }
                    jong != null -> {
                        val pair = FINAL_PAIRS["${jong}$k"]
                        if (pair != null) jong = pair else { flush(); cho = k }
                    }
                    else -> { flush(); cho = k }
                }
                isVowel(k) -> when {
                    jong != null -> {
                        // El 받침 pasa a ser la inicial de la siguiente sílaba: 각 + ㅏ → 가가
                        val split = FINAL_SPLIT[jong!!]
                        val moved: Char
                        if (split != null) { jong = split.first; moved = split.second } else { moved = jong!!; jong = null }
                        flush(); cho = moved; jung = k
                    }
                    jung != null -> {
                        val pair = VOWEL_PAIRS["${jung}$k"]
                        if (pair != null) jung = pair else { flush(); jung = k }
                    }
                    cho != null -> jung = k
                    else -> jung = k
                }
                else -> { flush(); out.append(k) }
            }
        }
        flush()
        return out.toString()
    }

    /** Descompone en jamos básicos (los compuestos se separan: 왜 → ㅇㅗㅐ, 닭 → ㄷㅏㄹㄱ). */
    fun decompose(text: String): List<Char> {
        val out = ArrayList<Char>()
        for (raw in normalize(text)) {
            if (isSyllable(raw)) {
                val idx = raw.code - BASE
                out += CHO[idx / (21 * 28)]
                splitVowel(JUNG[(idx % (21 * 28)) / 28], out)
                val t = idx % 28
                if (t > 0) splitFinal(JONG[t], out)
            } else if (isVowel(raw)) {
                splitVowel(raw, out)
            } else if (isConsonant(raw)) {
                splitFinal(raw, out)
            } else if (!raw.isWhitespace() && raw !in PUNCTUATION) {
                out += raw
            }
        }
        return out
    }

    private fun splitVowel(v: Char, out: MutableList<Char>) {
        val s = VOWEL_SPLIT[v]
        if (s != null) { out += s.first; out += s.second } else out += v
    }

    private fun splitFinal(c: Char, out: MutableList<Char>) {
        val s = FINAL_SPLIT[c]
        if (s != null) { out += s.first; out += s.second } else out += c
    }

    private const val PUNCTUATION = ".,!?~·…'\"()[]-"

    /**
     * Normaliza texto para comparar: NFC, jamos del bloque U+1100 → jamos de compatibilidad,
     * sin espacios ni puntuación.
     */
    fun normalize(text: String): String {
        val nfc = Normalizer.normalize(text, Normalizer.Form.NFC)
        val sb = StringBuilder()
        for (c in nfc) {
            val mapped = CONJOINING_TO_COMPAT[c] ?: c
            if (!mapped.isWhitespace() && mapped !in PUNCTUATION) sb.append(mapped)
        }
        return sb.toString()
    }

    /** Similitud 0..1 basada en distancia de edición entre secuencias de jamos. */
    fun similarity(a: String, b: String): Double {
        val x = decompose(a)
        val y = decompose(b)
        if (x.isEmpty() && y.isEmpty()) return 1.0
        val d = levenshtein(x, y)
        return 1.0 - d.toDouble() / maxOf(x.size, y.size)
    }

    fun sameText(a: String, b: String) = normalize(a) == normalize(b)

    private fun <T> levenshtein(a: List<T>, b: List<T>): Int {
        var prev = IntArray(b.size + 1) { it }
        var cur = IntArray(b.size + 1)
        for (i in 1..a.size) {
            cur[0] = i
            for (j in 1..b.size) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            }
            val t = prev; prev = cur; cur = t
        }
        return prev[b.size]
    }

    // Jamos iniciales (U+1100…) y vocales (U+1161…) que algunos reconocedores devuelven.
    private val CONJOINING_TO_COMPAT: Map<Char, Char> = buildMap {
        val choConj = "ᄀᄁᄂᄃᄄᄅᄆᄇᄈᄉᄊᄋᄌᄍᄎᄏᄐᄑᄒ"
        choConj.forEachIndexed { i, c -> put(c, CHO[i]) }
        for (i in 0 until 21) put((0x1161 + i).toChar(), JUNG[i])
        for (i in 1 until 28) put((0x11A7 + i).toChar(), JONG[i])
    }
}
