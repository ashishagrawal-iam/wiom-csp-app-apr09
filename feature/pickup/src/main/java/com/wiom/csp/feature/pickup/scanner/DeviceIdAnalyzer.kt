package com.wiom.csp.feature.pickup.scanner

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean

/**
 * CameraX ImageAnalysis.Analyzer that processes frames through ML Kit
 * barcode scanning (primary) and text recognition (fallback).
 */
class DeviceIdAnalyzer(
    private val expectedDeviceId: String,
    private val onMatch: (String) -> Unit,
    private val onDebugText: ((barcodes: String, ocrText: String) -> Unit)? = null,
) : ImageAnalysis.Analyzer {

    private val isProcessing = AtomicBoolean(false)
    private val isMatchFound = AtomicBoolean(false)
    @Volatile private var lastBarcodeText: String = "(none)"

    private val barcodeScanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build(),
    )

    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.Builder().build())

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isMatchFound.get() || !isProcessing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            isProcessing.set(false)
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees,
        )

        // Primary: barcode scanning
        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                val barcodeValues = barcodes.mapNotNull { it.rawValue }
                val match = barcodes.firstOrNull { barcode ->
                    barcode.rawValue?.let { DeviceIdNormalizer.matches(it, expectedDeviceId) } == true
                }
                if (match != null) {
                    isMatchFound.set(true)
                    Timber.d("Barcode match: ${match.rawValue}")
                    onMatch(match.rawValue!!)
                    imageProxy.close()
                    isProcessing.set(false)
                } else {
                    lastBarcodeText = barcodeValues.joinToString(", ").ifEmpty { "(none)" }
                    // Fallback: text recognition
                    tryTextRecognition(inputImage, imageProxy)
                }
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Barcode scanning failed, falling back to OCR")
                tryTextRecognition(inputImage, imageProxy)
            }
    }

    private fun tryTextRecognition(inputImage: InputImage, imageProxy: ImageProxy) {
        textRecognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                if (!isMatchFound.get() && visionText.text.isNotBlank()) {
                    Timber.d("OCR text: ${visionText.text.take(100)}")

                    // Check full text
                    if (DeviceIdNormalizer.matches(visionText.text, expectedDeviceId)) {
                        isMatchFound.set(true)
                        onMatch(visionText.text)
                        return@addOnSuccessListener
                    }

                    // Check individual text blocks
                    val blockMatch = visionText.textBlocks.firstOrNull { block ->
                        DeviceIdNormalizer.matches(block.text, expectedDeviceId)
                    }
                    if (blockMatch != null) {
                        isMatchFound.set(true)
                        onMatch(blockMatch.text)
                        return@addOnSuccessListener
                    }

                    // Check individual lines
                    for (block in visionText.textBlocks) {
                        for (line in block.lines) {
                            if (DeviceIdNormalizer.matches(line.text, expectedDeviceId)) {
                                isMatchFound.set(true)
                                onMatch(line.text)
                                return@addOnSuccessListener
                            }
                        }
                    }

                    // No match — report what was read for debugging
                    onDebugText?.invoke(lastBarcodeText, visionText.text.take(200))
                }
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Text recognition failed")
            }
            .addOnCompleteListener {
                imageProxy.close()
                isProcessing.set(false)
            }
    }

    fun close() {
        barcodeScanner.close()
        textRecognizer.close()
    }
}
