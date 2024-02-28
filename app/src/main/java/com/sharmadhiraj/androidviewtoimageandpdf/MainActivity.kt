package com.sharmadhiraj.androidviewtoimageandpdf

import android.app.Activity
import android.content.Intent
import android.content.Intent.EXTRA_TITLE
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.sharmadhiraj.androidviewtoimageandpdf.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val imageMime: String = "image/jpeg"
    private val pdfMime: String = "application/pdf"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_export_as_image -> {
                saveFileWithChooser(imageMime)
                true
            }

            R.id.action_export_as_pdf -> {
                saveFileWithChooser(pdfMime)
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveFileWithChooser(mimeType: String) {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeType
            putExtra(
                EXTRA_TITLE,
                "export.${mimeType.split("/").last()}"
            )
        }
        resultLauncher.launch(intent)
    }

    private val resultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    val mimeType = contentResolver.getType(uri)
                    mimeType?.let {
                        when (it) {
                            imageMime -> Utility.saveViewAsImage(
                                this,
                                uri,
                                binding.container
                            )

                            pdfMime -> Utility.saveViewAsPdf(
                                this,
                                uri,
                                binding.container
                            )

                            else -> println("Unknown file")
                        }
                    } ?: println("Unknown file")
                }
            }
        }
}
