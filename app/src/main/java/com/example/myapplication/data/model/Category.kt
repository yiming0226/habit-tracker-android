package com.example.myapplication.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.myapplication.R

/**
 * 习惯分类：每个分类自带一个 emoji、一张封面图（详情页大卡背景）、
 * 一个线条图标（详情页徽章）和一句定制谚语。
 * 数据库（本地 Room 与后端 habit_ym）只存 [key]（如 "studying"），
 * emoji / 封面 / 图标 / 谚语由 App 通过本枚举映射，避免在表里冗余存储。
 * App 里展示用 [display]，形如 "studying 📚"。
 */
enum class Category(
    val key: String,
    val emoji: String,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val coverRes: Int,
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val quoteRes: Int
) {
    STUDYING("studying", "\uD83D\uDCDA", R.string.category_studying, R.drawable.cover_studying, R.drawable.ic_cat_studying, R.string.quote_studying),
    EXERCISE("exercise", "\uD83C\uDFC3", R.string.category_exercise, R.drawable.cover_exercise, R.drawable.ic_cat_exercise, R.string.quote_exercise),
    WATER("water", "\uD83D\uDCA7", R.string.category_water, R.drawable.cover_water, R.drawable.ic_cat_water, R.string.quote_water),
    MEDITATION("meditation", "\uD83E\uDDD8", R.string.category_meditation, R.drawable.cover_meditation, R.drawable.ic_cat_meditation, R.string.quote_meditation),
    DIET("diet", "\uD83C\uDF4E", R.string.category_diet, R.drawable.cover_diet, R.drawable.ic_cat_diet, R.string.quote_diet),
    SLEEP("sleep", "\uD83D\uDE34", R.string.category_sleep, R.drawable.cover_sleep, R.drawable.ic_cat_sleep, R.string.quote_sleep),
    JOURNALING("journaling", "\u270D\uFE0F", R.string.category_journaling, R.drawable.cover_journaling, R.drawable.ic_cat_journaling, R.string.quote_journaling),
    FOCUS("focus", "\uD83C\uDFAF", R.string.category_focus, R.drawable.cover_focus, R.drawable.ic_cat_focus, R.string.quote_focus),
    NATURE("nature", "\uD83C\uDF31", R.string.category_nature, R.drawable.cover_nature, R.drawable.ic_cat_nature, R.string.quote_nature),
    CLEANING("cleaning", "\uD83E\uDDF9", R.string.category_cleaning, R.drawable.cover_cleaning, R.drawable.ic_cat_cleaning, R.string.quote_cleaning);

    /** 展示文案，如 "studying 📚"。 */
    val display: String get() = "$key $emoji"

    companion object {
        val DEFAULT = STUDYING

        /** 按 key 查分类；找不到回退到默认，保证老数据/异常值不崩。 */
        fun fromKey(key: String?): Category =
            entries.firstOrNull { it.key == key } ?: DEFAULT

        fun emojiOf(key: String?): String = fromKey(key).emoji
    }
}
