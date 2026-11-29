package com.handwritingtotext.aitricker.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

/**
 * Decodes a picked image, scales it down and returns base64 JPEG, which is what the
 * OCR endpoint expects in `imageBase64`. Call from a background dispatcher.
 */
object ImageEncoder {

    private const val MAX_DIMENSION = 2048
    private const val JPEG_QUALITY = 85

    fun toBase64Jpeg(context: Context, uri: Uri): String {
        val bitmap = decodeScaled(context, uri)
        val bytes = ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            bitmap.recycle()
            out.toByteArray()
        }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun decodeScaled(context: Context, uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }

        val largest = maxOf(bounds.outWidth, bounds.outHeight)
        var sampleSize = 1
        while (largest / sampleSize > MAX_DIMENSION) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: error("That image could not be opened.")

        val largestDecoded = maxOf(bitmap.width, bitmap.height)
        if (largestDecoded <= MAX_DIMENSION) return bitmap

        val scale = MAX_DIMENSION.toFloat() / largestDecoded
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt(),
            (bitmap.height * scale).toInt(),
            true,
        )
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }
}
