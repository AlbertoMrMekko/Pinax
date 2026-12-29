package com.albertomrmekko.pinax.data

/** Stable identifiers and the approved RGB values for the two visual themes. */
internal enum class TagColor(val lightRgb: Long, val darkRgb: Long) {
    YELLOW(0xE5E917, 0xFFDA00),
    RED(0xFF0000, 0xFF0000),
    BLUE(0x5CE6E9, 0x5CE6E9),
    GREEN(0x80E638, 0x80E638),
    PURPLE(0xA027D6, 0xB14DDD),
    ORANGE(0xFF6E24, 0xFF681B),
    BROWN(0xB64D17, 0x73441E),
    PINK(0xEE22CA, 0xF63FD6),
}
