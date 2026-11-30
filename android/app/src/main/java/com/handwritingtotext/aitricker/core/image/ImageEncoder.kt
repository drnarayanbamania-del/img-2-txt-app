package com.handwritingtotext.aitricker.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

/**
 * Opens a picked or captured page and scales it down to a size both ML Kit models read
 * comfortably. Call from a background dispatcher.
 */
object ImageEncoder {

    private const val MAX_DIMENSION = 2048

    fun toBitmap(context: Context, uri: Uri): Bitmap {
        val bitmap = decodeScaled(context, uri)
        return bitmap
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
