package com.mvnh.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString

@Composable
fun ContentSection(
    title: UiText,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.dimens.m)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.asString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            trailingAction?.invoke()
        }
        Spacer(modifier = Modifier.height(MaterialTheme.dimens.slimM))
        content()
    }
}

@Composable
fun ContentSection(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.dimens.m)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                title()
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            trailingAction?.invoke()
        }
        Spacer(modifier = Modifier.height(MaterialTheme.dimens.slimM))
        content()
    }
}