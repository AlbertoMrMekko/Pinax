package com.albertomrmekko.pinax.data

/** Stable identifiers and the approved RGB values for the two visual themes. */
internal enum class TagColor(val lightRgb: Long, val darkRgb: Long) {
    YELLOW(0x805600, 0xFFCA62),
    RED(0xBA1A1A, 0xFFB4AB),
    BLUE(0x005AC1, 0xADC6FF),
    GREEN(0x386A20, 0xA1D67C),
    PURPLE(0x6750A4, 0xD0BCFF),
    ORANGE(0x9C4300, 0xFFB68C),
    BROWN(0x795548, 0xE7BDB0),
    PINK(0xA33768, 0xFFB0CB),
}
