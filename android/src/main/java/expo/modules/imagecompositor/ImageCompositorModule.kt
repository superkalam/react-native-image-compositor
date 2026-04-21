package expo.modules.imagecompositor

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition
import java.io.FileOutputStream
import kotlin.math.min

class ImageCompositorModule : Module() {

  override fun definition() = ModuleDefinition {
    Name("ImageCompositor")

    AsyncFunction("compositeImage") { sourceUri: String, options: Map<String, Any?> ->
      val canvasWidth = (options["canvasWidth"] as? Number)?.toInt()
        ?: throw IllegalArgumentException("canvasWidth is required")
      val canvasHeight = (options["canvasHeight"] as? Number)?.toInt()
        ?: throw IllegalArgumentException("canvasHeight is required")
      val backgroundColor = options["backgroundColor"] as? String ?: "#FFFFFF"
      val paddingConfig = options["padding"]
      val paddingAsPercentage = options["paddingAsPercentage"] as? Boolean ?: false
      val scaleMode = options["scaleMode"] as? String ?: "contain"
      val alignment = options["alignment"] as? String ?: "center"
      val quality = ((options["quality"] as? Number)?.toDouble() ?: 0.95) * 100
      val format = options["format"] as? String ?: "jpeg"

      val padding = parsePadding(paddingConfig, canvasWidth, canvasHeight, paddingAsPercentage)

      val sourceBitmap = loadBitmap(sourceUri)
        ?: throw IllegalArgumentException("Failed to load source image from: $sourceUri")

      try {
        val outputBitmap = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outputBitmap)

        canvas.drawColor(parseColor(backgroundColor))

        val availableRect = RectF(
          padding.left,
          padding.top,
          canvasWidth - padding.right,
          canvasHeight - padding.bottom
        )

        val imageRect = calculateImageRect(
          sourceBitmap.width.toFloat(),
          sourceBitmap.height.toFloat(),
          availableRect,
          scaleMode,
          alignment
        )

        val paint = Paint().apply {
          isAntiAlias = true
          isFilterBitmap = true
          isDither = true
        }
        canvas.drawBitmap(sourceBitmap, null, imageRect, paint)

        val outputFile = createTempFile("composite_", ".$format")
        FileOutputStream(outputFile).use { out ->
          val compressFormat = if (format == "png") {
            Bitmap.CompressFormat.PNG
          } else {
            Bitmap.CompressFormat.JPEG
          }
          outputBitmap.compress(compressFormat, quality.toInt(), out)
        }

        outputBitmap.recycle()

        mapOf(
          "uri" to outputFile.toURI().toString(),
          "width" to canvasWidth,
          "height" to canvasHeight
        )
      } finally {
        sourceBitmap.recycle()
      }
    }
  }

  private fun loadBitmap(uriString: String): Bitmap? {
    return try {
      val uri = Uri.parse(uriString)
      val path = when (uri.scheme) {
        "file", "content" -> uri.path
        else -> uriString
      }
      BitmapFactory.decodeFile(path)
    } catch (e: Exception) {
      null
    }
  }

  private fun parsePadding(
    paddingConfig: Any?,
    canvasWidth: Int,
    canvasHeight: Int,
    asPercentage: Boolean
  ): Padding {
    return when (paddingConfig) {
      is Number -> {
        val value = paddingConfig.toFloat()
        if (asPercentage) {
          Padding(
            top = value * canvasHeight,
            right = value * canvasWidth,
            bottom = value * canvasHeight,
            left = value * canvasWidth
          )
        } else {
          Padding(value, value, value, value)
        }
      }
      is Map<*, *> -> {
        @Suppress("UNCHECKED_CAST")
        val map = paddingConfig as Map<String, Any?>
        val top = (map["top"] as? Number)?.toFloat() ?: 0f
        val right = (map["right"] as? Number)?.toFloat() ?: 0f
        val bottom = (map["bottom"] as? Number)?.toFloat() ?: 0f
        val left = (map["left"] as? Number)?.toFloat() ?: 0f

        if (asPercentage) {
          Padding(
            top = top * canvasHeight,
            right = right * canvasWidth,
            bottom = bottom * canvasHeight,
            left = left * canvasWidth
          )
        } else {
          Padding(top, right, bottom, left)
        }
      }
      else -> Padding(0f, 0f, 0f, 0f)
    }
  }

  private fun calculateImageRect(
    imageWidth: Float,
    imageHeight: Float,
    availableRect: RectF,
    scaleMode: String,
    alignment: String
  ): RectF {
    val availableWidth = availableRect.width()
    val availableHeight = availableRect.height()

    val (scaledWidth, scaledHeight) = when (scaleMode) {
      "contain" -> {
        val scale = min(availableWidth / imageWidth, availableHeight / imageHeight)
        Pair(imageWidth * scale, imageHeight * scale)
      }
      "cover" -> {
        val scale = maxOf(availableWidth / imageWidth, availableHeight / imageHeight)
        Pair(imageWidth * scale, imageHeight * scale)
      }
      "fill" -> Pair(availableWidth, availableHeight)
      "none" -> Pair(imageWidth, imageHeight)
      else -> {
        val scale = min(availableWidth / imageWidth, availableHeight / imageHeight)
        Pair(imageWidth * scale, imageHeight * scale)
      }
    }

    val (x, y) = calculatePosition(scaledWidth, scaledHeight, availableRect, alignment)
    return RectF(x, y, x + scaledWidth, y + scaledHeight)
  }

  private fun calculatePosition(
    width: Float,
    height: Float,
    availableRect: RectF,
    alignment: String
  ): Pair<Float, Float> {
    val aw = availableRect.width()
    val ah = availableRect.height()
    val l = availableRect.left
    val t = availableRect.top

    return when (alignment) {
      "topLeft"      -> Pair(l, t)
      "topCenter"    -> Pair(l + (aw - width) / 2, t)
      "topRight"     -> Pair(l + aw - width, t)
      "centerLeft"   -> Pair(l, t + (ah - height) / 2)
      "centerRight"  -> Pair(l + aw - width, t + (ah - height) / 2)
      "bottomLeft"   -> Pair(l, t + ah - height)
      "bottomCenter" -> Pair(l + (aw - width) / 2, t + ah - height)
      "bottomRight"  -> Pair(l + aw - width, t + ah - height)
      else           -> Pair(l + (aw - width) / 2, t + (ah - height) / 2) // center (default)
    }
  }

  private fun parseColor(colorString: String): Int {
    return try {
      Color.parseColor(colorString)
    } catch (e: Exception) {
      Color.WHITE
    }
  }

  private data class Padding(
    val top: Float,
    val right: Float,
    val bottom: Float,
    val left: Float
  )
}
