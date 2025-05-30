package com.teoryul.levro.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.YuvImage
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.sqrt

@OptIn(ExperimentalGetImage::class)
fun startCamera(
    previewView: PreviewView,
    lifecycleOwner: LifecycleOwner,
    context: Context,
    roiScale: Float,
    onRectCalculated: (RectF) -> Unit,
    onTextFound: (Text) -> Unit,
    onCameraInitialized: (Camera) -> Unit
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

    cameraProviderFuture.addListener({
        val cameraProvider = cameraProviderFuture.get()

        val preview = Preview.Builder().build().also {
            it.surfaceProvider = previewView.surfaceProvider
        }

        val imageAnalyzer = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        imageAnalyzer.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
            val rotationDegrees = imageProxy.imageInfo.rotationDegrees

            val rotatedBitmap = imageProxy.toBitmapCustom().rotate(rotationDegrees)
            val rotatedWidth = rotatedBitmap.width
            val rotatedHeight = rotatedBitmap.height

            val roiWidth = (rotatedWidth * roiScale).toInt()
            val heightScale = 0.05f + 0.075f * sqrt(roiScale)
            val roiHeight = (rotatedHeight * heightScale).toInt()
            val roiLeft = (rotatedWidth - roiWidth) / 2
            val roiTop = (rotatedHeight - roiHeight) / 2

            val roiBitmap = Bitmap.createBitmap(
                rotatedBitmap,
                roiLeft,
                roiTop,
                roiWidth,
                roiHeight
            )

            val inputImage = InputImage.fromBitmap(roiBitmap, 0)

            recognizer.process(inputImage)
                .addOnSuccessListener { text ->
                    onTextFound(text)
                }
                .addOnFailureListener { it.printStackTrace() }
                .addOnCompleteListener {
                    val roiRect = Rect(roiLeft, roiTop, roiLeft + roiWidth, roiTop + roiHeight)
                    val screenRect = mapImageRectToPreviewView(
                        roiRect,
                        previewView,
                        rotatedWidth,
                        rotatedHeight,
                        rotationDegrees = 0 // since it's already rotated
                    )
                    onRectCalculated(screenRect)
                    imageProxy.close()
                }
        }

        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        cameraProvider.unbindAll()
        cameraProvider.bindToLifecycle(
            lifecycleOwner,
            cameraSelector,
            preview,
            imageAnalyzer
        ).let(onCameraInitialized)
    }, ContextCompat.getMainExecutor(context))
}

fun mapImageRectToPreviewView(
    imageRect: Rect,
    previewView: PreviewView,
    imageWidth: Int,
    imageHeight: Int,
    rotationDegrees: Int
): RectF {
    val previewWidth = previewView.width.toFloat()
    val previewHeight = previewView.height.toFloat()
    val scale = max(imageWidth / previewWidth, imageHeight / previewHeight)
    val scaledWidth = previewWidth * scale
    val scaledHeight = previewHeight * scale
    val dx = (scaledWidth - imageWidth) / 2
    val dy = (scaledHeight - imageHeight) / 2

    val (left, top, right, bottom) = when (rotationDegrees) {
        0 -> listOf(imageRect.left, imageRect.top, imageRect.right, imageRect.bottom)
        90 -> listOf(
            imageRect.top,
            imageWidth - imageRect.right,
            imageRect.bottom,
            imageWidth - imageRect.left
        )

        180 -> listOf(
            imageWidth - imageRect.right,
            imageHeight - imageRect.bottom,
            imageWidth - imageRect.left,
            imageHeight - imageRect.top
        )

        270 -> listOf(
            imageHeight - imageRect.bottom,
            imageRect.left,
            imageHeight - imageRect.top,
            imageRect.right
        )

        else -> error("Unsupported rotation: $rotationDegrees")
    }

    return RectF(
        ((left + dx) / scale),
        ((top + dy) / scale),
        ((right + dx) / scale),
        ((bottom + dy) / scale)
    )
}

fun ImageProxy.toBitmapCustom(): Bitmap {
    val yBuffer = planes[0].buffer
    val uBuffer = planes[1].buffer
    val vBuffer = planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)
    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, width, height), 100, out)
    val imageBytes = out.toByteArray()
    return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
}

fun Bitmap.rotate(degrees: Int): Bitmap {
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}