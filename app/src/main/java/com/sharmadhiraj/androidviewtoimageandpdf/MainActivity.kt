package com.sharmadhiraj.androidviewtoimageandpdf

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.sharmadhiraj.androidviewtoimageandpdf.databinding.ActivityMainBinding
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val savePng = registerForActivityResult(CreateDocument("image/png")) { uri ->
        uri?.let { saveImage(it, Bitmap.CompressFormat.PNG) }
    }
    private val saveJpeg = registerForActivityResult(CreateDocument("image/jpeg")) { uri ->
        uri?.let { saveImage(it, Bitmap.CompressFormat.JPEG) }
    }
    private val savePdf = registerForActivityResult(CreateDocument("application/pdf")) { uri ->
        uri?.let { report(ViewExporter.saveAsPdf(this, it, binding.container)) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_save_png -> savePng.launch("export.png")
            R.id.action_save_jpeg -> saveJpeg.launch("export.jpg")
            R.id.action_save_pdf -> savePdf.launch("export.pdf")
            R.id.action_share -> shareImage()
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun saveImage(uri: Uri, format: Bitmap.CompressFormat) {
        report(ViewExporter.saveAsImage(this, uri, binding.container, format))
    }

    private fun shareImage() {
        val file = File(cacheDir, "shared/export.png").apply { parentFile?.mkdirs() }
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        if (!ViewExporter.saveAsImage(this, uri, binding.container, Bitmap.CompressFormat.PNG)) {
            report(false)
            return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.action_share)))
    }

    private fun report(success: Boolean) {
        val message = if (success) R.string.export_success else R.string.export_failed
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
