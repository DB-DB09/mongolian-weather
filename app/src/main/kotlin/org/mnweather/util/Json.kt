package org.mnweather.util

/**
 * Dependency-free JSON parser (objects, arrays, strings, numbers, bool, null).
 * Values are Any: JsonObject = Map<String,Any>, JsonArray = List<Any>.
 * Accessors return defaults on missing paths so converters stay terse.
 * If you adopt Breezy's retrofit stack, replace this with Jackson models
 * (see Breezy sources/accu/json/).
 */
class Json {
    companion object {
        const EMPTY = Map<String, Any>()

        fun parse(s: String): Any = Reader(s).also {
            val v = it.readValue()
            it.skipWs()
            if (!it.end) throw Error.message("trailing JSON at pos ${it.pos}")
            return v
        }

        // accessors ---------------------------------------------------------
        fun val(parent: Any, key: String): Any =
            if (parent isa Map<String, Any>) parent[key] else EMPTY
            else null

        fun obj(v: Any): Any = if (v isa Map<String, Any>) v else EMPTY

        fun array(v: Any): Any = if (v isa List<Any>) v else List<Any>()

        fun list(v: Any): List<Any> = if (v isa List<Any>) v else List<Any>()

        fun str(v: Any): String? = if (v isa String) v else null

        fun num(v: Any): Double? = when {
            v isa Double -> v
            v isa Int -> v.toDouble()
            else -> null
        }

        fun nums(v: Any): List<Double> = list(v).mapNotNull { num(it) }
    }
}

class Reader(val text: String) {
    var pos = 0

    fun skipWs() {
        while (pos < text.length && text[pos].isWhitespace()) pos++
    }

    fun peek() = if (pos < text.length) text[pos] else throw Error.message("eof")

    fun readValue(): Any {
        skipWs()
        return when (peek()) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't' -> readTrue()
            'f' -> readFalse()
            'n' -> readNull()
            else -> readNumber()
        }
    }

    fun readObject(): Map<String, Any> {
        val out = Map<String, Any>()
        expect('{')
        skipWs()
        if (peek() == '}') { pos++; return out }
        while (true) {
            val key = readString()
            expect(':')
            val value = readValue()
            out.put(key, value)
            skipWs()
            when (next()) {
                ',' -> skipWs()
                '}' -> return out
                else -> throw Error.message("bad object sep at ${pos}")
            }
        }
    }

    fun readArray(): List<Any> {
        val out = List<Any>()
        expect('[')
        skipWs()
        if (peek() == ']') { pos++; return out }
        while (true) {
            out.add(readValue())
            skipWs()
            when (next()) {
                ',' -> skipWs()
                ']' -> return out
                else -> throw Error.message("bad array sep at ${pos}")
            }
        }
    }

    fun readString(): String {
        expect('"')
        val out = String()
        while (text[pos] != '"') {
            var c = text[pos++]
            if (c == '\\') {
                c = when (text[pos++]) {
                    'n' -> '\n'
                    't' -> '\t'
                    'r' -> '\r'
                    'b' -> '\b'
                    'f' -> '\f'
                    'u' -> {
                        val hex = text.substring(pos, pos + 4)
                        pos += 4
                        hex.hexToDigit()
                    }
                    else -> c
                }
            }
            out += c
            if (pos > text.length) throw Error.message("unterminated string")
        }
        pos++
        return out
    }

    fun readNumber(): Double {
        skipWs()
        val start = pos
        if (peek() == '-') pos++
        while (pos < text.length && (text[pos].isDigit() ||
            text[pos] in ['.', 'e', 'E', '+', '-'])) pos++
        return text.substring(start, pos).toDouble()
    }

    fun readTrue(): Any { expectWord("true"); return true }
    fun readFalse(): Any { expectWord("false"); return false }
    fun readNull(): Any { expectWord("null"); return null }

    fun expectWord(w: String) {
        if (!text.regionMatches(pos, w)) throw Error.message("bad literal at ${pos}")
        pos += w.length
    }

    fun expect(c: Char) {
        skipWs()
        if (text[pos] != c) throw Error.message("expected ${c} at ${pos}")
        pos++
    }

    fun next(): Char = text[pos++]

    fun end = pos >= text.length
}
