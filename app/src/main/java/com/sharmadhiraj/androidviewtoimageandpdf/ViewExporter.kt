package com.sharmadhiraj.androidviewtoimageandpdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.view.View
import androidx.core.graphics.createBitmap
import kotlin.math.ceil

object ViewExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val PAGE_MARGIN = 24

    fun toBitmap(view: View): Bitmap {
        val bitmap = createBitmap(view.width, view.height)
        val canvas = Canvas(bitmap)
        if (view.background == null) canvas.drawColor(Color.WHITE)
        view.draw(canvas)
        return bitmap
    }

    fun saveAsImage(
        context: Context,
        uri: Uri,
        view: View,
        format: Bitmap.CompressFormat,
    ): Boolean = write(context, uri) { stream ->
        toBitmap(view).compress(format, 100, stream)
    }

    fun saveAsPdf(context: Context, uri: Uri, view: View): Boolean {
        val document = PdfDocument()
        return try {
            addPages(document, view)
            write(context, uri) { stream ->
                document.writeTo(stream)
                true
            }
        } finally {
            document.close()
        }
    }

    private fun addPages(document: PdfDocument, view: View) {
        val contentWidth = PAGE_WIDTH - 2 * PAGE_MARGIN
        val contentHeight = PAGE_HEIGHT - 2 * PAGE_MARGIN
        val scale = contentWidth.toFloat() / view.width
        val sliceHeight = contentHeight / scale
        val pageCount = ceil(view.height / sliceHeight).toInt().coerceAtLeast(1)

        repeat(pageCount) { index ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, index + 1).create()
            val page = document.startPage(info)
            page.canvas.apply {
                translate(PAGE_MARGIN.toFloat(), PAGE_MARGIN.toFloat())
                clipRect(0f, 0f, contentWidth.toFloat(), contentHeight.toFloat())
                scale(scale, scale)
                translate(0f, -index * sliceHeight)
                if (view.background == null) drawColor(Color.WHITE)
                view.draw(this)
            }
            document.finishPage(page)
        }
    }

    private fun write(context: Context, uri: Uri, block: (java.io.OutputStream) -> Boolean): Boolean =
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use(block) ?: false
        }.getOrDefault(false)
}
