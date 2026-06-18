package com.example.myapplication.util

import android.graphics.Color
import android.view.View
import android.widget.Toast

fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}

fun View.toast(msg: String) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}

/** 安全解析颜色，解析失败回退到默认主题色。 */
fun String.toColorOrDefault(default: Int = Color.parseColor("#6750A4")): Int =
    runCatching { Color.parseColor(this) }.getOrDefault(default)
