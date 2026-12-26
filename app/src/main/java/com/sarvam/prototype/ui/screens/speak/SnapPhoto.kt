package com.sarvam.prototype.ui.screens.speak

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

internal fun Context.newSnapCapture(): File {
    val dir = File(cacheDir, "snap-camera").apply { mkdirs() }
    // A process killed while the external camera was open may leave a temporary file.
    dir.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 3_600_000L }
        ?.forEach { it.delete() }
    return File.createTempFile("capture-", ".jpg", dir)
}

internal data class SnapPhoto(val bitmap: Bitmap, val jpeg: ByteArray)

private const val LIMIT = 1024

internal suspend fun Context.readSnap(uri: Uri): SnapPhoto = withContext(Dispatchers.IO) {
    val resolver = contentResolver
    val bitmap = if (Build.VERSION.SDK_INT >= 28) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
            val scale = maxOf(info.size.width, info.size.height).toFloat() / LIMIT
            if (scale > 1f) decoder.setTargetSize(
                (info.size.width / scale).toInt().coerceAtLeast(1),
                (info.size.height / scale).toInt().coerceAtLeast(1)
            )
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        require(options.outWidth > 0 && options.outHeight > 0)
        options.inJustDecodeBounds = false
        while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize > LIMIT) options.inSampleSize *= 2
        val decoded = requireNotNull(resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) })
        val orientation = runCatching {
            resolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }
        }.getOrNull()
        val transform = Matrix().apply {
            when (orientation) {
                2 -> setScale(-1f, 1f)
                3 -> setRotate(180f)
                4 -> setScale(1f, -1f)
                5 -> { setRotate(90f); postScale(-1f, 1f) }
                6 -> setRotate(90f)
                7 -> { setRotate(-90f); postScale(-1f, 1f) }
                8 -> setRotate(-90f)
            }
        }
        Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, transform, true)
    }
    // Only send pixels. Camera EXIF, GPS and the original filename stay out of the request.
    val bytes = ByteArrayOutputStream()
    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 84, bytes))
    SnapPhoto(bitmap, bytes.toByteArray())
}

