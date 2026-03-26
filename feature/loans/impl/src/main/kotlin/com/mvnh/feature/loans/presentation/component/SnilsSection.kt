package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.component.LoanHubTextField
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.SnilsVisualTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R

@Composable
internal fun SnilsSection(
    snils: String,
    onSnilsChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    snilsError: UiText? = null
) {
    ContentSection(
        title = UiText.Resource(R.string.your_snils),
        trailingAction = {
            var showTooltip by remember { mutableStateOf(false) }
            var iconSize by remember { mutableStateOf(IntSize.Zero) }

            IconButton(
                onClick = { showTooltip = !showTooltip },
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        iconSize = coordinates.size
                    }
                    .size(MaterialTheme.dimens.slimXl)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.info_24px),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showTooltip) {
                Popup(
                    alignment = Alignment.TopEnd,
                    offset = IntOffset(x = iconSize.width, y = iconSize.height),
                    properties = PopupProperties(
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true,
                        focusable = true
                    ),
                    onDismissRequest = { showTooltip = false }
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(MaterialTheme.dimens.m)
                    ) {
                        Text(
                            text = UiText.Resource(R.string.snils_info).asString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) {
        LoanHubTextField(
            value = snils,
            onValueChange = { input ->
                val clean = input.filter { it.isDigit() }.take(11) // snils length is 11 digits
                onSnilsChanged(clean)
            },
            label = UiText.Resource(R.string.snils_label),
            placeholder = {
                Text(text = UiText.Resource(R.string.snils_placeholder).asString())
            },
            visualTransformation = SnilsVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.id_card_24px),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            errorText = snilsError,
            modifier = Modifier.fillMaxWidth()
        )
    }
}