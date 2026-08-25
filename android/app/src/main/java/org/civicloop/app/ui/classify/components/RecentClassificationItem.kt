package org.civicloop.app.ui.classify.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ElectricBolt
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.civicloop.app.data.waste.models.WasteClassification
import org.civicloop.app.ui.theme.CardBackground
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary

@Composable
fun RecentClassificationItem(
    item: WasteClassification,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryIcon = when (item.category.lowercase()) {
        "organic" -> Icons.Outlined.Park
        "e_waste" -> Icons.Outlined.ElectricBolt
        "hazardous" -> Icons.Outlined.Warning
        "plastic", "paper", "glass", "metal" -> Icons.Outlined.Recycling
        else -> Icons.Outlined.Delete
    }

    val categoryColor = when (item.category.lowercase()) {
        "organic" -> Color(0xFF0F766E)
        "e_waste" -> Color(0xFFD97706)
        "hazardous" -> Color(0xFFDC2626)
        "plastic", "paper", "glass", "metal" -> PrimaryGreen
        else -> TextSecondary
    }

    val categoryBg = when (item.category.lowercase()) {
        "organic" -> Color(0xFFE6F4F1)
        "e_waste" -> Color(0xFFFEF3C7)
        "hazardous" -> Color(0xFFFEE2E2)
        "plastic", "paper", "glass", "metal" -> Color(0xFFE8F8EE)
        else -> Color(0xFFF1F5F2)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .border(1.dp, Color(0xFFD9EADB), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(categoryBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.item,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.disposalType.replaceFirstChar { it.uppercase() },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = categoryColor
                    )
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = item.formattedDate,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = "View details",
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
