package org.civicloop.app.ui.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.civicloop.app.ui.theme.CivicTeal
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.SecondaryGreen

/**
 * Official CivicLoop Vector Logo
 * Features:
 * - Continuous Infinity Ribbon Cycle
 * - Sprouting Eco Leaf on Upper Right
 * - Recycle Bin Container in Right Loop Center
 * - Floating Ecological Water/Air Particles
 * - Subtle City Skyline Silhouette
 */
@Composable
fun CivicLoopLogo(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = "Official CivicLoop Infinity Logo with Leaf, Recycle Bin and City Skyline"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height

            // 1. Gradients
            val leftLoopGrad = Brush.linearGradient(
                colors = listOf(Color(0xFF0B301E), Color(0xFF145A32), Color(0xFF22C55E)),
                start = Offset(0f, h * 0.7f),
                end = Offset(w * 0.55f, h * 0.2f)
            )

            val rightLoopGrad = Brush.linearGradient(
                colors = listOf(Color(0xFF15803D), Color(0xFF22C55E), Color(0xFF4ADE80)),
                start = Offset(w * 0.45f, h * 0.5f),
                end = Offset(w, h * 0.75f)
            )

            val leafGrad = Brush.linearGradient(
                colors = listOf(Color(0xFF22C55E), Color(0xFF4ADE80), Color(0xFF86EFAC)),
                start = Offset(w * 0.65f, h * 0.4f),
                end = Offset(w * 0.95f, h * 0.1f)
            )

            // 2. City Skyline Silhouette in background
            val cityColor = Color(0xFF0F766E).copy(alpha = 0.2f)
            drawRect(cityColor, Offset(w * 0.35f, h * 0.40f), Size(w * 0.07f, h * 0.22f))
            drawRect(cityColor, Offset(w * 0.43f, h * 0.30f), Size(w * 0.08f, h * 0.32f))
            drawRect(cityColor, Offset(w * 0.52f, h * 0.35f), Size(w * 0.07f, h * 0.27f))
            drawRect(cityColor, Offset(w * 0.60f, h * 0.26f), Size(w * 0.09f, h * 0.36f))

            // 3. Floating Eco Bubbles (Top Left)
            drawCircle(Color(0xFF4ADE80).copy(alpha = 0.85f), radius = w * 0.022f, center = Offset(w * 0.26f, h * 0.24f))
            drawCircle(Color(0xFF22C55E).copy(alpha = 0.90f), radius = w * 0.030f, center = Offset(w * 0.20f, h * 0.30f))
            drawCircle(Color(0xFF86EFAC).copy(alpha = 0.80f), radius = w * 0.016f, center = Offset(w * 0.30f, h * 0.16f))

            // 4. Top Arch Ribbon
            val topArchPath = Path().apply {
                moveTo(w * 0.26f, h * 0.32f)
                cubicTo(w * 0.32f, h * 0.14f, w * 0.50f, h * 0.08f, w * 0.68f, h * 0.14f)
                cubicTo(w * 0.72f, h * 0.16f, w * 0.75f, h * 0.18f, w * 0.78f, h * 0.20f)
                cubicTo(w * 0.74f, h * 0.24f, w * 0.68f, h * 0.25f, w * 0.63f, h * 0.24f)
                cubicTo(w * 0.50f, h * 0.20f, w * 0.38f, h * 0.25f, w * 0.34f, h * 0.36f)
                close()
            }
            drawPath(topArchPath, rightLoopGrad)

            // 5. Left Infinity Loop
            val leftLoopPath = Path().apply {
                moveTo(w * 0.52f, h * 0.54f)
                cubicTo(w * 0.44f, h * 0.44f, w * 0.36f, h * 0.38f, w * 0.26f, h * 0.38f)
                cubicTo(w * 0.12f, h * 0.38f, w * 0.04f, h * 0.50f, w * 0.04f, h * 0.64f)
                cubicTo(w * 0.04f, h * 0.78f, w * 0.14f, h * 0.88f, w * 0.28f, h * 0.88f)
                cubicTo(w * 0.40f, h * 0.88f, w * 0.50f, h * 0.78f, w * 0.58f, h * 0.66f)
                lineTo(w * 0.66f, h * 0.56f)
                cubicTo(w * 0.74f, h * 0.46f, w * 0.82f, h * 0.42f, w * 0.90f, h * 0.44f)
                cubicTo(w * 0.88f, h * 0.36f, w * 0.80f, h * 0.34f, w * 0.72f, h * 0.38f)
                cubicTo(w * 0.64f, h * 0.44f, w * 0.58f, h * 0.50f, w * 0.52f, h * 0.54f)
                close()
            }
            drawPath(leftLoopPath, leftLoopGrad)

            // Left Loop Hollow Center
            val leftCenterPath = Path().apply {
                moveTo(w * 0.27f, h * 0.48f)
                cubicTo(w * 0.18f, h * 0.48f, w * 0.13f, h * 0.55f, w * 0.13f, h * 0.64f)
                cubicTo(w * 0.13f, h * 0.73f, w * 0.18f, h * 0.78f, w * 0.27f, h * 0.78f)
                cubicTo(w * 0.35f, h * 0.78f, w * 0.41f, h * 0.72f, w * 0.46f, h * 0.64f)
                cubicTo(w * 0.41f, h * 0.55f, w * 0.35f, h * 0.48f, w * 0.27f, h * 0.48f)
                close()
            }
            drawPath(leftCenterPath, Color.White)

            // 6. Right Loop Sweep
            val rightLoopPath = Path().apply {
                moveTo(w * 0.52f, h * 0.54f)
                cubicTo(w * 0.60f, h * 0.64f, w * 0.68f, h * 0.74f, w * 0.80f, h * 0.74f)
                cubicTo(w * 0.92f, h * 0.74f, w * 1.00f, h * 0.62f, w * 1.00f, h * 0.50f)
                cubicTo(w * 1.00f, h * 0.42f, w * 0.94f, h * 0.34f, w * 0.86f, h * 0.32f)
                cubicTo(w * 0.88f, h * 0.38f, w * 0.86f, h * 0.44f, w * 0.82f, h * 0.48f)
                cubicTo(w * 0.78f, h * 0.52f, w * 0.72f, h * 0.56f, w * 0.66f, h * 0.56f)
                lineTo(w * 0.58f, h * 0.58f)
                close()
            }
            drawPath(rightLoopPath, rightLoopGrad)

            // 7. Sprouting Leaf on Upper Right
            // Stem
            val stemPath = Path().apply {
                moveTo(w * 0.76f, h * 0.42f)
                quadraticBezierTo(w * 0.82f, h * 0.32f, w * 0.92f, h * 0.24f)
            }
            drawPath(stemPath, Color(0xFF15803D), style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

            // Leaf Blade
            val leafPath = Path().apply {
                moveTo(w * 0.82f, h * 0.31f)
                cubicTo(w * 0.80f, h * 0.18f, w * 0.92f, h * 0.11f, w * 1.00f, h * 0.10f)
                cubicTo(w * 1.01f, h * 0.21f, w * 0.95f, h * 0.31f, w * 0.85f, h * 0.34f)
                close()
            }
            drawPath(leafPath, leafGrad)

            // Leaf Vein
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(w * 0.83f, h * 0.32f),
                end = Offset(w * 0.98f, h * 0.13f),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 8. Recycle Bin in Right Loop Center
            val binBody = Path().apply {
                moveTo(w * 0.72f, h * 0.52f)
                lineTo(w * 0.74f, h * 0.68f)
                cubicTo(w * 0.74f, h * 0.70f, w * 0.76f, h * 0.71f, w * 0.78f, h * 0.71f)
                lineTo(w * 0.84f, h * 0.71f)
                cubicTo(w * 0.86f, h * 0.71f, w * 0.88f, h * 0.70f, w * 0.88f, h * 0.68f)
                lineTo(w * 0.90f, h * 0.52f)
                close()
            }
            drawPath(binBody, Brush.verticalGradient(listOf(Color(0xFF15803D), Color(0xFF22C55E))))

            // Bin Lid
            drawRoundRect(
                color = Color(0xFF0F766E),
                topLeft = Offset(w * 0.71f, h * 0.49f),
                size = Size(w * 0.20f, h * 0.024f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF0F766E),
                topLeft = Offset(w * 0.77f, h * 0.475f),
                size = Size(w * 0.08f, h * 0.018f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.dp.toPx())
            )
        }
    }
}
