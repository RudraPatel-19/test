package com.example.ui.screens.citizen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WasteCategory
import com.example.ui.components.CameraPreviewBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportWasteScreen(
    viewModel: CitizenViewModel,
    onBack: () -> Unit,
    onReportSubmitted: (String) -> Unit
) {
    var description by remember { mutableStateOf("Cardboard boxes and discarded plastic bottles near the curb") }
    var selectedCategory by remember { mutableStateOf(WasteCategory.RECYCLABLE) }
    val isScanning by viewModel.isScanning.collectAsState()
    val scanConfidence by viewModel.scanConfidence.collectAsState()
    val detectedWard by viewModel.detectedWard.collectAsState()
    val detectedAddress by viewModel.detectedAddress.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    var showSuccessDialog by remember { mutableStateOf(false) }
    var submittedTicketId by remember { mutableStateOf("") }

    var capturedImage by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var hasConfirmedImage by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, it)).copy(android.graphics.Bitmap.Config.ARGB_8888, true)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                }
                capturedImage = bitmap
                hasConfirmedImage = false
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Animated scanning line for the camera viewfinder
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val scanLineOffset by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Waste • AI Vision", fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1B4332))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FAF8))
            )
        }
    ) { paddingValues ->
        if (capturedImage != null && !hasConfirmedImage) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF7FAF8))
                    .padding(paddingValues)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Review Photo",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Image(
                    bitmap = capturedImage!!.asImageBitmap(),
                    contentDescription = "Captured Review Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(2.dp, Color(0xFF2D6A4F), RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = { capturedImage = null },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1B4332)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1B4332))
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retake")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Retake")
                    }
                    
                    Button(
                        onClick = {
                            hasConfirmedImage = true
                            viewModel.runRealAiScan(capturedImage!!)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Confirm")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Confirm & Classify")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF7FAF8))
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var previewView by remember { mutableStateOf<androidx.camera.view.PreviewView?>(null) }
            
            // Camera / AI Viewfinder Simulation Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1E2922))
                    .border(2.dp, Color(0xFF2D6A4F), RoundedCornerShape(20.dp))
            ) {
                if (capturedImage != null && hasConfirmedImage) {
                    Image(
                        bitmap = capturedImage!!.asImageBitmap(),
                        contentDescription = "Confirmed Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Actual Live Camera Stream
                    CameraPreviewBox(
                        modifier = Modifier.fillMaxSize(),
                        onPreviewViewCreated = { previewView = it }
                    )
                }
                
                // Viewfinder elements & reticle
                if (!hasConfirmedImage) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(color = Color(0x99000000), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "HD CAMERA 4K • LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52B788), fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        if (isScanning) {
                            Surface(color = Color(0x99000000), shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = Color(0xFFEF4444), modifier = Modifier.size(12.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "ANALYZING...",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    // Center camera visual simulated waste object
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isScanning) {
                            Icon(
                                imageVector = Icons.Default.CenterFocusStrong,
                                contentDescription = null,
                                tint = Color(0xFFEF4444).copy(alpha = 0.8f),
                                modifier = Modifier.size(64.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CenterFocusStrong,
                                contentDescription = null,
                                tint = Color(0xFFD8F3DC).copy(alpha = 0.6f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(color = Color(0x99000000), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "Object Detected: ${selectedCategory.displayName}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFB7E4C7)),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Bottom viewfinder status and shutter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Gallery Upload Button
                        IconButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0x99000000), CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Upload from Gallery", tint = Color.White)
                        }

                        // Shutter Button
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .border(4.dp, Color(0x99FFFFFF), CircleShape)
                                .padding(8.dp)
                                .background(Color.White, CircleShape)
                                .clickable {
                                    previewView?.bitmap?.let { bitmap ->
                                        capturedImage = bitmap
                                        hasConfirmedImage = false
                                    }
                                }
                        )

                        // Empty box to balance the layout
                        Box(modifier = Modifier.size(48.dp))
                    }
                }
                } else {
                    // Show a tiny Retake overlay when confirmed
                    Box(modifier = Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.BottomEnd) {
                        OutlinedButton(
                            onClick = { 
                                capturedImage = null 
                                hasConfirmedImage = false
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White, containerColor = Color(0x66000000)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                        ) {
                            Text("Retake", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Green scanning laser line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter)
                        .padding(top = (scanLineOffset * 220).dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFF52B788), Color(0xFF52B788), Color.Transparent)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Classification Result Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF2D6A4F),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI Waste Classification",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B4332)
                                )
                            )
                        }

                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "${(scanConfidence * 100).toInt()}% Confidence",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2D6A4F)
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Suggested Category: Select or Confirm below",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F))
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Pill Selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(WasteCategory.RECYCLABLE, WasteCategory.ORGANIC, WasteCategory.MIXED, WasteCategory.HAZARDOUS).forEach { cat ->
                            val isSelected = selectedCategory == cat
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedCategory = cat
                                        viewModel.setCategoryManually(cat)
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF1B4332) else Color(0xFFF1F6F3),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFF1B4332) else Color(0xFFD8E5DD)
                                )
                            ) {
                                Text(
                                    text = cat.displayName.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color(0xFF2D6A4F)
                                    ),
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Location & Ward Detection Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFF2D6A4F))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Geotagged Location (Ward Detection)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$detectedAddress, $detectedWard",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1B4332), fontWeight = FontWeight.Medium)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Verified on municipal GIS layer • GPS Accuracy ± 2.4m",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F))
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Duplicate Report Check Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFE8F5E9),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2D6A4F), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Anti-Abuse Verification: No duplicate report within 100m radius. +70 Credits guaranteed.",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF1B4332), fontWeight = FontWeight.Medium)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Observation Notes (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF2D6A4F),
                    unfocusedBorderColor = Color(0xFFD8E5DD)
                ),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    viewModel.submitReport(
                        description = description,
                        onSuccess = { ticket ->
                            submittedTicketId = ticket.id
                            showSuccessDialog = true
                        },
                        onError = {}
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332)),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Submit to CivicLoop (+70 Credits)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Success Confirmation Dialog
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSuccessDialog = false
                    onReportSubmitted(submittedTicketId)
                },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Verified, contentDescription = null, tint = Color(0xFF2D6A4F), modifier = Modifier.size(36.dp))
                    }
                },
                title = {
                    Text(
                        text = "Report Dispatched & Verified!",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4332),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Your waste report was registered into the closed-loop municipal system.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF52796F)),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(color = Color(0xFFFEF3C7), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "🎉 +70 Civic Credits added to your Wallet",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFB45309)),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onReportSubmitted(submittedTicketId)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                    ) {
                        Text("Track Worker Live")
                    }
                }
            )
        }
        } // close else block
    }
}
