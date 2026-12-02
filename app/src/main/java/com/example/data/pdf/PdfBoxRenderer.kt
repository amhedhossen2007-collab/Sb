package com.example.data.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import com.example.data.model.PdfRect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Thread-safe, high-DPI native PdfRenderer engine that renders exact cropped regions
 * (Theory boxes, Vector Diagrams, MCQ Question/Answer slices, Written Question/Solution slices)
 * directly into tightly-sized Bitmaps with LRU memory caching.
 */
class PdfBoxRenderer(private val context: Context) {

    private val renderMutex = Mutex()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null

    // ~24 MB bitmap LRU cache for smooth 60fps scrolling without memory spikes
    private val cache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    private fun ensurePdfFileOnDisk(): File {
        val outFile = File(context.filesDir, ASSET_PDF_NAME)
        val expectedSize = try {
            context.assets.openFd(ASSET_PDF_NAME).use { it.length }
        } catch (_: Exception) {
            -1L
        }
        if (outFile.exists() && (expectedSize <= 0L || outFile.length() == expectedSize)) {
            return outFile
        }
        val tmpFile = File(context.filesDir, "$ASSET_PDF_NAME.tmp")
        context.assets.open(ASSET_PDF_NAME).use { input ->
            FileOutputStream(tmpFile).use { output ->
                input.copyTo(output, bufferSize = 64 * 1024)
            }
        }
        if (outFile.exists()) outFile.delete()
        tmpFile.renameTo(outFile)
        return outFile
    }

    private fun ensureRendererLocked(): PdfRenderer {
        renderer?.let { return it }
        val pdfFile = ensurePdfFileOnDisk()
        val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(pfd)
        fileDescriptor = pfd
        renderer = pdfRenderer
        return pdfRenderer
    }

    fun getCached(rect: PdfRect, bucketWidthPx: Int): Bitmap? {
        return cache.get("${rect.cacheKey}_$bucketWidthPx")
    }

    suspend fun renderBox(rect: PdfRect, targetWidthPx: Int): Bitmap? {
        // Bucket width to nearest 120px to maximize cache reuse across layout passes
        val bucketWidth = ((targetWidthPx.coerceIn(360, 1440) + 119) / 120) * 120
        val key = "${rect.cacheKey}_$bucketWidth"
        cache.get(key)?.let { if (!it.isRecycled) return it }

        return withContext(Dispatchers.IO) {
            renderMutex.withLock {
                cache.get(key)?.let { if (!it.isRecycled) return@withLock it }
                try {
                    val pdfRenderer = ensureRendererLocked()
                    val pageIndex = (rect.page - 1).coerceIn(0, pdfRenderer.pageCount - 1)
                    pdfRenderer.openPage(pageIndex).use { page ->
                        val pageW = page.width.toFloat().coerceAtLeast(1f)
                        val pageH = page.height.toFloat().coerceAtLeast(1f)
                        // PdfRenderer coordinates match PDF points (72 dpi), normalize if page dims differ slightly
                        val sx = pageW / PDF_POINT_WIDTH
                        val sy = pageH / PDF_POINT_HEIGHT

                        val srcX0 = (rect.x0 * sx).coerceIn(0f, pageW - 1f)
                        val srcY0 = (rect.y0 * sy).coerceIn(0f, pageH - 1f)
                        val srcX1 = (rect.x1 * sx).coerceIn(srcX0 + 1f, pageW)
                        val srcY1 = (rect.y1 * sy).coerceIn(srcY0 + 1f, pageH)
                        val srcW = (srcX1 - srcX0).coerceAtLeast(1f)
                        val srcH = (srcY1 - srcY0).coerceAtLeast(1f)

                        val scale = (bucketWidth.toFloat() / srcW).coerceIn(1.2f, 4.5f)
                        val bmpW = (srcW * scale).toInt().coerceIn(32, 1600)
                        val bmpH = (srcH * scale).toInt().coerceIn(16, 4096)

                        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(Color.WHITE)

                        val matrix = Matrix().apply {
                            postTranslate(-srcX0, -srcY0)
                            postScale(scale, scale)
                        }
                        page.render(bitmap, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        cache.put(key, bitmap)
                        bitmap
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    fun close() {
        try {
            renderer?.close()
            fileDescriptor?.close()
        } catch (_: Exception) {
        } finally {
            renderer = null
            fileDescriptor = null
        }
    }

    companion object {
        private const val ASSET_PDF_NAME = "du_master_book.pdf"
        private const val PDF_POINT_WIDTH = 595.276f
        private const val PDF_POINT_HEIGHT = 841.89f
    }
}
