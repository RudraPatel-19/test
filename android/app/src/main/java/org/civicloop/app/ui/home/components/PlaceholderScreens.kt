package org.civicloop.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.LogOut
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.civicloop.app.ui.theme.BackgroundLight
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.SurfaceLight
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary

@Composable
fun GenericPlaceholderScreen(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onBack: () -> Unit,
    extraContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SurfaceLight)
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEAF5EE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            extraContent?.let {
                Spacer(modifier = Modifier.height(24.dp))
                it()
            }
        }
    }
}

@Composable
fun ReportPlaceholderScreen(onBack: () -> Unit) {
    GenericPlaceholderScreen(
        title = "Report Waste",
        subtitle = "Municipal reporting camera and geo-location workflow will open here in Phase 6.",
        icon = Icons.Outlined.LocationOn,
        onBack = onBack
    )
}

@Composable
fun ClassifyWastePlaceholderScreen(onBack: () -> Unit) {
    GenericPlaceholderScreen(
        title = "Classify Waste",
        subtitle = "AI-assisted on-device waste classification scanner will be integrated here.",
        icon = Icons.Outlined.CameraAlt,
        onBack = onBack
    )
}

@Composable
fun CollectionRequestPlaceholderScreen(onBack: () -> Unit) {
    GenericPlaceholderScreen(
        title = "Request Collection",
        subtitle = "Schedule bulk waste and recyclable collection directly to your doorstep.",
        icon = Icons.Outlined.LocalShipping,
        onBack = onBack
    )
}

@Composable
fun ExplorePlaceholderScreen(onBack: () -> Unit) {
    GenericPlaceholderScreen(
        title = "Explore Waste Infrastructure",
        subtitle = "Discover nearby smart bins, compost hubs, and verified recycling depots.",
        icon = Icons.Outlined.Explore,
        onBack = onBack
    )
}

@Composable
fun ActivityPlaceholderScreen(onBack: () -> Unit) {
    GenericPlaceholderScreen(
        title = "Activity History",
        subtitle = "Detailed logs of all your reports, classified items, and green credit transactions.",
        icon = Icons.Outlined.History,
        onBack = onBack
    )
}

@Composable
fun ProfilePlaceholderScreen(
    userName: String,
    userInitials: String,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    GenericPlaceholderScreen(
        title = userName,
        subtitle = "Local authenticated citizen account. All data stored securely on this device.",
        icon = Icons.Outlined.Person,
        onBack = onBack,
        extraContent = {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
            ) {
                Icon(
                    imageVector = Icons.Outlined.LogOut,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = "Sign Out of Device", fontWeight = FontWeight.Bold)
            }
        }
    )
}
