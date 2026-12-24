package com.vitasync.health.ui.scanner

import android.annotation.SuppressLint
import android.content.Context
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.vitasync.health.data.food.BrazilianFoodCatalog
import com.vitasync.health.data.food.NutritionLabelParser
import com.vitasync.health.data.food.ScannedFood
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

enum class CameraScanMode(val title: String, val hint: String) {
    BARCODE(
        title = "Código de Barras",
        hint = "Aponte a câmera para o código de barras da embalagem"
    ),
    FOOD_AI_OCR(
        title = "Alimento / Rótulo",
        hint = "Fotografe um alimento ou a tabela nutricional do rótulo"
    )
}

@Composable
fun FoodCameraView(
    mode: CameraScanMode,
    isProcessing: Boolean,
    onBarcodeDetected: (String) -> Unit,
    onFoodAnalyzed: (ScannedFood?, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var torchEnabled by remember { mutableStateOf(false) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var captureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var capturingPhoto by remember { mutableStateOf(false) }
    val barcodeBusy = remember { AtomicBoolean(false) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_QR_CODE
            )
            .build()
        BarcodeScanning.getClient(options)
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            barcodeScanner.close()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                }
            },
            update = { previewView ->
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val imageCapture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()
                        captureRef = imageCapture

                        val useCases = mutableListOf<androidx.camera.core.UseCase>(preview, imageCapture)

                        if (mode == CameraScanMode.BARCODE) {
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                            analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                processBarcodeFrame(
                                    imageProxy = imageProxy,
                                    scanner = barcodeScanner,
                                    busyFlag = barcodeBusy,
                                    isProcessing = isProcessing,
                                    onFound = { code ->
                                        ContextCompat.getMainExecutor(context).execute {
                                            onBarcodeDetected(code)
                                        }
                                    }
                                )
                            }
                            useCases.add(analysis)
                        }

                        cameraProvider.unbindAll()
                        cameraRef = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            *useCases.toTypedArray()
                        )
                        cameraRef?.cameraControl?.enableTorch(torchEnabled)
                    } catch (_: Exception) {
                        // Câmera indisponível neste dispositivo
                    }
                }, ContextCompat.getMainExecutor(context))
            }
        )

        // Moldura guia de escaneamento
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.76f)
                .height(if (mode == CameraScanMode.BARCODE) 130.dp else 185.dp)
                .border(
                    BorderStroke(2.5.dp, Color(0xFF2DD4BF)),
                    RoundedCornerShape(18.dp)
                )
        )

        // Botão de lanterna no canto superior direito
        IconButton(
            onClick = {
                torchEnabled = !torchEnabled
                cameraRef?.cameraControl?.enableTorch(torchEnabled)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.55f), CircleShape)
        ) {
            Icon(
                imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                contentDescription = "Lanterna",
                tint = Color.White
            )
        }

        // Dica e botão de captura para modo Foto / Rótulo
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = mode.hint,
                color = Color.White,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
            if (mode == CameraScanMode.FOOD_AI_OCR) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val capture = captureRef ?: return@Button
                        if (capturingPhoto || isProcessing) return@Button
                        capturingPhoto = true
                        captureAndAnalyzeFood(
                            context = context,
                            imageCapture = capture,
                            executor = cameraExecutor,
                            onComplete = { food, message ->
                                ContextCompat.getMainExecutor(context).execute {
                                    capturingPhoto = false
                                    onFoodAnalyzed(food, message)
                                }
                            }
                        )
                    },
                    enabled = !capturingPhoto && !isProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0D9488),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (capturingPhoto) "Analisando..." else "Escanear Foto / Rótulo",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (isProcessing || capturingPhoto) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                color = Color.Black.copy(alpha = 0.72f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color(0xFF2DD4BF),
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = "Buscando nutrientes...",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@SuppressLint("UnsafeOptInUsageError")
private fun processBarcodeFrame(
    imageProxy: ImageProxy,
    scanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    busyFlag: AtomicBoolean,
    isProcessing: Boolean,
    onFound: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null || isProcessing || !busyFlag.compareAndSet(false, true)) {
        imageProxy.close()
        return
    }

    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    scanner.process(inputImage)
        .addOnSuccessListener { barcodes ->
            val code = barcodes.firstNotNullOfOrNull { it.rawValue?.trim()?.takeIf { v -> v.length >= 6 } }
            if (code != null) {
                onFound(code)
            }
        }
        .addOnCompleteListener {
            imageProxy.close()
            busyFlag.set(false)
        }
}

@SuppressLint("UnsafeOptInUsageError")
private fun captureAndAnalyzeFood(
    context: Context,
    imageCapture: ImageCapture,
    executor: java.util.concurrent.Executor,
    onComplete: (ScannedFood?, String) -> Unit
) {
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                val mediaImage = imageProxy.image
                if (mediaImage == null) {
                    imageProxy.close()
                    onComplete(null, "Não foi possível capturar a imagem.")
                    return
                }
                val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

                // 1) Tenta OCR de rótulo nutricional primeiro
                textRecognizer.process(inputImage)
                    .addOnSuccessListener { visionText ->
                        val parsed = NutritionLabelParser.parseFromOcrText(visionText.text)
                        if (parsed != null) {
                            textRecognizer.close()
                            imageProxy.close()
                            onComplete(parsed, "Tabela nutricional reconhecida por OCR!")
                        } else {
                            // 2) Fallback: IA local de reconhecimento visual de alimento
                            val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
                            labeler.process(inputImage)
                                .addOnSuccessListener { labels ->
                                    val confidentLabels = labels
                                        .filter { it.confidence >= 0.55f }
                                        .map { it.text }
                                    val matched = BrazilianFoodCatalog.matchImageLabels(confidentLabels)
                                    labeler.close()
                                    textRecognizer.close()
                                    imageProxy.close()
                                    if (matched != null) {
                                        onComplete(
                                            matched.copy(sourceLabel = "IA Visual + Tabela TACO"),
                                            "Alimento identificado: ${matched.name}"
                                        )
                                    } else {
                                        onComplete(
                                            null,
                                            "Não reconheci o alimento ou tabela nutricional. Tente aproximar do rótulo ou buscar pelo nome."
                                        )
                                    }
                                }
                                .addOnFailureListener {
                                    labeler.close()
                                    textRecognizer.close()
                                    imageProxy.close()
                                    onComplete(null, "Erro ao analisar a foto do alimento.")
                                }
                        }
                    }
                    .addOnFailureListener {
                        textRecognizer.close()
                        imageProxy.close()
                        onComplete(null, "Falha na leitura da imagem.")
                    }
            }

            override fun onError(exception: ImageCaptureException) {
                onComplete(null, "Erro ao capturar foto: ${exception.message}")
            }
        }
    )
}
