package com.example.data.translations

object SerbianTransliterator {
    private val digraphMap: List<Pair<String, String>> = listOf(
        "DŽ" to "Џ",
        "Dž" to "Џ",
        "dž" to "џ",
        "LJ" to "Љ",
        "Lj" to "Љ",
        "lj" to "љ",
        "NJ" to "Њ",
        "Nj" to "Њ",
        "nj" to "њ",
    )

    private val charMap: Map<Char, Char> = mapOf(
        'A' to 'А', 'a' to 'а',
        'B' to 'Б', 'b' to 'б',
        'V' to 'В', 'v' to 'в',
        'G' to 'Г', 'g' to 'г',
        'D' to 'Д', 'd' to 'д',
        'Đ' to 'Ђ', 'đ' to 'ђ',
        'E' to 'Е', 'e' to 'е',
        'Ž' to 'Ж', 'ž' to 'ж',
        'Z' to 'З', 'z' to 'з',
        'I' to 'И', 'i' to 'и',
        'J' to 'Ј', 'j' to 'ј',
        'K' to 'К', 'k' to 'к',
        'L' to 'Л', 'l' to 'л',
        'M' to 'М', 'm' to 'м',
        'N' to 'Н', 'n' to 'н',
        'O' to 'О', 'o' to 'о',
        'P' to 'П', 'p' to 'п',
        'R' to 'Р', 'r' to 'р',
        'S' to 'С', 's' to 'с',
        'T' to 'Т', 't' to 'т',
        'Ć' to 'Ћ', 'ć' to 'ћ',
        'U' to 'У', 'u' to 'у',
        'F' to 'Ф', 'f' to 'ф',
        'H' to 'Х', 'h' to 'х',
        'C' to 'Ц', 'c' to 'ц',
        'Č' to 'Ч', 'č' to 'ч',
        'Š' to 'Ш', 'š' to 'ш',
    )

    /**
     * Converts Serbian Latin text (including č, ć, đ, š, ž and digraphs dž, lj, nj)
     * into Serbian Cyrillic while preserving punctuation, numbers, and format specifiers (%d, %s, %f).
     */
    fun toCyrillic(input: String): String {
        val out = StringBuilder(input.length)
        var i = 0
        while (i < input.length) {
            if (input[i] == '%' && i + 1 < input.length) {
                val next = input[i + 1]
                if (next == 'd' || next == 's' || next == 'f') {
                    out.append(input[i]).append(next)
                    i += 2
                    continue
                }
            }
            var matchedDigraph = false
            if (i + 1 < input.length) {
                val two = input.substring(i, i + 2)
                for ((lat, cyr) in digraphMap) {
                    if (two == lat) {
                        out.append(cyr)
                        i += 2
                        matchedDigraph = true
                        break
                    }
                }
            }
            if (matchedDigraph) continue

            val ch = input[i]
            out.append(charMap[ch] ?: ch)
            i += 1
        }
        return out.toString()
    }
}
