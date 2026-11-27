package com.example.woods.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

// A concrete provider subclass avoids device-specific issues with using FileProvider directly.
class ObservationPhotoProvider : FileProvider()

data class ObservationCaptureTarget(val path: String, val uri: Uri)

class ObservationPhotoStore(context: Context) {
    private val appContext = context.applicationContext
    private val directory = File(appContext.filesDir, "observation_photos")

    fun prepareCapture(): ObservationCaptureTarget {
        check(directory.isDirectory || directory.mkdirs()) { "Cannot create photo directory" }
        val file = File.createTempFile("observation_", ".jpg", directory)
        try {
            val uri = FileProvider.getUriForFile(appContext,
                "${appContext.packageName}.observation.files", file)
            return ObservationCaptureTarget(file.absolutePath, uri)
        } catch (error: Exception) {
            file.delete()
            throw error
        }
    }

    fun isReady(path: String): Boolean = try {
        val file = ownedFile(path)
        if (file == null || !file.isFile || file.length() == 0L) false
        else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            bounds.outWidth > 0 && bounds.outHeight > 0
        }
    } catch (_: Exception) { false }

    fun deletePhoto(path: String?): Boolean = try {
        if (path == null) false else ownedFile(path)?.delete() ?: false
    } catch (_: Exception) { false }

    fun revokeCaptureAccess(path: String) {
        try {
            val file = ownedFile(path) ?: return
            val uri = FileProvider.getUriForFile(appContext,
                "${appContext.packageName}.observation.files", file)
            appContext.revokeUriPermission(uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        } catch (_: Exception) {
            // Cleanup must not prevent returning to the form.
        }
    }

    // Only files created in our private photo directory can be read or removed here.
    private fun ownedFile(path: String): File? {
        val file = File(path).canonicalFile
        return file.takeIf { it.parentFile == directory.canonicalFile && it.extension == "jpg" }
    }

    // Called on Dispatchers.IO. Decode a bounded preview rather than a full camera bitmap.
    fun loadPreview(path: String): Bitmap? = try {
        val file = ownedFile(path)
        if (file == null || !file.isFile) null
        else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null
            else {
                var sample = 1
                while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) sample *= 2
                val bitmap = BitmapFactory.decodeFile(file.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample })
                bitmap?.let { correctOrientation(it, file) }
            }
        }
    } catch (_: Exception) { null }

    private fun correctOrientation(bitmap: Bitmap, file: File): Bitmap {
        val orientation = try {
            ExifInterface(file.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL)
        } catch (_: IOException) { ExifInterface.ORIENTATION_NORMAL }
        return orientarFoto(bitmap, orientation)
    }
}

internal fun orientarFoto(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.setRotate(-90f); matrix.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
        else -> return bitmap
    }
    val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    if (rotated !== bitmap) bitmap.recycle()
    return rotated
}
