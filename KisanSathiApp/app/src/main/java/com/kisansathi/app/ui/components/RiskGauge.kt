package com.kisansathi.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.ui.theme.*

@Composable
fun RiskGauge(
    score: Int,
    modifier: Modifier = Modifier,
    label: String = "",
    size: Int = 200
) {
    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "gaugeAnimation"
    )

    val gaugeColor = when {
        score <= 33 -> RiskLow
        score <= 66 -> RiskModerate
        else -> RiskHigh
    }

    val statusText = when {
        score <= 33 -> "Low Risk"
        score <= 66 -> "Moderate"
        else -> "High Risk"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(size.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 20.dp.toPx()
                val arcSize = Size(
                    this.size.width - strokeWidth,
                    this.size.height - strokeWidth
                )
                val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                // Background arc
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Green zone (0-33%)
                val greenSweep = (270f * (minOf(animatedScore, 33f) / 100f))
                if (greenSweep > 0) {
                    drawArc(
                        color = RiskLow,
                        startAngle = 135f,
                        sweepAngle = greenSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Yellow zone (33-66%)
                if (animatedScore > 33) {
                    val yellowSweep = (270f * (minOf(animatedScore, 66f) - 33f) / 100f)
                    drawArc(
                        color = RiskModerate,
                        startAngle = 135f + (270f * 33f / 100f),
                        sweepAngle = yellowSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Red zone (66-100%)
                if (animatedScore > 66) {
                    val redSweep = (270f * (animatedScore - 66f) / 100f)
                    drawArc(
                        color = RiskHigh,
                        startAngle = 135f + (270f * 66f / 100f),
                        sweepAngle = redSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Center text
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${animatedScore.toInt()}",
                    fontSize = (size / 4).sp,
                    fontWeight = FontWeight.Bold,
                    color = gaugeColor
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelLarge,
                    color = gaugeColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (label.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = OnBackgroundLight,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RiskBreakdownBar(
    label: String,
    score: Int,
    modifier: Modifier = Modifier
) {
    val animatedWidth by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "barAnimation"
    )

    val barColor = when {
        score <= 33 -> RiskLow
        score <= 66 -> RiskModerate
        else -> RiskHigh
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Text(
                text = "$score/100",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            // Background
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                )
            }
            // Filled portion
            Canvas(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedWidth)
            ) {
                drawRoundRect(
                    color = barColor,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                )
            }
        }
    }
}
