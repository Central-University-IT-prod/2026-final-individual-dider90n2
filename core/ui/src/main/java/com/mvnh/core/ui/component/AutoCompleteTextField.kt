package com.mvnh.core.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import kotlinx.collections.immutable.ImmutableList

private val SUGGESTION_DROPDOWN_MAX_HEIGHT = 240.dp
private val SUGGESTION_DIVIDER_THICKNESS = 1.dp
private const val SUGGESTION_DIVIDER_ALPHA = 0.5f

@Composable
fun <T> AutoCompleteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: ImmutableList<T>,
    onSuggestionClick: (T) -> Unit,
    suggestionTitle: (T) -> String,
    keySelector: (T) -> Any,
    label: UiText,
    modifier: Modifier = Modifier,
    suggestionSubtitle: ((T) -> String?)? = null,
    isLoading: Boolean = false,
    errorText: UiText? = null,
    isError: Boolean = errorText != null,
    readOnly: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    var textFieldSize by remember { mutableStateOf(IntSize.Zero) }
    var isFocused by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0

    val showSuggestions = isFocused && suggestions.isNotEmpty() && isKeyboardOpen

    Box(modifier = modifier) {
        LoanHubTextField(
            value = TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            ),
            onValueChange = onValueChange,
            label = label,
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldSize = coordinates.size
                }
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                },
            errorText = errorText,
            isError = isError,
            placeholder = placeholder,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            leadingIcon = leadingIcon,
            readOnly = readOnly,
            suffix = if (isLoading) {
                {
                    CircularProgressIndicator(
                        modifier = Modifier.size(MaterialTheme.dimens.l),
                        strokeWidth = MaterialTheme.dimens.xs,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else null
        )

        if (showSuggestions) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(0, textFieldSize.height),
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    clippingEnabled = false
                )
            ) {
                Surface(
                    modifier = Modifier
                        .width(with(density) { textFieldSize.width.toDp() })
                        .heightIn(max = SUGGESTION_DROPDOWN_MAX_HEIGHT),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = MaterialTheme.dimens.s,
                ) {
                    LazyColumn {
                        items(
                            items = suggestions,
                            key = keySelector
                        ) { item ->
                            SuggestionItem(
                                title = suggestionTitle(item),
                                subtitle = suggestionSubtitle?.invoke(item),
                                onClick = {
                                    onSuggestionClick(item)
                                }
                            )

                            if (item != suggestions.last()) {
                                HorizontalDivider(
                                    thickness = SUGGESTION_DIVIDER_THICKNESS,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = SUGGESTION_DIVIDER_ALPHA)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionItem(
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = MaterialTheme.dimens.m,
                vertical = MaterialTheme.dimens.slimL
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}