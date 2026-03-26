package com.mvnh.feature.loans.presentation.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.text.font.FontWeight
import com.mvnh.core.common.util.formatDecimal
import com.mvnh.core.ui.theme.size.dimens

private const val ELLIPSIS = "..."
private const val MIN_PAYMENT_THRESHOLD = 1.0
private const val GRADIENT_PRIMARY_ALPHA = 0.8f
private const val GRADIENT_SECONDARY_ALPHA = 0.3f
private const val DECIMAL_PLACES_KOPECKS = 2

@Composable
internal fun LoanMonthlyPaymentCard(
    monthlyPayment: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    val colorScheme = MaterialTheme.colorScheme
    val gradientColors = remember(isDark, colorScheme) {
        if (isDark) {
            listOf(
                colorScheme.secondaryContainer.copy(alpha = GRADIENT_PRIMARY_ALPHA),
                colorScheme.surfaceContainerHighest
            )
        } else {
            listOf(
                colorScheme.primaryContainer.copy(alpha = GRADIENT_PRIMARY_ALPHA),
                colorScheme.surfaceVariant.copy(alpha = GRADIENT_SECONDARY_ALPHA)
            )
        }
    }

    val cornerRadius = MaterialTheme.dimens.slimL
    val monthlyPaymentFormatted = if (monthlyPayment > MIN_PAYMENT_THRESHOLD) {
        monthlyPayment.formatDecimal(
            decimalPlaces = DECIMAL_PLACES_KOPECKS,
            decimalSeparator = ','
        )
    } else ELLIPSIS

    Box(
        modifier = modifier
            .drawBehind {
                drawRoundRect(
                    brush = Brush.horizontalGradient(gradientColors),
                    size = size,
                    cornerRadius = CornerRadius(cornerRadius.toPx())
                )
            }
            .clipToBounds()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = MaterialTheme.dimens.l,
                    vertical = MaterialTheme.dimens.slimL
                )
        ) {
            AnimatedContent(
                targetState = monthlyPaymentFormatted,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInVertically { height -> height } + fadeIn()) togetherWith
                                (slideOutVertically { height -> -height } + fadeOut())
                    } else {
                        (slideInVertically { height -> -height } + fadeIn()) togetherWith
                                (slideOutVertically { height -> height } + fadeOut())
                    }.using(
                        SizeTransform(clip = false)
                    )
                },
                label = "PaymentAnimation",
                modifier = Modifier
                    .alignBy(FirstBaseline)
                    .fillMaxHeight()
            ) { targetPayment ->
                Text(
                    text = targetPayment,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.width(MaterialTheme.dimens.s))

            Text(
                text = currencySymbol,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                color = if (isDark) colorScheme.onSecondaryContainer.copy(alpha = GRADIENT_PRIMARY_ALPHA)
                else colorScheme.onSurfaceVariant,
                modifier = Modifier.alignBy(FirstBaseline)
            )
        }
    }
}