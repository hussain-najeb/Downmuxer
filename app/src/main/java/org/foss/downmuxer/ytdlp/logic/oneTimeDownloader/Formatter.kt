package org.foss.downmuxer.ytdlp.logic.oneTimeDownloader

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

fun videoTime(seconds: Int): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60

    val twoDigits = DecimalFormat("00", DecimalFormatSymbols(Locale.US))
    return if (hours > 0) {
        "${twoDigits.format(hours)}:${twoDigits.format(minutes)}:${twoDigits.format(remainingSeconds)}"
    } else {
        "${twoDigits.format(minutes)}:${twoDigits.format(remainingSeconds)}"
    }
}

fun sizeFormatting(byte: Long): String {
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    val tb = gb * 1024.0
    val sizeFormatter = DecimalFormat("#,##0.#")


    return when {
        byte >= tb -> "${sizeFormatter.format(byte / tb)} TB"
        byte >= gb -> "${sizeFormatter.format(byte / gb)} GB"
        byte >= mb -> "${sizeFormatter.format(byte / mb)} MB"
        byte >= kb -> "${sizeFormatter.format(byte / kb)} KB"
        else -> "$byte B"
    }
}

fun resolutionFormatting(resolution: String?): String? {
    val trimmed = resolution?.trim().orEmpty()
    if (trimmed.isEmpty() || trimmed.equals("unknown", ignoreCase = true)) return null
    if (trimmed.equals("audio only", ignoreCase = true)) return trimmed
    val height = trimmed.substringAfter("x").trim()
    if (height.isEmpty()) return null
    return if (height.all(Char::isDigit)) "${height}p" else height
}