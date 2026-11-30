package com.handwritingtotext.aitricker.core.image

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * A capture target for `ActivityResultContracts.TakePicture`: a JPEG inside the app cache,
 * handed to the camera through the manifest's FileProvider.
 */
object CameraCapture {

    private const val DIRECTORY = "camera"

    fun newCaptureUri(context: Context, now: Long = System.currentTimeMillis()): Uri {
        val directory = File(context.cacheDir, DIRECTORY).apply { mkdirs() }
        val file = File(directory, "page-$now.jpg")
        return FileProvider.getUriForFile(context, authority(context), file)
    }

    fun authority(context: Context): String = "${context.packageName}.fileprovider"
}
