package org.civicloop.app.ui.classify

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import org.civicloop.app.ui.classify.components.CameraCaptureView
import org.civicloop.app.ui.classify.components.CameraPermissionRationaleDialog
import org.civicloop.app.ui.classify.components.ClassificationResultCard
import org.civicloop.app.ui.classify.components.ImagePickerCard
import org.civicloop.app.ui.classify.components.ManualCategoryPickerDialog
import org.civicloop.app.ui.classify.components.RecentClassificationItem
import org.civicloop.app.ui.theme.BackgroundLight
import org.civicloop.app.ui.theme.CardBackground
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

/**
 * Helper to copy Uri stream to a local temporary file for processing
 */
fun uriToFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri) ?: return null
        val tempFile = File(context.cacheDir, "selected_waste_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(tempFile)
        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        tempFile
    } catch (e: Exception) {
        null
    }
}

@Composable
fun ClassifyWasteScreen(
    viewModel: ClassifyWasteViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToExplore: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 1. Photo Picker Launcher (Android Photo Picker)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val file = uriToFile(context, uri)
            viewModel.onImageSelected(uri, file)
        }
    }

    // 2. Camera Permission Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.startCamera()
        } else {
            viewModel.setCameraPermissionDenied(true)
        }
    }

    val launchCameraFlow = {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            viewModel.startCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Full-screen Camera View if active
    if (state.isCameraActive) {
        CameraCaptureView(
            onImageCaptured = { file ->
                viewModel.onImageCaptured(file)
            },
            onCloseCamera = {
                viewModel.closeCamera()
            },
            onError = { errMsg ->
                scope.launch { snackbarHostState.showSnackbar(errMsg) }
                viewModel.closeCamera()
            }
        )
        return
    }

    // Dialogs
    if (state.isCameraPermissionDenied) {
        CameraPermissionRationaleDialog(
            onRequestPermission = {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onDismiss = {
                viewModel.setCameraPermissionDenied(false)
            }
        )
    }

    if (state.showManualCategoryPicker) {
        ManualCategoryPickerDialog(
            onDismiss = { viewModel.hideManualPicker() },
            onCategorySelected = { category, item ->
                viewModel.selectManualCategory(category, item)
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight),
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header: Top Bar with Back Button & Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2ECE6), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Back to home",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "Classify Waste",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Take a photo or upload an image to identify waste",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Main Interactive Stage (State-Driven Animation)
            item {
                AnimatedContent(
                    targetState = state.classificationState,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ClassificationStateTransition"
                ) { targetState ->
                    when (targetState) {
                        is ClassificationUiState.Idle,
                        is ClassificationUiState.SelectingImage -> {
                            ImagePickerCard(
                                selectedImageFile = state.selectedImageFile,
                                selectedImageUri = state.selectedImageUri,
                                onTakePhotoClick = launchCameraFlow,
                                onUploadImageClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onRemoveImageClick = { viewModel.onRemoveImage() },
                                onClassifyClick = { viewModel.classifyImage() }
                            )
                        }

                        is ClassificationUiState.Analyzing -> {
                            // Analyzing state card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CardBackground)
                                    .border(1.dp, Color(0xFFD9EADB), RoundedCornerShape(20.dp))
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = PrimaryGreen,
                                        modifier = Modifier.size(48.dp),
                                        strokeWidth = 4.dp
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Analyzing your waste...",
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = state.analysisStep,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = PrimaryGreen
                                        )
                                    }
                                }
                            }
                        }

                        is ClassificationUiState.Success -> {
                            ClassificationResultCard(
                                classification = targetState.result,
                                imageFile = state.selectedImageFile,
                                onFindCollectionPointClick = { category ->
                                    onNavigateToExplore(category)
                                },
                                onClassifyAnotherClick = { viewModel.classifyAnother() },
                                onChooseManuallyClick = { viewModel.showManualPicker() }
                            )
                        }

                        is ClassificationUiState.Error -> {
                            // Error Handling Card (Offline / Server / Invalid)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CardBackground)
                                    .border(1.dp, Color(0xFFFEE2E2), RoundedCornerShape(20.dp))
                                    .padding(20.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFEE2E2)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (state.isOffline) Icons.Outlined.CloudOff else Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = Color(0xFFDC2626),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (state.isOffline) "No Internet Connection" else "Classification Error",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = targetState.message,
                                            fontSize = 13.sp,
                                            color = TextSecondary,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            lineHeight = 18.sp
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { viewModel.classifyImage() },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Try Again", fontWeight = FontWeight.Bold)
                                        }

                                        if (state.isOffline) {
                                            OutlinedButton(
                                                onClick = { viewModel.saveImageOffline() },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                                shape = RoundedCornerShape(14.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                                    brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFD9EADB))
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = if (state.isOfflineSaved) Icons.Outlined.Check else Icons.Outlined.Save,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = if (state.isOfflineSaved) PrimaryGreen else TextSecondary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    if (state.isOfflineSaved) "Saved" else "Save Image",
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Classifications Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Recent Classifications",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    if (state.recentClassifications.isNotEmpty()) {
                        Text(
                            text = "${state.recentClassifications.size} items",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (state.recentClassifications.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardBackground)
                            .border(1.dp, Color(0xFFE2ECE6), RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No previous waste classifications yet.\nScan an item to start.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            } else {
                items(state.recentClassifications) { item ->
                    RecentClassificationItem(
                        item = item,
                        onClick = {
                            viewModel.onRemoveImage()
                            // Set direct result preview
                            viewModel.selectManualCategory(item.category, item.item)
                        }
                    )
                }
            }

            // Bottom Spacing
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
