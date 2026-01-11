package com.example.videoplayer.common

import android.annotation.SuppressLint

@SuppressLint("DefaultLocale")
fun convertBytesToMB(sizeString: String?): String {
    return try {
        val bytes = sizeString?.toLongOrNull() ?: return "0.00"
        val mb = bytes.toDouble() / (1024 * 1024)  // bytes → MB
        String.format("%.2f", mb) // keep 2 decimal places
    } catch (e: Exception) {
        "0.00"
    }
}