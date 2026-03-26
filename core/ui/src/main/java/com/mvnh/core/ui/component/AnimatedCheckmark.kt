package com.mvnh.core.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

private const val DEFAULT_STROKE_WIDTH = 12f
private const val CHECKMARK_DRAW_DURATION_MS = 400
private const val MIN_SCALE_FOR_CHECKMARK = 0.1f

@Composable
fun AnimatedCheckmark(
    modifier: Modifier = Modifier,
    circleColor: Color = MaterialTheme.colorScheme.primary,
    checkmarkColor: Color = MaterialTheme.colorScheme.onPrimary,
    strokeWidth: Float = DEFAULT_STROKE_WIDTH
) {
    val scale = remember { Animatable(0f) }
    val pathProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        pathProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = CHECKMARK_DRAW_DURATION_MS,
                easing = FastOutSlowInEasing
            )
        )
    }

    val checkmarkPath = remember {
        Path().apply {
            moveTo(0.25f, 0.52f)
            lineTo(0.42f, 0.70f)
            lineTo(0.78f, 0.35f)
        }
    }

    val pathMeasure = remember { PathMeasure() }
    val pathSegment = remember { Path() }

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2
        val center = Offset(size.width / 2, size.height / 2)

        withTransform({
            scale(
                scale.value,
                scale.value,
                pivot = center
            )
        }) {
            drawCircle(
                color = circleColor,
                radius = radius,
                center = center
            )
        }

        if (scale.value > MIN_SCALE_FOR_CHECKMARK) {
            val drawPath = Path().apply {
                addPath(checkmarkPath)
                val matrix = androidx.compose.ui.graphics.Matrix()
                matrix.scale(x = size.width, y = size.height)
                transform(matrix)
            }

            pathMeasure.setPath(drawPath, false)
            pathSegment.reset()
            pathMeasure.getSegment(
                startDistance = 0f,
                stopDistance = pathMeasure.length * pathProgress.value,
                destination = pathSegment,
                startWithMoveTo = true
            )

            drawPath(
                path = pathSegment,
                color = checkmarkColor,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}