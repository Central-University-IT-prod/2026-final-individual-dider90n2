package com.mvnh.core.ui.util

import com.mvnh.core.common.validation.ValidationResult

/**
 * Maps a [ValidationResult] to a [UiText] error message, or `null` if valid.
 * Used by ViewModels and Delegates to bridge domain validation into the UI layer.
 */
fun ValidationResult.toUiTextOrNull(): UiText? = when (this) {
    is ValidationResult.Valid -> null
    is ValidationResult.Invalid -> UiText.Resource(errorResId, args)
}
