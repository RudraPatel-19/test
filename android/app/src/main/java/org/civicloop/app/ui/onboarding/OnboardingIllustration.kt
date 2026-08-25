package org.civicloop.app.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.civicloop.app.ui.theme.CivicTeal
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.SecondaryGreen

@Composable
fun OnboardingIllustration(
    type: IllustrationType,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = when (type) {
                    IllustrationType.WELCOME_CITY -> "Clean city vector illustration with sustainable community"
                    IllustrationType.REPORT_AND_TRACK -> "Civic location reporting and tracking vector illustration"
                    IllustrationType.COMMUNITY_IMPACT -> "Green recycling rewards and environmental impact illustration"
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)

            // Outer soft background glow circle
            drawCircle(
                color = Color(0xFFE8F5E9).copy(alpha = 0.55f),
                radius = w * 0.46f,
                center = center
            )
            drawCircle(
                color = Color(0xFFD8EEDC).copy(alpha = 0.65f),
                radius = w * 0.36f,
                center = center
            )

            when (type) {
                IllustrationType.WELCOME_CITY -> {
                    // Modern clean city skyline with green parkland
                    // Horizon ground
                    drawLine(
                        color = PrimaryGreen,
                        start = Offset(w * 0.15f, h * 0.76f),
                        end = Offset(w * 0.85f, h * 0.76f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Background Buildings
                    drawRoundRect(
                        color = Color(0xFFB7E4C7),
                        topLeft = Offset(w * 0.26f, h * 0.38f),
                        size = Size(w * 0.16f, h * 0.38f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF95D5B2),
                        topLeft = Offset(w * 0.44f, h * 0.28f),
                        size = Size(w * 0.18f, h * 0.48f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFFB7E4C7),
                        topLeft = Offset(w * 0.64f, h * 0.44f),
                        size = Size(w * 0.14f, h * 0.32f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Foreground eco building with solar/green roof
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(PrimaryGreen, Color(0xFF1B4332))
                        ),
                        topLeft = Offset(w * 0.36f, h * 0.46f),
                        size = Size(w * 0.22f, h * 0.30f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )

                    // Building windows
                    for (row in 0..2) {
                        for (col in 0..1) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.85f),
                                topLeft = Offset(
                                    w * 0.39f + (col * w * 0.08f),
                                    h * 0.50f + (row * h * 0.07f)
                                ),
                                size = Size(w * 0.045f, h * 0.04f),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        }
                    }

                    // Trees on sides
                    drawCircle(
                        color = SecondaryGreen,
                        radius = w * 0.09f,
                        center = Offset(w * 0.22f, h * 0.68f)
                    )
                    drawLine(
                        color = Color(0xFF52796F),
                        start = Offset(w * 0.22f, h * 0.68f),
                        end = Offset(w * 0.22f, h * 0.76f),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawCircle(
                        color = PrimaryGreen,
                        radius = w * 0.08f,
                        center = Offset(w * 0.78f, h * 0.69f)
                    )
                    drawLine(
                        color = Color(0xFF52796F),
                        start = Offset(w * 0.78f, h * 0.69f),
                        end = Offset(w * 0.78f, h * 0.76f),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Sun / Clean Energy Arc
                    drawCircle(
                        color = Color(0xFFFBBF24).copy(alpha = 0.85f),
                        radius = w * 0.07f,
                        center = Offset(w * 0.74f, h * 0.26f)
                    )
                }

                IllustrationType.REPORT_AND_TRACK -> {
                    // Mobile reporting device + GPS pin & resolution tracker
                    // Mobile Device Frame
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.32f, h * 0.22f),
                        size = Size(w * 0.36f, h * 0.56f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Fill
                    )
                    drawRoundRect(
                        color = Color(0xFF1B4332),
                        topLeft = Offset(w * 0.32f, h * 0.22f),
                        size = Size(w * 0.36f, h * 0.56f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Map grid lines inside phone screen
                    drawRoundRect(
                        color = Color(0xFFE8F5E9),
                        topLeft = Offset(w * 0.35f, h * 0.27f),
                        size = Size(w * 0.30f, h * 0.44f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    drawLine(
                        color = Color(0xFFC8E6C9),
                        start = Offset(w * 0.35f, h * 0.38f),
                        end = Offset(w * 0.65f, h * 0.38f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFFC8E6C9),
                        start = Offset(w * 0.35f, h * 0.50f),
                        end = Offset(w * 0.65f, h * 0.50f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFFC8E6C9),
                        start = Offset(w * 0.50f, h * 0.27f),
                        end = Offset(w * 0.50f, h * 0.71f),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Large Pin Marker
                    val pinCenter = Offset(w * 0.50f, h * 0.40f)
                    val pinPath = Path().apply {
                        moveTo(pinCenter.x, pinCenter.y + h * 0.08f)
                        cubicTo(
                            pinCenter.x - w * 0.06f, pinCenter.y + h * 0.02f,
                            pinCenter.x - w * 0.06f, pinCenter.y - h * 0.04f,
                            pinCenter.x, pinCenter.y - h * 0.04f
                        )
                        cubicTo(
                            pinCenter.x + w * 0.06f, pinCenter.y - h * 0.04f,
                            pinCenter.x + w * 0.06f, pinCenter.y + h * 0.02f,
                            pinCenter.x, pinCenter.y + h * 0.08f
                        )
                        close()
                    }
                    drawPath(path = pinPath, color = PrimaryGreen, style = Fill)
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.02f,
                        center = Offset(pinCenter.x, pinCenter.y - h * 0.01f)
                    )

                    // Status Resolution Check Badge
                    drawCircle(
                        color = SecondaryGreen,
                        radius = w * 0.07f,
                        center = Offset(w * 0.72f, h * 0.32f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.07f,
                        center = Offset(w * 0.72f, h * 0.32f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Checkmark
                    val checkPath = Path().apply {
                        moveTo(w * 0.68f, h * 0.32f)
                        lineTo(w * 0.71f, h * 0.35f)
                        lineTo(w * 0.76f, h * 0.29f)
                    }
                    drawPath(
                        path = checkPath,
                        color = Color.White,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                IllustrationType.COMMUNITY_IMPACT -> {
                    // Eco Shield, Continuous Loop & Green Points Star
                    // Central Loop Badge
                    val loopCenter = Offset(w * 0.50f, h * 0.48f)
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.22f,
                        center = loopCenter
                    )
                    drawCircle(
                        color = Color(0xFFD8EEDC),
                        radius = w * 0.22f,
                        center = loopCenter,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Tri-Ribbon Recycling Loop
                    val r1 = Path().apply {
                        moveTo(w * 0.50f, h * 0.34f)
                        cubicTo(w * 0.62f, h * 0.34f, w * 0.66f, h * 0.44f, w * 0.66f, h * 0.50f)
                        lineTo(w * 0.60f, h * 0.48f)
                        cubicTo(w * 0.60f, h * 0.42f, w * 0.56f, h * 0.39f, w * 0.50f, h * 0.39f)
                        close()
                    }
                    drawPath(r1, color = PrimaryGreen, style = Fill)

                    val r2 = Path().apply {
                        moveTo(w * 0.64f, h * 0.52f)
                        lineTo(w * 0.70f, h * 0.60f)
                        lineTo(w * 0.58f, h * 0.62f)
                        cubicTo(w * 0.50f, h * 0.66f, w * 0.42f, h * 0.62f, w * 0.38f, h * 0.56f)
                        lineTo(w * 0.44f, h * 0.54f)
                        close()
                    }
                    drawPath(r2, color = SecondaryGreen, style = Fill)

                    val r3 = Path().apply {
                        moveTo(w * 0.36f, h * 0.44f)
                        lineTo(w * 0.42f, h * 0.36f)
                        lineTo(w * 0.44f, h * 0.46f)
                        cubicTo(w * 0.38f, h * 0.50f, w * 0.38f, h * 0.56f, w * 0.42f, h * 0.60f)
                        lineTo(w * 0.37f, h * 0.63f)
                        close()
                    }
                    drawPath(r3, color = CivicTeal, style = Fill)

                    // Floating Green Points Rewards Badges
                    drawCircle(
                        color = Color(0xFFFBBF24),
                        radius = w * 0.07f,
                        center = Offset(w * 0.25f, h * 0.36f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.05f,
                        center = Offset(w * 0.25f, h * 0.36f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    drawCircle(
                        color = PrimaryGreen,
                        radius = w * 0.06f,
                        center = Offset(w * 0.75f, h * 0.60f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.04f,
                        center = Offset(w * 0.75f, h * 0.60f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }
    }
}
