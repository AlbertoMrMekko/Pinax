package com.albertomrmekko.pinax.tags

internal fun popBackStack(backStack: MutableList<String>, busy: Boolean) {
    if (!busy && backStack.size > 1) backStack.removeAt(backStack.lastIndex)
}
