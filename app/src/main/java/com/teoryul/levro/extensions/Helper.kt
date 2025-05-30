package com.teoryul.levro.extensions

fun MutableList<*>.clearSafe() {
    if (isEmpty()) return
    clear()
}

fun MutableSet<*>.clearSafe() {
    if (isEmpty()) return
    clear()
}

fun MutableMap<*, *>.clearSafe() {
    if (isEmpty()) return
    clear()
}