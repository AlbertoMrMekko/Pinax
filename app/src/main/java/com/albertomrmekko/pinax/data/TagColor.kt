package com.albertomrmekko.pinax.data

/** Stable identifiers and the approved RGB values for the two visual themes. */
internal enum class TagColor(val lightRgb: Long, val darkRgb: Long) {
    YELLOW(0xF7ED17, 0xFFDA00),
    RED(0xFF0000, 0xFF0000),
    BLUE(0x5CE6E9, 0x5CE6E9),
    GREEN(0x80E638, 0x80E638),
    PURPLE(0xA027D6, 0xB14DDD),
    ORANGE(0xF45300, 0xFF681B),
    BROWN(0xCC5315, 0xCD5C22),
    PINK(0xEE22CA, 0xF63FD6),
}
