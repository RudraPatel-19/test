package org.civicloop.app.ui.classify.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.SecondaryGreen
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary
import org.civicloop.app.ui.theme.WarningAmber

data class DisposalStyle(
    val title: String,
    val icon: ImageVector,
    val tintColor: Color,
    val backgroundColor: Color,
    val borderColor: Color
)

@Composable
fun getDisposalStyle(disposalType: String): DisposalStyle {
    return when (disposalType.lowercase()) {
        "recyclable" -> DisposalStyle(
            title = "Recyclable Stream",
            icon = Icons.Outlined.Recycling,
            tintColor = PrimaryGreen,
            backgroundColor = Color(0xFFE8F8EE),
            borderColor = Color(0xFFC7E7D2)
        )
        "organic" -> DisposalStyle(
            title = "Organic / Compostable",
            icon = Icons.Outlined.Park,
            tintColor = Color(0xFF0F766E),
            backgroundColor = Color(0xFFE6F4F1),
            borderColor = Color(0xFFBBE5DE)
        )
        "e_waste" -> DisposalStyle(
            title = "E-Waste Depot",
            icon = Icons.Outlined.ElectricBolt,
            tintColor = Color(0xFFD97706),
            backgroundColor = Color(0xFFFEF3C7),
            borderColor = Color(0xFFFDE68A)
        )
        "hazardous" -> DisposalStyle(
            title = "Hazardous Waste",
            icon = Icons.Outlined.Warning,
            tintColor = Color(0xFFDC2626),
            backgroundColor = Color(0xFFFEE2E2),
            borderColor = Color(0xFFFECACA)
        )
        "sanitary" -> DisposalStyle(
            title = "Sanitary Waste",
            icon = Icons.Outlined.Info,
            tintColor = WarningAmber,
            backgroundColor = Color(0xFFFEF3C7),
            borderColor = Color(0xFFFDE68A)
        )
        "general" -> DisposalStyle(
            title = "General Municipal Waste",
            icon = Icons.Outlined.Delete,
            tintColor = TextSecondary,
            backgroundColor = Color(0xFFF1F5F2),
            borderColor = Color(0xFFE2ECE6)
        )
        else -> DisposalStyle(
            title = "Disposal Guidance",
            icon = Icons.Outlined.HelpOutline,
            tintColor = TextSecondary,
            backgroundColor = Color(0xFFF1F5F2),
            borderColor = Color(0xFFE2ECE6)
        )
    }
}

/**
 * Reusable Disposal Recommendation Card conforming to CivicLoop design tokens
 */
@Composable
fun DisposalRecommendationCard(
    disposalType: String,
    instruction: String,
    modifier: Modifier = Modifier
) {
    val style = getDisposalStyle(disposalType)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(style.backgroundColor)
            .border(1.dp, style.borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.tintColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = "Recommended Disposal",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = style.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = style.tintColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = instruction,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Normal,
                color = TextPrimary
            )
        }
    }
}
