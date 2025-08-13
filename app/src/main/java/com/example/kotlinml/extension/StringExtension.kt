package com.example.kotlinml.extension

fun String.removeBlankSpace(): String {
    return this.replace(" ", "").trim()
}