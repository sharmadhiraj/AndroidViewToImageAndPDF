package com.sharmadhiraj.androidviewtoimageandpdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Bitmap.CompressFormat
import android.graphics.Bitmap.Config.ARGB_8888
import android.graphics.Canvas
import android.graphics.Color.WHITE
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.Log
import android.view.View
import com.itextpdf.text.Document
import com.itextpdf.text.Image
import com.itextpdf.text.PageSize
import com.itextpdf.text.pdf.PdfWriter
import java.io.ByteArrayOutputStream

class Utility {

    companion object {

        private const val TAG = "ViewToImagePDF"

        private fun getBitmapFromView(view: View): Bitmap {
            if (view.background == null) view.setBackgroundColor(WHITE)
            val returnedBitmap = Bitmap.createBitmap(
                view.width,
                view.height,
                ARGB_8888
            )
            val canvas = Canvas(returnedBitmap)
            val bgDrawable: Drawable = view.background
            bgDrawable.draw(canvas)
            view.draw(canvas)
            return returnedBitmap
        }

        fun saveViewAsPdf(context: Context, uri: Uri, view: View): Boolean {
            val document = Document(PageSize.A4)
            return try {
                PdfWriter.getInstance(document, context.contentResolver.openOutputStream(uri))
                document.open()
                val stream = ByteArrayOutputStream()
                val bitmap = getBitmapFromView(view)
                bitmap.compress(CompressFormat.PNG, 100, stream)
                val byteArray = stream.toByteArray()

                val image = Image.getInstance(byteArray)
                val documentWidth: Float =
                    document.pageSize.width - document.leftMargin() - document.rightMargin()
                val documentHeight: Float =
                    document.pageSize.height - document.topMargin() - document.bottomMargin()
                image.scaleToFit(documentWidth, documentHeight)
                document.add(image)
                true
            } catch (e: Exception) {
                Log.e(TAG, "Error saving view as PDF", e)
                false
            } finally {
                document.close()
            }
        }

        fun saveViewAsImage(context: Context, uri: Uri, view: View): Boolean {
            return try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val bitmap = getBitmapFromView(view)
                    bitmap.compress(CompressFormat.PNG, 100, outputStream)
                    outputStream.flush()
                    true
                } ?: false
            } catch (e: Exception) {
                Log.e(TAG, "Error saving view as image", e)
                false
            }
        }
    }
}
