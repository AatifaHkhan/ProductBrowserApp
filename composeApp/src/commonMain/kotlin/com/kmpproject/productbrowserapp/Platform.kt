package com.kmpproject.productbrowserapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform