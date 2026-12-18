package com.albertomrmekko.pinax.data

import java.text.Normalizer
import java.util.Locale

internal object NameRules {
    fun validate(name: String): String {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= 50)
        require(trimmed.codePoints().noneMatch {
            Character.getType(it) == Character.OTHER_SYMBOL.toInt() || it == 0xFE0F || it == 0x20E3
        })
        return trimmed
    }

    fun normalize(value: String): String {
        val decomposed = Normalizer.normalize(value.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        val result = StringBuilder()
        decomposed.forEach { char ->
            if (char == '\u0303' && result.lastOrNull() == 'n') result.append(char)
            else if (Character.getType(char) !in listOf(Character.NON_SPACING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt(), Character.ENCLOSING_MARK.toInt())) result.append(char)
        }
        return result.toString()
    }
}
