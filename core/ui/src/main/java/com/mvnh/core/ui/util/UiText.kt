package com.mvnh.core.ui.util

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

@Stable
sealed interface UiText {
    data class Resource(
        @StringRes val resId: Int,
        val args: List<Any> = emptyList()
    ) : UiText

    data class Raw(val value: String) : UiText

    data class Plural(
        @PluralsRes val resId: Int,
        val count: Int,
        val args: List<Any> = emptyList()
    ) : UiText
}

@Composable
fun UiText.asString(): String {
    return when (this) {
        is UiText.Raw -> value
        is UiText.Resource -> stringResource(resId, *args.toTypedArray())
        is UiText.Plural -> pluralStringResource(resId, count, *args.toTypedArray())
    }
}

fun UiText.asString(context: Context): String {
    return when (this) {
        is UiText.Raw -> value
        is UiText.Resource -> context.getString(resId, *args.toTypedArray())
        is UiText.Plural -> context.resources.getQuantityString(resId, count, *args.toTypedArray())
    }
}
