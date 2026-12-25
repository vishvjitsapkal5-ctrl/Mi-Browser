package com.vishvjit.browser

import android.net.Uri

private val ADDRESS = Regex(
    """^(localhost|(\d{1,3}\.){3}\d{1,3}|([\p{L}\p{N}-]+\.)+\p{L}{2,})(:\d+)?([/?#]\S*)?$"""
)

/** Turns typed text into a web address, or a Google search if it is not one. */
fun toUrl(input: String): String {
    val text = input.trim()
    return when {
        text.startsWith("http://", true) || text.startsWith("https://", true) -> text
        ADDRESS.matches(text) -> "https://$text"
        else -> "https://www.google.com/search?q=" + Uri.encode(text)
    }
}
