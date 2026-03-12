package com.kmpproject.productbrowserapp.util

private const val TAG = "ProductBrowser"

fun logD(message: String) {
    println("$TAG [D] $message")
}

fun logE(message: String) {
    println("$TAG [E] $message")
}

fun logE(throwable: Throwable) {
    println("$TAG [E] ${throwable.message}")
    throwable.printStackTrace()
}
