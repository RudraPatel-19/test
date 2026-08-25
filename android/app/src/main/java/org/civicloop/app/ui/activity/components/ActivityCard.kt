package org.civicloop.app.ui.activity.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.civicloop.app.ui.activity.ActivityType
import org.civicloop.app.ui.activity.ActivityUiItem
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.SecondaryGreen
import org.civicloop.app.ui.theme.SurfaceLight
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityCard(
    activity: ActivityUiItem,
    onClick: (ActivityUiItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, iconBg, iconTint) = when (activity.type) {
        ActivityType.REPORT -> {
            if (activity.status.equals("RESOLVED", ignoreCase = true)) {
                Triple(Icons.Outlined.CheckCircle, Color(0xFFE8F8EE), PrimaryGreen)
            } else {
                Triple(Icons.Outlined.LocationOn, Color(0xFFEAF5EE), PrimaryGreen)
            }
        }
        ActivityType.CLASSIFICATION -> Triple(Icons.Outlined.CameraAlt, Color(0xFFEBF4EF), SecondaryGreen)
        ActivityType.COLLECTION -> Triple(Icons.Outlined.LocalShipping, Color(0xFFF0F7F2), Color(0xFF1B5E20))
        ActivityType.REWARD -> Triple(Icons.Outlined.Eco, Color(0xFFE8F8EE), PrimaryGreen)
    }

    val (statusLabel, statusBg, statusText) = formatStatusBadge(activity.status, activity.syncStatus)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(activity) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = BorderStroke(1.dp, Color(0xFFE2EFE4)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = activity.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(activity.category.replace('_', ' ').capitalizeWords())
                                append(" · ")
                                append(formatActivityTimestamp(activity.timestamp))
                            },
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (activity.pointsEarned > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFE8F5E9))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+${activity.pointsEarned} pts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                    }
                }
            }

            if (!activity.description.isNullOrBlank() || !activity.address.isNullOrBlank()) {
                val detailText = activity.description ?: activity.address ?: ""
                Text(
                    text = detailText,
                    fontSize = 13.sp,
                    color = Color(0xFF4B5563),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(start = 54.dp)
                )
            }

            // Bottom bar: Status badge, Sync indicator, navigation chevron
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 54.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Status Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusText
                        )
                    }

                    // Sync Status indicator if not standard synced
                    if (activity.syncStatus == "PENDING" || activity.syncStatus == "SYNCING") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFF3E0))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Sync,
                                    contentDescription = "Pending Sync",
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = if (activity.syncStatus == "SYNCING") "Syncing..." else "Queued",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }
                    } else if (activity.syncStatus == "FAILED") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFEBEE))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = "Sync failed",
                                    tint = Color(0xFFC62828),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Sync Failed",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }

                // Chevron icon indicating clickability
                Icon(
                    imageVector = Icons.Outlined.ArrowForwardIos,
                    contentDescription = "View Details",
                    tint = TextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

private fun formatStatusBadge(status: String, syncStatus: String): Triple<String, Color, Color> {
    if (syncStatus == "PENDING" || syncStatus == "SYNCING") {
        return Triple("Pending Sync", Color(0xFFFFF8E1), Color(0xFFB78103))
    }

    return when (status.uppercase()) {
        "RESOLVED", "COLLECTED", "COMPLETED" -> Triple(
            status.capitalizeWords(),
            Color(0xFFE8F8EE),
            PrimaryGreen
        )
        "DISPATCHED", "ASSIGNED", "IN_PROGRESS", "ACCEPTED" -> Triple(
            status.replace('_', ' ').capitalizeWords(),
            Color(0xFFE0F2FE),
            Color(0xFF0369A1)
        )
        "REQUESTED", "SUBMITTED" -> Triple(
            status.capitalizeWords(),
            Color(0xFFF3F4F6),
            Color(0xFF4B5563)
        )
        "RESCHEDULE_REQUESTED" -> Triple(
            "Rescheduled",
            Color(0xFFF3E8FF),
            Color(0xFF7E22CE)
        )
        "CANCELLED", "REJECTED" -> Triple(
            status.capitalizeWords(),
            Color(0xFFFEE2E2),
            Color(0xFF991B1B)
        )
        else -> Triple(
            status.replace('_', ' ').capitalizeWords(),
            Color(0xFFF3F4F6),
            Color(0xFF4B5563)
        )
    }
}

private fun formatActivityTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val oneMinute = 60 * 1000L
    val oneHour = 60 * oneMinute
    val oneDay = 24 * oneHour

    return when {
        diff < oneMinute -> "Just now"
        diff < oneHour -> "${diff / oneMinute}m ago"
        diff < oneDay -> "${diff / oneHour}h ago"
        diff < 2 * oneDay -> "Yesterday"
        else -> {
            val format = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            format.format(Date(timestamp))
        }
    }
}

private fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }
