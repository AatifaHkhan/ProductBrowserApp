package com.kmpproject.productbrowserapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Product Browser App",
    ) {
        App()
    }
}