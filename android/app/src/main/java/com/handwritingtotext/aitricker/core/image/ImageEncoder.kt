package com.handwritingtotext.aitricker.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

/**
 * Decodes a picked image, applies its EXIF orientation, scales it down and returns base64
 * JPEG, which is what the OCR endpoint expects in `imageBase64`. Call from a background
 * dispatcher.
 *
 * Orientation matters for OCR: camera photos are normally stored landscape with an EXIF
 * rotation flag, and the service reads the pixels as sent. Without this step a portrait
 * page reaches the recogniser on its side and comes back garbled or empty.
 */
object ImageEncoder {

    private const val MAX_DIMENSION = 2048
    private const val JPEG_QUALITY = 85

    fun toBase64Jpeg(context: Context, uri: Uri): String {
        val bitmap = applyExifOrientation(context, uri, decodeScaled(context, uri))
        val bytes = ByteArrayOutputStream().use { out ->
            val compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            bitmap.recycle()
            // compress() reports failure instead of throwing; an empty body would upload
            // as `""` and come back as a generic "no text" error.
            check(compressed) { "That image could not be encoded." }
            out.toByteArray()
        }
        check(bytes.isNotEmpty()) { "That image could not be encoded." }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> Matrix().apply { postRotate(90f) }
            ExifInterface.ORIENTATION_ROTATE_180 -> Matrix().apply { postRotate(180f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> Matrix().apply { postRotate(270f) }
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> Matrix().apply { postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> Matrix().apply { postScale(1f, -1f) }
            ExifInterface.ORIENTATION_TRANSPOSE -> Matrix().apply {
                postRotate(90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> Matrix().apply {
                postRotate(270f)
                postScale(-1f, 1f)
            }
            else -> return bitmap
        }

        val oriented = runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrElse { return bitmap }

        if (oriented !== bitmap) bitmap.recycle()
        return oriented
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
