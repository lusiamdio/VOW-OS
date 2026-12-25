package com.example.ui.personal

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.network.BarcodeLookupResult
import com.example.data.network.BarcodeLookupSource
import com.example.data.network.OpenFoodFactsClient
import com.example.model.FoodItem
import com.example.model.MealCategory
import com.example.ui.theme.VowTheme
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.Executors

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun BarcodeScannerScreen(
    onFoodScanned: (FoodItem) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var manualBarcodeInput by remember { mutableStateOf("") }
    var isLookingUp by remember { mutableStateOf(false) }
    var lookupResult by remember { mutableStateOf<BarcodeLookupResult?>(null) }

    // Editable macro preview state
    var editName by remember { mutableStateOf("") }
    var editCalories by remember { mutableStateOf("") }
    var editProtein by remember { mutableStateOf("") }
    var editCarbs by remember { mutableStateOf("") }
    var editFat by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf(MealCategory.Snacks) }

    fun applyLookupResult(result: BarcodeLookupResult) {
        lookupResult = result
        editName = result.item.name
        editCalories = result.item.calories.toString()
        editProtein = result.item.protein.toString()
        editCarbs = result.item.carbs.toString()
        editFat = result.item.fat.toString()
        editCategory = result.item.category
    }

    fun triggerLookup(rawCode: String) {
        val code = rawCode.trim()
        if (code.isBlank() || isLookingUp) return
        scannedCode = code
        isLookingUp = true
        scope.launch {
            val result = OpenFoodFactsClient.lookup(code)
            applyLookupResult(result)
            isLookingUp = false
        }
    }

    fun resetScan() {
        scannedCode = null
        lookupResult = null
        isLookingUp = false
    }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCamera = granted
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color(0xFF34D399),
        unfocusedBorderColor = Color(0xFF475569),
        focusedLabelColor = Color(0xFF34D399),
        unfocusedLabelColor = Color(0xFF94A3B8),
        cursorColor = Color(0xFF34D399)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1120))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("barcode_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column {
                    Text("Scan Nutrition Barcode", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Powered by Open Food Facts", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                }
            }
            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = Color(0xFF34D399))
        }

        Spacer(Modifier.height(10.dp))

        // Camera preview viewport (shrinks when editing result so form fits comfortably)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (lookupResult == null) Modifier.weight(1f)
                    else Modifier.height(140.dp)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF111827))
                .border(2.dp, Color(0xFF34D399).copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (hasCamera) {
                val scanner = remember { BarcodeScanning.getClient() }
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val providerFuture = ProcessCameraProvider.getInstance(ctx)
                        providerFuture.addListener({
                            runCatching {
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null && scannedCode == null && !isLookingUp) {
                                        val inputImage = InputImage.fromMediaImage(
                                            mediaImage,
                                            imageProxy.imageInfo.rotationDegrees
                                        )
                                        scanner.process(inputImage)
                                            .addOnSuccessListener { barcodes ->
                                                val raw = barcodes.firstOrNull()?.rawValue
                                                if (!raw.isNullOrBlank()) {
                                                    triggerLookup(raw)
                                                }
                                            }
                                            .addOnCompleteListener { imageProxy.close() }
                                    } else {
                                        imageProxy.close()
                                    }
                                }
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    analysis
                                )
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .size(width = 220.dp, height = 108.dp)
                        .border(2.dp, Color(0xFF34D399), RoundedCornerShape(16.dp))
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Allow camera to scan barcodes live", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.testTag("grant_camera_barcode_btn")
                    ) {
                        Text("Allow Camera")
                    }
                }
            }

            if (isLookingUp) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF34D399))
                        Spacer(Modifier.height(10.dp))
                        Text("Looking up $scannedCode…", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (lookupResult != null) {
            val result = lookupResult!!
            val sourceColor = when (result.source) {
                BarcodeLookupSource.OPEN_FOOD_FACTS -> Color(0xFF34D399)
                BarcodeLookupSource.LOCAL_CATALOG -> Color(0xFF38BDF8)
                BarcodeLookupSource.MANUAL_FALLBACK -> Color(0xFFFBBF24)
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1F2937),
                border = BorderStroke(1.dp, sourceColor.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Barcode: ${result.barcode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = sourceColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                "${result.source.label} • ${result.servingLabel}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = sourceColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Food name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("barcode_edit_name")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editCalories,
                            onValueChange = { editCalories = it.filter(Char::isDigit).take(4) },
                            label = { Text("kcal") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f).testTag("barcode_edit_calories")
                        )
                        OutlinedTextField(
                            value = editProtein,
                            onValueChange = { editProtein = it.filter(Char::isDigit).take(3) },
                            label = { Text("Protein g") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editCarbs,
                            onValueChange = { editCarbs = it.filter(Char::isDigit).take(3) },
                            label = { Text("Carbs g") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editFat,
                            onValueChange = { editFat = it.filter(Char::isDigit).take(3) },
                            label = { Text("Fat g") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MealCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = editCategory == cat,
                                onClick = { editCategory = cat },
                                label = { Text(cat.name, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val finalItem = FoodItem(
                                    id = UUID.randomUUID().toString(),
                                    category = editCategory,
                                    name = editName.trim().ifBlank { result.item.name },
                                    calories = editCalories.toIntOrNull()?.coerceIn(0, 5000) ?: result.item.calories,
                                    protein = editProtein.toIntOrNull()?.coerceIn(0, 500) ?: result.item.protein,
                                    carbs = editCarbs.toIntOrNull()?.coerceIn(0, 500) ?: result.item.carbs,
                                    fat = editFat.toIntOrNull()?.coerceIn(0, 500) ?: result.item.fat
                                )
                                onFoodScanned(finalItem)
                            },
                            modifier = Modifier.weight(1f).testTag("barcode_log_food_btn")
                        ) {
                            Text("Log Food")
                        }
                        OutlinedButton(
                            onClick = { resetScan() },
                            modifier = Modifier.weight(1f).testTag("barcode_scan_again_btn")
                        ) {
                            Text("Scan Again", color = Color.White)
                        }
                    }
                }
            }
        } else {
            // Manual barcode lookup bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = manualBarcodeInput,
                    onValueChange = { manualBarcodeInput = it.filter(Char::isDigit).take(14) },
                    label = { Text("Enter UPC / EAN barcode") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f).testTag("barcode_manual_input")
                )
                Button(
                    onClick = { triggerLookup(manualBarcodeInput) },
                    enabled = manualBarcodeInput.length >= 6 && !isLookingUp,
                    modifier = Modifier.height(52.dp).testTag("barcode_manual_lookup_btn")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Lookup barcode")
                    Spacer(Modifier.width(4.dp))
                    Text("Find")
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("Or tap a quick UPC preset:", style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OpenFoodFactsClient.quickPresets.take(2).forEach { (upc, sample) ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                applyLookupResult(
                                    BarcodeLookupResult(
                                        barcode = upc,
                                        item = sample.copy(id = UUID.randomUUID().toString()),
                                        source = BarcodeLookupSource.LOCAL_CATALOG,
                                        servingLabel = "1 serving"
                                    )
                                )
                            },
                        color = Color(0xFF1F2937),
                        border = BorderStroke(1.dp, VowTheme.colors.border.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(sample.name, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Text("${sample.calories} kcal • Edit before log", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                        }
                    }
                }
            }
        }
    }
}
