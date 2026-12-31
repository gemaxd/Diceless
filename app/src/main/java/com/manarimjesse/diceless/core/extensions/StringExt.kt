package com.manarimjesse.diceless.core.extensions

fun String.removeSpecialCharacters(): String =
    this.filter { it.isLetterOrDigit() }