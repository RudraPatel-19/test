package org.civicloop.app.ui.classify.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary

data class WasteCategoryOption(
    val category: String,
    val label: String,
    val example: String,
    val icon: ImageVector,
    val color: Color
)

val wasteCategoryOptions = listOf(
    WasteCategoryOption("plastic", "Plastic", "Bottles, containers, bags, packaging", Icons.Outlined.Recycling, PrimaryGreen),
    WasteCategoryOption("paper", "Paper & Cardboard", "Boxes, newspapers, office paper", Icons.Outlined.Recycling, PrimaryGreen),
    WasteCategoryOption("glass", "Glass", "Bottles, jars, glassware", Icons.Outlined.Recycling, PrimaryGreen),
    WasteCategoryOption("metal", "Metal", "Aluminum cans, tins, scrap", Icons.Outlined.Recycling, PrimaryGreen),
    WasteCategoryOption("organic", "Organic / Food Waste", "Fruit peels, food leftovers, yard clippings", Icons.Outlined.Park, Color(0xFF0F766E)),
    WasteCategoryOption("e_waste", "E-Waste / Electronics", "Batteries, chargers, appliances, wires", Icons.Outlined.ElectricBolt, Color(0xFFD97706)),
    WasteCategoryOption("hazardous", "Hazardous Waste", "Paint, chemicals, batteries, motor oil", Icons.Outlined.Warning, Color(0xFFDC2626)),
    WasteCategoryOption("sanitary", "Sanitary Waste", "Diapers, hygiene items, wipes", Icons.Outlined.Info, Color(0xFFD97706)),
    WasteCategoryOption("general", "General Waste", "Non-recyclable mixed municipal waste", Icons.Outlined.Delete, TextSecondary)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualCategoryPickerDialog(
    onDismiss: () -> Unit,
    onCategorySelected: (category: String, item: String) -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Select Category",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Choose the matching waste type manually",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close dialog",
                            tint = TextSecondary
                        )
                    }
                }

                // Category List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(wasteCategoryOptions) { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF7F9F7))
                                .border(1.dp, Color(0xFFE2ECE6), RoundedCornerShape(14.dp))
                                .clickable {
                                    onCategorySelected(option.category, option.label)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(option.color.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = null,
                                    tint = option.color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = option.example,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
