package com.example.myapplication.ui.profile

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class Badge(
    val id: String,
    @param:DrawableRes val iconRes: Int,
    val name: String,
    @param:StringRes val descRes: Int,
    val unlocked: Boolean
)
